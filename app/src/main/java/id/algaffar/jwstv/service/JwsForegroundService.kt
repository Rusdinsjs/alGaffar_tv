package id.algaffar.jwstv.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import id.algaffar.jwstv.JwsApplication
import id.algaffar.jwstv.MainActivity
import java.io.File
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 24/7 Kiosk Foreground Service for Al-Gaffar TV on Android TV / STB.
 * Ensures [id.algaffar.jwstv.runtime.JwsRuntimeEngine] (1Hz prayer state engine,
 * Media3 audio engine, Ktor port 1421 server, and 8-channel relay controller)
 * stays alive continuously even if [MainActivity] is recreated or paused.
 */
class JwsForegroundService : Service() {

    private var cpuWakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchdogJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        acquireKioskLocks()
        ensureNotificationChannel()
        val notification = buildOngoingNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            // Stop cleanly if background start restrictions prevent promoting to foreground
            id.algaffar.jwstv.data.logging.AppLogger.error(
                "JwsForegroundService",
                "startForeground failed, stopping service cleanly: ${e.message}"
            )
            stopSelf()
            return
        }
        (application as? JwsApplication)?.container?.runtimeEngine?.ensureStarted()
        startWifiKeepaliveWatchdog()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        (application as? JwsApplication)?.container?.runtimeEngine?.ensureStarted()
        return START_STICKY
    }

    override fun onDestroy() {
        watchdogJob?.cancel()
        serviceScope.cancel()
        releaseKioskLocks()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @Suppress("DEPRECATION")
    private fun acquireKioskLocks() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm != null && cpuWakeLock == null) {
                cpuWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "JwsTv::KioskCpuWakeLock").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            } else if (cpuWakeLock?.isHeld == false) {
                cpuWakeLock?.acquire()
            }
        }
        runCatching {
            val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wm != null && wifiLock == null) {
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                } else {
                    WifiManager.WIFI_MODE_FULL_HIGH_PERF
                }
                wifiLock = wm.createWifiLock(mode, "JwsTv::KioskWifiLock").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            } else if (wifiLock?.isHeld == false) {
                wifiLock?.acquire()
            }
        }
    }

    private fun releaseKioskLocks() {
        runCatching {
            cpuWakeLock?.let { if (it.isHeld) it.release() }
            cpuWakeLock = null
        }
        runCatching {
            wifiLock?.let { if (it.isHeld) it.release() }
            wifiLock = null
        }
    }

    private fun startWifiKeepaliveWatchdog() {
        if (watchdogJob?.isActive == true) return
        watchdogJob = serviceScope.launch {
            applyRootUsbAndWifiStabilityTweaks()
            var disconnectedTicks = 0
            while (isActive) {
                delay(45_000L)
                acquireKioskLocks()
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                val activeNetwork = cm?.activeNetwork
                val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
                val hasEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
                if (hasEthernet) {
                    disconnectedTicks = 0
                    continue
                }

                val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                if (hasWifi) {
                    disconnectedTicks = 0
                    // Keep USB Wi-Fi bus active with a lightweight gateway reachability probe
                    runCatching {
                        @Suppress("DEPRECATION")
                        val gwInt = wm?.dhcpInfo?.gateway ?: 0
                        if (gwInt != 0) {
                            val gwBytes = byteArrayOf(
                                (gwInt and 0xff).toByte(),
                                (gwInt shr 8 and 0xff).toByte(),
                                (gwInt shr 16 and 0xff).toByte(),
                                (gwInt shr 24 and 0xff).toByte()
                            )
                            InetAddress.getByAddress(gwBytes).isReachable(1500)
                        }
                    }
                } else if (wm != null && wm.isWifiEnabled) {
                    disconnectedTicks++
                    @Suppress("DEPRECATION")
                    runCatching { wm.reconnect() }
                    if (disconnectedTicks >= 2) {
                        // Re-apply USB power control=on in case USB Wi-Fi dongle re-enumerated
                        applyRootUsbAndWifiStabilityTweaks()
                        disconnectedTicks = 0
                    }
                }
            }
        }
    }

    /**
     * On rooted Android TV / STB devices (e.g., HiSilicon bigfish with USB Wi-Fi hgics),
     * disables USB autosuspend and forces USB power/control=on so the Wi-Fi module
     * does not disconnect on the USB bus during 24/7 operation.
     * Safely no-ops on non-rooted devices.
     */
    private fun applyRootUsbAndWifiStabilityTweaks() {
        val suBinary = listOf("/system/xbin/su", "/system/bin/su", "/sbin/su")
            .firstOrNull { File(it).exists() } ?: return
        runCatching {
            val script = """
                echo -1 > /sys/module/usbcore/parameters/autosuspend 2>/dev/null
                for f in /sys/bus/usb/devices/*/power/control; do echo on > "${'$'}f" 2>/dev/null; done
                settings put global wifi_country_code ID 2>/dev/null
                dumpsys deviceidle disable 2>/dev/null
            """.trimIndent()
            val process = ProcessBuilder(suBinary, "0", "sh", "-c", script)
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
            }
        }
    }

    private fun ensureNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Layanan Al-Gaffar TV 24/7",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Menjaga jadwal sholat, adzan otomatis, saklar relay, dan remote server tetap aktif 24/7."
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildOngoingNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Al-Gaffar TV Aktif 24/7")
            .setContentText("Mesin Waktu Sholat, Audio Adzan, Saklar Relay & Remote Server (Port 1421) Berjalan")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "jws_tv_kiosk_channel"
        private const val NOTIFICATION_ID = 1421

        fun startServiceSafely(context: Context) {
            runCatching {
                val intent = Intent(context, JwsForegroundService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }
}
