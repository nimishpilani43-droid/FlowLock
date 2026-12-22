package com.flowlock.coloros.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flowlock.coloros.FlowLockApp
import com.flowlock.coloros.core.AccessStatus
import com.flowlock.coloros.core.AccessTier
import com.flowlock.coloros.core.DeviceInfo
import com.flowlock.coloros.core.DeviceSnapshot
import com.flowlock.coloros.core.FlowProfile
import com.flowlock.coloros.core.ModuleId
import com.flowlock.coloros.core.RawSettingEntry
import com.flowlock.coloros.core.SettingTable
import com.flowlock.coloros.core.SettingsCodec
import com.flowlock.coloros.core.TweakSpec
import com.flowlock.coloros.core.TweakWriteResult
import com.flowlock.coloros.data.BuiltInProfiles
import com.flowlock.coloros.data.TweaksCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class NavTab(val label: String) {
    HOME("Modules"),
    PROFILES("Profiles"),
    LAB("Lab"),
    RAW("Editor"),
    ACCESS("Access"),
}

data class AdbPrompt(
    val title: String,
    val reason: String,
    val command: String,
    val tier: AccessTier,
)

data class FlowUiState(
    val tab: NavTab = NavTab.HOME,
    val selectedModule: ModuleId? = null,
    val darkTheme: Boolean = true,
    val device: DeviceSnapshot? = null,
    val access: AccessStatus = AccessStatus(),
    val values: Map<String, String> = emptyMap(),
    val originalsCount: Int = 0,
    val searchQuery: String = "",
    val customProfiles: List<FlowProfile> = emptyList(),
    val history: List<String> = emptyList(),
    val rawTable: SettingTable = SettingTable.SECURE,
    val rawEntries: List<RawSettingEntry> = emptyList(),
    val rawSearch: String = "",
    val rawLoading: Boolean = false,
    val adbPrompt: AdbPrompt? = null,
    val statusMessage: String? = null,
    val activeProfileApplying: String? = null,
) {
    val allProfiles: List<FlowProfile> get() = customProfiles + BuiltInProfiles.profiles
}

class FlowLockViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FlowLockApp
    private val engine = app.settingsEngine
    private val store = app.snapshotStore
    private val shizuku = app.shizukuManager

    private val _state = MutableStateFlow(
        FlowUiState(
            darkTheme = store.isDarkTheme(),
            customProfiles = store.loadCustomProfiles(),
            history = store.loadHistory(),
        )
    )
    val state: StateFlow<FlowUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            shizuku.state.collect { refreshAccess() }
        }
        viewModelScope.launch {
            shizuku.bound.collect { refreshAccess() }
        }
        refreshAll()
    }

    fun refreshAll() {
        val device = DeviceInfo.collect(app)
        val values = linkedMapOf<String, String>()
        TweaksCatalog.allTweaks.forEach { spec ->
            values[spec.id] = engine.readTweakDisplayValue(spec)
        }
        _state.update {
            it.copy(
                device = device,
                access = engine.checkAccessStatus(),
                values = values,
                originalsCount = store.getAllOriginals().size,
                customProfiles = store.loadCustomProfiles(),
                history = store.loadHistory(),
            )
        }
    }

    fun refreshAccess() {
        shizuku.refreshState()
        _state.update { it.copy(access = engine.checkAccessStatus()) }
    }

    fun selectTab(tab: NavTab) {
        _state.update { it.copy(tab = tab, selectedModule = if (tab != NavTab.HOME) null else it.selectedModule) }
        if (tab == NavTab.RAW && _state.value.rawEntries.isEmpty()) {
            loadRawTable(_state.value.rawTable)
        }
        if (tab == NavTab.ACCESS) {
            refreshAccess()
        }
    }

    fun openModule(moduleId: ModuleId?) {
        _state.update { it.copy(selectedModule = moduleId, tab = NavTab.HOME) }
    }

    fun updateSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleTheme() {
        val next = !_state.value.darkTheme
        store.setDarkTheme(next)
        _state.update { it.copy(darkTheme = next) }
    }

    fun applyTweak(spec: TweakSpec, newValue: String) {
        viewModelScope.launch {
            when (val res = engine.writeTweak(spec, newValue)) {
                is TweakWriteResult.Success -> {
                    _state.update { cur ->
                        val updated = cur.values.toMutableMap()
                        updated[spec.id] = engine.readTweakDisplayValue(spec)
                        cur.copy(
                            values = updated,
                            originalsCount = store.getAllOriginals().size,
                            history = store.loadHistory(),
                            statusMessage = "${spec.title} updated via ${res.method}",
                        )
                    }
                }
                is TweakWriteResult.PermissionRequired -> {
                    _state.update {
                        it.copy(
                            adbPrompt = AdbPrompt(
                                title = spec.title,
                                reason = res.reason,
                                command = res.adbCommand,
                                tier = res.tier,
                            )
                        )
                    }
                }
                is TweakWriteResult.Failed -> {
                    _state.update {
                        it.copy(
                            adbPrompt = AdbPrompt(
                                title = spec.title,
                                reason = "Could not apply automatically: ${res.message}",
                                command = res.adbCommand,
                                tier = spec.accessTier,
                            )
                        )
                    }
                }
            }
        }
    }

    fun restoreTweak(spec: TweakSpec) {
        viewModelScope.launch {
            when (val res = engine.restoreOriginal(spec)) {
                is TweakWriteResult.Success -> {
                    refreshAll()
                    postMessage("Restored ${spec.title}")
                }
                is TweakWriteResult.PermissionRequired -> {
                    _state.update {
                        it.copy(
                            adbPrompt = AdbPrompt(
                                title = "Restore ${spec.title}",
                                reason = res.reason,
                                command = res.adbCommand,
                                tier = res.tier,
                            )
                        )
                    }
                }
                is TweakWriteResult.Failed -> postMessage("Restore failed: ${res.message}")
            }
        }
    }

    fun restoreAllOriginals() {
        viewModelScope.launch {
            val (ok, fail) = engine.restoreAllOriginals()
            refreshAll()
            postMessage("Restored $ok setting(s)" + if (fail > 0) " • $fail needed ADB/Shizuku" else "")
        }
    }

    fun applyProfile(profile: FlowProfile) {
        viewModelScope.launch {
            _state.update { it.copy(activeProfileApplying = profile.id) }
            var ok = 0
            val fallbackCommands = mutableListOf<String>()
            profile.values.forEach { (tweakId, value) ->
                val spec = TweaksCatalog.tweakById(tweakId) ?: return@forEach
                when (val res = engine.writeTweak(spec, value)) {
                    is TweakWriteResult.Success -> ok++
                    is TweakWriteResult.PermissionRequired -> fallbackCommands.add(res.adbCommand)
                    is TweakWriteResult.Failed -> fallbackCommands.add(res.adbCommand)
                }
            }
            refreshAll()
            _state.update { it.copy(activeProfileApplying = null) }
            if (fallbackCommands.isEmpty()) {
                postMessage("Applied \"${profile.name}\" ($ok tweaks)")
            } else {
                val script = SettingsCodec.buildBatchAdbScript(profile.name, fallbackCommands, app.packageName)
                _state.update {
                    it.copy(
                        adbPrompt = AdbPrompt(
                            title = "${profile.name} — ADB Script",
                            reason = "$ok applied live. ${fallbackCommands.size} setting(s) need WRITE_SECURE_SETTINGS or Shizuku. Copy this script to run via ADB:",
                            command = script,
                            tier = AccessTier.ADB_SECURE,
                        )
                    )
                }
            }
        }
    }

    fun saveCurrentAsProfile(name: String, description: String) {
        if (name.isBlank()) return
        val accents = listOf(0xFF2DD4BFL, 0xFF38BDF8L, 0xFFA78BFAL, 0xFFFB923CL, 0xFF34D399L, 0xFFFACC15L)
        val profile = FlowProfile(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            description = description.trim().ifEmpty { "Saved snapshot from current ColorOS state" },
            accentHex = accents[store.loadCustomProfiles().size % accents.size],
            isBuiltIn = false,
            values = _state.value.values.filterKeys { it != "fu_display_dpi" },
        )
        store.saveCustomProfile(profile)
        _state.update { it.copy(customProfiles = store.loadCustomProfiles()) }
        postMessage("Saved profile \"${profile.name}\"")
    }

    fun deleteCustomProfile(id: String) {
        store.deleteCustomProfile(id)
        _state.update { it.copy(customProfiles = store.loadCustomProfiles()) }
        postMessage("Deleted profile")
    }

    fun buildExportJson(): String {
        val device = _state.value.device ?: DeviceInfo.collect(app)
        return store.exportSnapshotJson(_state.value.values, device)
    }

    fun importProfileFromJson(name: String, json: String): Boolean {
        val parsed = store.parseSnapshotJson(json) ?: return false
        val profile = FlowProfile(
            id = "import_${UUID.randomUUID().toString().take(8)}",
            name = name.ifBlank { "Imported Config" },
            description = "${parsed.size} tweak values imported from JSON",
            accentHex = 0xFFA78BFAL,
            isBuiltIn = false,
            values = parsed,
        )
        store.saveCustomProfile(profile)
        _state.update { it.copy(customProfiles = store.loadCustomProfiles()) }
        postMessage("Imported \"${profile.name}\" (${parsed.size} tweaks)")
        return true
    }

    fun buildFullAdbScript(): String {
        val cmds = TweaksCatalog.allTweaks.mapNotNull { spec ->
            val v = _state.value.values[spec.id] ?: return@mapNotNull null
            if (spec.kind is com.flowlock.coloros.core.TweakKind.StatusBarIconHide) return@mapNotNull null
            if (spec.kind is com.flowlock.coloros.core.TweakKind.DisplayDensity) return@mapNotNull null
            if (v.isEmpty()) null else spec.adbCommand(v)
        }
        return SettingsCodec.buildBatchAdbScript("Current Snapshot", cmds, app.packageName)
    }

    fun loadRawTable(table: SettingTable) {
        _state.update { it.copy(rawTable = table, rawLoading = true) }
        viewModelScope.launch {
            val entries = engine.loadTableEntries(table)
            _state.update { it.copy(rawEntries = entries, rawLoading = false) }
        }
    }

    fun updateRawSearch(query: String) {
        _state.update { it.copy(rawSearch = query) }
    }

    fun writeRawSetting(table: SettingTable, key: String, value: String) {
        if (key.isBlank()) return
        viewModelScope.launch {
            store.recordOriginalIfAbsent(table, key.trim(), engine.readRaw(table, key.trim()))
            when (val res = engine.writeRaw(table, key.trim(), value)) {
                is TweakWriteResult.Success -> {
                    loadRawTable(table)
                    refreshAll()
                    postMessage("Set ${table.adbName}.${key.trim()} = $value")
                }
                is TweakWriteResult.PermissionRequired -> {
                    _state.update {
                        it.copy(
                            adbPrompt = AdbPrompt(
                                title = "${table.label}: ${key.trim()}",
                                reason = res.reason,
                                command = res.adbCommand,
                                tier = res.tier,
                            )
                        )
                    }
                }
                is TweakWriteResult.Failed -> postMessage("Write failed: ${res.message}")
            }
        }
    }

    fun requestShizuku() {
        shizuku.requestPermission()
        postMessage("Requesting Shizuku permission...")
    }

    fun copyToClipboard(label: String, text: String) {
        val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        postMessage("Copied $label to clipboard")
    }

    fun grantSecureCommand(): String = engine.grantSecureSettingsCommand()

    fun dismissAdbPrompt() {
        _state.update { it.copy(adbPrompt = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun postMessage(message: String) {
        _state.update { it.copy(statusMessage = message) }
    }
}
