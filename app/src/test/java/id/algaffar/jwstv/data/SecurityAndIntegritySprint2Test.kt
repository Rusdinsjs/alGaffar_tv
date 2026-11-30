package id.algaffar.jwstv.data

import id.algaffar.jwstv.data.backup.BackupRestoreManager
import id.algaffar.jwstv.data.cctv.OnlineFinanceManager
import id.algaffar.jwstv.data.hardware.SwitchController
import id.algaffar.jwstv.data.repository.SettingsRepository
import id.algaffar.jwstv.data.server.IpRateLimiter
import id.algaffar.jwstv.data.update.OtaManifest
import id.algaffar.jwstv.data.update.OtaUpdateManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SecurityAndIntegritySprint2Test {

    @Test
    fun `BackupRestoreManager rejects zip exceeding decompression limit and preserves live assets`() = runBlocking {
        val tempRoot = Files.createTempDirectory("jws_zipbomb_test").toFile()
        try {
            val settingsFile = File(tempRoot, "jws_settings.json")
            val assetsDir = File(tempRoot, "jws-assets").apply { mkdirs() }
            val existingFile = File(assetsDir, "images/existing.txt").apply {
                parentFile?.mkdirs()
                writeText("LIVE_ASSET_INTACT")
            }
            val repo = SettingsRepository(settingsFile)

            // Build a ZIP with a 4 KB entry while setting maxTotalBytes = 512 bytes
            val zipBytes = ByteArrayOutputStream().use { baos ->
                ZipOutputStream(baos).use { zos ->
                    zos.putNextEntry(ZipEntry("jws-assets/images/existing.txt"))
                    zos.write(ByteArray(4096) { 'A'.code.toByte() })
                    zos.closeEntry()
                }
                baos.toByteArray()
            }

            val result = BackupRestoreManager.restoreFromBackupZip(
                inputStream = ByteArrayInputStream(zipBytes),
                settingsRepository = repo,
                assetsRootDir = assetsDir,
                maxTotalBytes = 512L
            )
            assertTrue("Zip exceeding limit should fail", result.isFailure)
            assertEquals("LIVE_ASSET_INTACT", existingFile.readText())
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `BackupRestoreManager atomic staging does not overwrite live assets when settings json is corrupt`() = runBlocking {
        val tempRoot = Files.createTempDirectory("jws_atomic_restore_test").toFile()
        try {
            val settingsFile = File(tempRoot, "jws_settings.json")
            val assetsDir = File(tempRoot, "jws-assets").apply { mkdirs() }
            val existingFile = File(assetsDir, "images/banner.txt").apply {
                parentFile?.mkdirs()
                writeText("ORIGINAL_BANNER")
            }
            val repo = SettingsRepository(settingsFile)

            val zipBytes = ByteArrayOutputStream().use { baos ->
                ZipOutputStream(baos).use { zos ->
                    // Asset entry appears BEFORE corrupt settings.json
                    zos.putNextEntry(ZipEntry("jws-assets/images/banner.txt"))
                    zos.write("CORRUPTED_NEW_BANNER".toByteArray())
                    zos.closeEntry()

                    zos.putNextEntry(ZipEntry("settings.json"))
                    zos.write("{not valid json!!!".toByteArray())
                    zos.closeEntry()
                }
                baos.toByteArray()
            }

            val result = BackupRestoreManager.restoreFromBackupZip(
                inputStream = ByteArrayInputStream(zipBytes),
                settingsRepository = repo,
                assetsRootDir = assetsDir
            )
            assertTrue("Corrupt settings.json should fail restore", result.isFailure)
            assertEquals("ORIGINAL_BANNER", existingFile.readText())
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `OtaUpdateManager enforces HTTPS manifest URL and mandatory 64-char SHA-256`() = runBlocking {
        val ota = OtaUpdateManager()
        val httpManifestResult = ota.checkForUpdate(
            currentVersionCode = 1,
            manifestUrl = "http://insecure.example.com/manifest.json"
        )
        assertTrue("HTTP manifest URL must be rejected", httpManifestResult.isFailure)

        val tempDir = Files.createTempDirectory("jws_ota_test").toFile()
        try {
            val blankShaManifest = OtaManifest(
                versionCode = 10,
                versionName = "3.0.0",
                apkUrl = "https://releases.example.com/app.apk",
                sha256 = ""
            )
            val downloadResult = ota.downloadAndVerifyApk(blankShaManifest, tempDir)
            assertTrue("Blank SHA-256 must be rejected before download", downloadResult.isFailure)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `IpRateLimiter evicts expired entries and respects maxBuckets cap`() {
        val limiter = IpRateLimiter(maxRequests = 10, windowMillis = 1_000L, maxBuckets = 8)
        for (i in 1..20) {
            assertTrue(limiter.isAllowed("192.168.1.$i", nowMs = 1_000L))
        }
        assertTrue("Buckets must be bounded by maxBuckets", limiter.trackedBucketCount() <= 8)

        // Advance past windowMillis -> expired buckets evicted
        assertTrue(limiter.isAllowed("192.168.1.99", nowMs = 5_000L))
        assertEquals(1, limiter.trackedBucketCount())
    }

    @Test
    fun `SwitchController rejects unspecified 0_0_0_0 IP and sanitizes serial WiFi payload`() {
        assertFalse(SwitchController.isPrivateOrLocalIp("0.0.0.0"))
        assertFalse(SwitchController.isPrivateOrLocalIp("::"))
        assertFalse(SwitchController.isPrivateOrLocalIp("8.8.8.8"))
        assertTrue(SwitchController.isPrivateOrLocalIp("192.168.1.250"))

        val payload = SwitchController.formatSerialWifiProvisionPayload(
            onlineMode = true,
            ssid = "Masjid:AlGaffar\r\n",
            password = "pass:word\ninjected",
            staticOctet = 250
        )
        assertEquals("WIFI:ONLINE:MasjidAlGaffar:passwordinjected:250\n", payload)
    }

    @Test
    fun `OnlineFinanceManager enforces HTTPS and parses quoted CSV linearly`() {
        assertFalse(OnlineFinanceManager.isAllowedFinanceUrl("http://docs.google.com/spreadsheets/d/123"))
        assertTrue(OnlineFinanceManager.isAllowedFinanceUrl("https://docs.google.com/spreadsheets/d/123"))

        val csv = listOf(
            "Tanggal,Keterangan,Masuk,Keluar",
            "2026-03-10,\"Infaq Jumat, Kotak \"\"Utama\"\"\",Rp 1.500.000,0",
            "2026-03-11,\"Listrik, Air & Kebersihan\",0,500.000"
        ).joinToString("\n")

        val summary = OnlineFinanceManager.parseFinanceCsv(csv, todayDateStr = "2026-03-11")
        assertEquals(1_500_000L, summary.income)
        assertEquals(500_000L, summary.expense)
        assertEquals(1_000_000L, summary.balance)
        assertEquals(2, summary.recentTransactions.size)
        assertEquals("Infaq Jumat, Kotak \"Utama\"", summary.recentTransactions.last().description)
    }

    @Test
    fun `SwitchController preserves manual relay toggle across 1Hz ticks until toggled off or schedule changes`() {
        val controller = SwitchController(context = null)

        // Normal idle tick: automation desires OFF
        assertTrue(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))

        // User manually turns Pin 1 ON (test button)
        controller.recordManualPinOverride(pin = 1, turnOn = true)
        assertEquals(true, controller.pinStateFlow.value[1])

        // Subsequent 1Hz ticks still desiring OFF must NOT turn Pin 1 back OFF!
        assertFalse(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))
        assertFalse(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))

        // When user clicks again to turn Pin 1 OFF, override clears cleanly
        controller.recordManualPinOverride(pin = 1, turnOn = false)
        assertEquals(false, controller.pinStateFlow.value[1])
        assertTrue(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))

        // If user turns Pin 1 ON and forgets, when prayer schedule transitions OFF -> ON, automation resumes
        controller.recordManualPinOverride(pin = 1, turnOn = true)
        assertFalse(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))
        assertTrue(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = true))
        assertTrue(controller.shouldAutoDispatchPin(pin = 1, shouldBeOn = false))
    }
}
