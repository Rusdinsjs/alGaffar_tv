package id.algaffar.jwstv.data.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import id.algaffar.jwstv.data.logging.AppLogger

/**
 * Receives silent [PackageInstaller] session commit results for Device Owner OTA updates
 * (`id.algaffar.jwstv.OTA_INSTALL_STATUS`) and records success/failure details in [AppLogger].
 */
class OtaInstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != OtaUpdateManager.ACTION_OTA_INSTALL_STATUS) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()

        when (status) {
            PackageInstaller.STATUS_SUCCESS -> {
                AppLogger.info("OTA", "Silent Device Owner APK install berhasil.")
            }
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(confirmIntent) }
                        .onFailure { AppLogger.error("OTA", "Gagal membuka konfirmasi install OTA: ${it.message}") }
                } else {
                    AppLogger.warn("OTA", "OTA menunggu aksi pengguna tetapi Intent konfirmasi kosong.")
                }
            }
            else -> {
                AppLogger.error(
                    "OTA",
                    "Silent Device Owner APK install gagal (status=$status): ${message.ifBlank { "tanpa pesan" }}"
                )
            }
        }
    }
}
