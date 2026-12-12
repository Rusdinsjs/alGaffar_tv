package id.algaffar.jwstv.data.repository

import id.algaffar.jwstv.data.logging.AppLogger
import id.algaffar.jwstv.domain.model.AppStateSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

/**
 * Atomic JSON-backed repository for [AppStateSettings] with dual-file `.bak` power-loss resilience.
 * Directly supports importing/restoring legacy Tauri `settings.json` files.
 */
class SettingsRepository(
    private val storageFile: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val mutex = Mutex()
    private val backupFile: File = File(storageFile.parentFile, "${storageFile.name}.bak")

    val jsonSerializer: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        prettyPrint = true
        isLenient = true
    }

    private val _settingsFlow = MutableStateFlow(loadInitialFromDisk())
    val settingsFlow: StateFlow<AppStateSettings> = _settingsFlow.asStateFlow()

    val currentSettings: AppStateSettings
        get() = _settingsFlow.value

    private fun loadInitialFromDisk(): AppStateSettings {
        val primary = tryReadSettingsFile(storageFile)
        if (primary != null) {
            if (tryReadSettingsFile(backupFile) == null) {
                runCatching { writeAtomicWithSync(backupFile, jsonSerializer.encodeToString(primary)) }
            }
            return primary
        }

        // Preserve corrupted primary file for diagnostics (capped at 3 latest files) before falling back to `.bak`
        if (storageFile.exists() && storageFile.length() > 0L) {
            runCatching {
                val parent = storageFile.parentFile
                val quarantine = File(
                    parent,
                    "${storageFile.name}.corrupt.${System.currentTimeMillis()}.json"
                )
                storageFile.copyTo(quarantine, overwrite = true)
                val prefix = "${storageFile.name}.corrupt."
                parent?.listFiles { f -> f.isFile && f.name.startsWith(prefix) && f.name.endsWith(".json") }
                    ?.sortedByDescending { it.lastModified() }
                    ?.drop(3)
                    ?.forEach { old -> runCatching { old.delete() } }
            }
            AppLogger.error("STORAGE", "jws_settings.json rusak saat boot — mencoba pemulihan otomatis dari .bak")
        }

        val recovered = tryReadSettingsFile(backupFile)
        if (recovered != null) {
            AppLogger.warn("STORAGE", "Pengaturan masjid berhasil dipulihkan dari salinan cadangan (.bak)!")
            runCatching { writeAtomicWithSync(storageFile, jsonSerializer.encodeToString(recovered)) }
            return recovered
        }

        return AppStateSettings()
    }

    private fun tryReadSettingsFile(file: File): AppStateSettings? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val raw = file.readText(Charsets.UTF_8)
            val parsed = jsonSerializer.decodeFromString<AppStateSettings>(migrateLegacyJsonPaths(raw))
            migrateSettingsSchema(parsed, fromExistingDisk = true)
        }.getOrNull()
    }

    private fun migrateSettingsSchema(
        settings: AppStateSettings,
        fromExistingDisk: Boolean = true
    ): AppStateSettings {
        var current = settings
        if (current.schemaVersion < 3) {
            val hasSystemSlides = current.slides.any { it.type == "welcome" || it.type == "analog_clock" }
            val migratedSlides = if (hasSystemSlides) {
                current.slides
            } else {
                id.algaffar.jwstv.domain.model.SlideItem.defaultSystemSlides() + current.slides
            }
            current = current.copy(
                schemaVersion = 3,
                slides = migratedSlides
            )
        }
        if (current.schemaVersion < 4) {
            // Existing installations upgraded from v<=3 already configured their mosque;
            // mark onboardingCompleted = true so they don't get interrupted on upgrade.
            current = current.copy(
                schemaVersion = 4,
                onboardingCompleted = if (fromExistingDisk) true else current.onboardingCompleted
            )
        }
        if (current.slides.any { it.type == "qr_jumat" }) {
            current = current.copy(slides = current.slides.filterNot { it.type == "qr_jumat" })
        }
        if (current.schemaVersion < 5) {
            val migratedOverlays = if (current.overlayTextList.isNotEmpty() &&
                current.floatingOverlays == id.algaffar.jwstv.domain.model.FloatingOverlayItem.defaultItems()
            ) {
                current.overlayTextList
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .mapIndexed { idx, txt ->
                        id.algaffar.jwstv.domain.model.FloatingOverlayItem(
                            id = "overlay-migrated-${idx + 1}",
                            title = "Overlay ${idx + 1}",
                            message = txt
                        )
                    }
                    .ifEmpty { id.algaffar.jwstv.domain.model.FloatingOverlayItem.defaultItems() }
            } else {
                current.floatingOverlays
            }

            val legacySlides = current.slides.filterNot { it.type == "qr_jumat" }
            val migratedGroups = if (legacySlides.isNotEmpty()) {
                listOf(
                    id.algaffar.jwstv.domain.model.SlideshowGroup(
                        id = "group-1",
                        name = "Group 1",
                        enabled = true,
                        slides = legacySlides,
                        overlayIds = migratedOverlays.map { it.id },
                        overlayPosition = id.algaffar.jwstv.domain.model.SlideshowGroup.normalizeCornerPosition(current.overlayPosition),
                        showQrCard = current.masjidQr.showFloatingOnMain,
                        showInMain = legacySlides.any { it.showInMain },
                        showInSlideshow = legacySlides.any { it.showInSlideshow },
                        showInJumat = legacySlides.any { it.showInJumat },
                        showInRamadhan = legacySlides.any { it.showInRamadhan },
                        showInIdulFitri = legacySlides.any { it.showInIdulFitri },
                        showInIdulAdha = legacySlides.any { it.showInIdulAdha }
                    )
                )
            } else {
                current.slideGroups.ifEmpty { id.algaffar.jwstv.domain.model.SlideshowGroup.defaultGroups() }
            }

            current = current.copy(
                schemaVersion = 5,
                floatingOverlays = migratedOverlays,
                slideGroups = migratedGroups
            )
        }
        if (current.schemaVersion < 6) {
            val legacyDefaultIds = setOf(
                "lampu_dalam", "lampu_luar", "ac_1", "ac_2", "ac_3", "audio_luar", "audio_dalam"
            )
            val legacyDefaultNames = setOf(
                "LAMPU DALAM",
                "LAMPU LUAR",
                "AC SATU",
                "AC DUA",
                "AC TIGA",
                "AC 1",
                "AC 2",
                "AC 3",
                "AUDIO LUAR",
                "AUDIO DALAM",
                "TOA LUAR",
                "TOA DALAM",
                "AUDIO LUAR (TOA)"
            )
            val migratedSwitches = current.switchSettings.switches.map { ch ->
                if (ch.id.lowercase() in legacyDefaultIds || ch.name.trim().uppercase() in legacyDefaultNames) {
                    ch.copy(
                        id = if (ch.id.lowercase() in legacyDefaultIds) "saklar_${ch.pin}" else ch.id,
                        name = "SAKLAR ${ch.pin}"
                    )
                } else {
                    ch
                }
            }
            current = current.copy(
                schemaVersion = 6,
                switchSettings = current.switchSettings.copy(
                    boardProfile = id.algaffar.jwstv.domain.model.SwitchSettings.normalizeBoardProfile(current.switchSettings.boardProfile),
                    switches = migratedSwitches
                )
            )
        }
        if (current.schemaVersion < 7) {
            val libraryById = LinkedHashMap<String, id.algaffar.jwstv.domain.model.SlideItem>()
            for (sys in id.algaffar.jwstv.domain.model.SlideItem.defaultSystemSlides()) {
                libraryById[sys.id] = sys
            }
            for (item in current.slides) {
                if (item.id.isNotBlank() && item.type != "qr_jumat") {
                    libraryById[item.id] = item.copy(source = item.resolvedSource())
                }
            }
            for (grp in current.slideGroups) {
                for (item in grp.slides) {
                    if (item.id.isNotBlank() && item.type != "qr_jumat" && !libraryById.containsKey(item.id)) {
                        libraryById[item.id] = item.copy(source = item.resolvedSource())
                    }
                }
            }

            val migratedGroups = current.slideGroups.map { grp ->
                val ids = grp.resolvedSlideIds()
                    .filter { libraryById.containsKey(it) }
                    .ifEmpty { id.algaffar.jwstv.domain.model.SlideItem.defaultSystemSlides().map { it.id } }

                val migratedShowInStandbyBox = grp.showInStandbyBox ?: grp.resolvedShowInStandbyBox()
                val migratedShowInFullscreenArea = grp.showInFullscreenArea ?: grp.resolvedShowInFullscreenArea()

                val states = if (grp.targetStates.isNotEmpty()) {
                    grp.targetStates.mapNotNull {
                        id.algaffar.jwstv.domain.model.SlideshowTargetState.fromKey(it)?.key
                    }.distinct()
                } else {
                    buildList {
                        if (grp.showInMain || grp.showInSlideshow) {
                            add(id.algaffar.jwstv.domain.model.SlideshowTargetState.STANDBY.key)
                        }
                        if (grp.showInJumat) add(id.algaffar.jwstv.domain.model.SlideshowTargetState.WAKTU_JUMAT.key)
                        if (grp.showInRamadhan) add(id.algaffar.jwstv.domain.model.SlideshowTargetState.TARAWIH.key)
                        if (grp.showInIdulFitri) add(id.algaffar.jwstv.domain.model.SlideshowTargetState.IDUL_FITRI.key)
                        if (grp.showInIdulAdha) add(id.algaffar.jwstv.domain.model.SlideshowTargetState.IDUL_ADHA.key)
                    }
                }

                val area = if (grp.displayArea.isNotBlank()) {
                    grp.displayArea
                } else {
                    id.algaffar.jwstv.domain.model.SlideshowDisplayArea.BOTH.key
                }

                val qrArea = if (!grp.showQrCard) {
                    id.algaffar.jwstv.domain.model.OverlayRenderArea.HIDDEN.key
                } else {
                    grp.qrRenderArea
                }

                grp.copy(
                    slideIds = ids,
                    slides = ids.mapNotNull { libraryById[it] },
                    displayArea = area,
                    targetStates = states,
                    showInStandbyBox = migratedShowInStandbyBox,
                    showInFullscreenArea = migratedShowInFullscreenArea,
                    qrRenderArea = qrArea
                )
            }

            current = current.copy(
                schemaVersion = 7,
                slides = libraryById.values.toList(),
                slideGroups = migratedGroups.ifEmpty { id.algaffar.jwstv.domain.model.SlideshowGroup.defaultGroups() }
            )
        }
        if (current.schemaVersion < 8) {
            val migratedGroups = current.slideGroups.map { grp ->
                grp.copy(
                    displayArea = grp.derivedDisplayArea().key,
                    standbyExtras = grp.standbyExtras ?: grp.resolvedStandbyExtras(),
                    fullscreenExtras = grp.fullscreenExtras ?: grp.resolvedFullscreenExtras()
                )
            }
            current = current.copy(
                schemaVersion = 8,
                slideGroups = migratedGroups
            )
        }
        if (current.schemaVersion < 9) {
            val migratedStates = id.algaffar.jwstv.domain.model.StateSlideshowConfig.defaultMap().toMutableMap()
            for (state in id.algaffar.jwstv.domain.model.SlideshowTargetState.entries) {
                val existingState = current.stateSlideshows[state.key]
                if (existingState != null) {
                    migratedStates[state.key] = existingState.copy(
                        hudItems = existingState.normalizedHudItems()
                    )
                } else {
                    val matchingGroups = current.resolveConfiguredGroupsForState(state, null)
                    if (matchingGroups.isNotEmpty()) {
                        val mergedSlideIds = matchingGroups.flatMap { it.resolvedSlideIds() }.distinct()
                        val firstGrp = matchingGroups.first()
                        val extras = if (state.supportsDualPresentation) firstGrp.resolvedStandbyExtras() else firstGrp.resolvedFullscreenExtras()
                        val defaultHuds = id.algaffar.jwstv.domain.model.StateSlideshowConfig.defaultHudItemsForState(state.key)
                            .associateBy { it.type }.toMutableMap()
                        val qrIds = extras.normalizedQrContentIds
                        defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.QR_INFAQ.key]?.let {
                            defaultHuds[it.type] = it.copy(
                                visible = id.algaffar.jwstv.domain.model.SlideshowOverlaySettings.QR_CONTENT_INFAQ in qrIds,
                                position = extras.resolvedQrCardPosition
                            )
                        }
                        defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.QR_FINANCE.key]?.let {
                            defaultHuds[it.type] = it.copy(
                                visible = id.algaffar.jwstv.domain.model.SlideshowOverlaySettings.QR_CONTENT_FINANCE in qrIds,
                                position = extras.resolvedQrCardPosition
                            )
                        }
                        defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.LIST_OVERLAY.key]?.let {
                            defaultHuds[it.type] = it.copy(
                                visible = extras.overlayIds.isNotEmpty(),
                                position = extras.normalizedOverlayPosition
                            )
                        }
                        if (!state.supportsDualPresentation) {
                            defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.BRAND.key]?.let {
                                defaultHuds[it.type] = it.copy(visible = firstGrp.showIdentitySimple)
                            }
                            defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.CARD_TANGGAL.key]?.let {
                                defaultHuds[it.type] = it.copy(visible = firstGrp.showDateCard)
                            }
                            defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.CARD_JAM.key]?.let {
                                defaultHuds[it.type] = it.copy(visible = firstGrp.showClockCard)
                            }
                            defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.CARD_NEXT_PRAYER.key]?.let {
                                defaultHuds[it.type] = it.copy(
                                    visible = firstGrp.showNextPrayerCard,
                                    position = firstGrp.normalizedNextPrayerPosition
                                )
                            }
                            defaultHuds[id.algaffar.jwstv.domain.model.HudWidgetType.CAROUSEL_PRAYER_HORIZONTAL.key]?.let {
                                defaultHuds[it.type] = it.copy(visible = firstGrp.showPrayerCarousel)
                            }
                        }
                        migratedStates[state.key] = id.algaffar.jwstv.domain.model.StateSlideshowConfig(
                            stateKey = state.key,
                            enabled = true,
                            slideIds = mergedSlideIds.ifEmpty {
                                id.algaffar.jwstv.domain.model.SlideItem.defaultSystemSlides().map { it.id }
                            },
                            overlayIds = extras.overlayIds,
                            hudItems = defaultHuds.values.toList()
                        )
                    }
                }
            }
            current = current.copy(
                schemaVersion = 9,
                stateSlideshows = migratedStates
            )
        }
        return current
    }

    suspend fun updateSettings(transform: (AppStateSettings) -> AppStateSettings): AppStateSettings {
        return mutex.withLock {
            val updated = transform(_settingsFlow.value)
            persistToDisk(updated)
            _settingsFlow.value = updated
            updated
        }
    }

    suspend fun replaceSettings(newSettings: AppStateSettings) {
        mutex.withLock {
            persistToDisk(newSettings)
            _settingsFlow.value = newSettings
        }
    }

    /**
     * Imports a raw JSON string from a backup file (including legacy Tauri `settings.json`).
     * Automatically normalizes legacy `asset://localhost/` paths to local `jws-assets/` relative paths.
     */
    suspend fun importBackupJson(rawJson: String): Result<AppStateSettings> {
        return runCatching {
            val normalizedJson = migrateLegacyJsonPaths(rawJson)
            val parsed = migrateSettingsSchema(
                jsonSerializer.decodeFromString<AppStateSettings>(normalizedJson),
                fromExistingDisk = true
            )
            replaceSettings(parsed)
            parsed
        }
    }

    fun exportBackupJson(): String {
        return jsonSerializer.encodeToString(_settingsFlow.value)
    }

    private suspend fun persistToDisk(settings: AppStateSettings) = withContext(ioDispatcher) {
        val content = jsonSerializer.encodeToString(settings)
        writeAtomicWithSync(storageFile, content)
        // Maintain verified `.bak` mirror for automatic recovery after sudden power loss
        runCatching { writeAtomicWithSync(backupFile, content) }
    }

    private fun writeAtomicWithSync(targetFile: File, content: String) {
        targetFile.parentFile?.mkdirs()
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        FileOutputStream(tempFile).use { fos ->
            fos.write(content.toByteArray(Charsets.UTF_8))
            fos.flush()
            runCatching { fos.fd.sync() }
        }
        if (!tempFile.renameTo(targetFile)) {
            FileOutputStream(targetFile).use { fos ->
                fos.write(content.toByteArray(Charsets.UTF_8))
                fos.flush()
                runCatching { fos.fd.sync() }
            }
            tempFile.delete()
        }
    }

    companion object {
        /**
         * Normalizes Tauri WebView asset protocol URLs (e.g. `https://asset.localhost/.../jws-assets/...`
         * or `asset://localhost/.../jws-assets/...`) into clean relative `jws-assets/...` paths.
         */
        fun migrateLegacyJsonPaths(rawJson: String): String {
            var cleaned = rawJson
            val regex = Regex("""(?:https?://asset\.localhost/|asset://localhost/)[^"]+""")
            cleaned = regex.replace(cleaned) { matchResult ->
                val decoded = matchResult.value
                    .replace("%5C", "/")
                    .replace("%5c", "/")
                    .replace("%2F", "/")
                    .replace("%2f", "/")
                    .replace("%20", " ")
                    .replace("\\\\", "/")
                val markerIdx = decoded.indexOf("jws-assets/", ignoreCase = true)
                if (markerIdx >= 0) {
                    decoded.substring(markerIdx)
                } else {
                    matchResult.value
                }
            }
            return cleaned
        }
    }
}
