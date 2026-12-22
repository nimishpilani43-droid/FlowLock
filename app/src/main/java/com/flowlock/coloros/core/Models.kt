package com.flowlock.coloros.core

import androidx.compose.runtime.Immutable

enum class SettingTable(val label: String, val adbName: String) {
    SYSTEM("System", "system"),
    SECURE("Secure", "secure"),
    GLOBAL("Global", "global"),
    SHELL("Shell", "shell"),
}

enum class AccessTier(val badge: String, val description: String) {
    STANDARD("Standard", "Works with Modify System Settings permission"),
    ADB_SECURE("ADB / Shizuku", "Requires WRITE_SECURE_SETTINGS via ADB or Shizuku"),
    SHIZUKU_SHELL("Shizuku", "Requires Shizuku shell access (UID 2000)"),
}

enum class ConfidenceLevel(val label: String) {
    HIGH("Verified"),
    MEDIUM("ColorOS / Device-Dependent"),
    EXPERIMENTAL("Experimental"),
}

enum class ModuleId {
    QUICK_STAR,
    LOCK_STAR,
    FLOW_UP,
    DISPLAY_LAB,
    SOUND_ASSIST,
    MULTI_STAR,
}

sealed interface TweakKind {
    data class Toggle(
        val onValue: String = "1",
        val offValue: String = "0",
    ) : TweakKind

    data class Choice(
        val options: List<TweakOption>,
    ) : TweakKind

    data class Slider(
        val min: Float,
        val max: Float,
        val step: Float,
        val unit: String = "",
        val formatAsInt: Boolean = false,
    ) : TweakKind

    data class TextValue(
        val placeholder: String,
        val suggestions: List<String> = emptyList(),
    ) : TweakKind

    /** Manages a single comma-separated token inside `secure:icon_blacklist` */
    data class StatusBarIconHide(
        val iconToken: String,
    ) : TweakKind

    /** Special shell-backed display density (`wm density`) */
    data class DisplayDensity(
        val presets: List<TweakOption>,
    ) : TweakKind
}

@Immutable
data class TweakOption(
    val label: String,
    val value: String,
    val subtitle: String? = null,
)

@Immutable
data class TweakSpec(
    val id: String,
    val moduleId: ModuleId,
    val title: String,
    val description: String,
    val table: SettingTable,
    val key: String,
    val kind: TweakKind,
    val defaultValue: String,
    val accessTier: AccessTier = when (table) {
        SettingTable.SYSTEM -> AccessTier.STANDARD
        SettingTable.SECURE, SettingTable.GLOBAL -> AccessTier.ADB_SECURE
        SettingTable.SHELL -> AccessTier.SHIZUKU_SHELL
    },
    val confidence: ConfidenceLevel = ConfidenceLevel.HIGH,
    val colorOsNote: String? = null,
    val requiresReboot: Boolean = false,
) {
    fun adbCommand(targetValue: String): String = when (table) {
        SettingTable.SHELL -> if (key == "wm_density") {
            if (targetValue == "reset") "adb shell wm density reset" else "adb shell wm density $targetValue"
        } else {
            "adb shell $targetValue"
        }
        else -> {
            if (targetValue.isEmpty()) {
                "adb shell settings delete ${table.adbName} $key"
            } else {
                "adb shell settings put ${table.adbName} $key ${shellQuote(targetValue)}"
            }
        }
    }

    private fun shellQuote(v: String): String =
        if (v.any { it.isWhitespace() || it == ',' || it == ';' }) "'${v.replace("'", "'\\''")}'" else v
}

@Immutable
data class FlowModule(
    val id: ModuleId,
    val name: String,
    val goodLockCounterpart: String,
    val tagline: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val tweaks: List<TweakSpec>,
)

@Immutable
data class FlowProfile(
    val id: String,
    val name: String,
    val description: String,
    val accentHex: Long,
    val isBuiltIn: Boolean = true,
    val values: Map<String, String>,
)

@Immutable
data class RawSettingEntry(
    val table: SettingTable,
    val key: String,
    val value: String,
)

@Immutable
data class HiddenActivitySpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val componentPackage: String? = null,
    val componentClass: String? = null,
    val action: String? = null,
    val fallbackAction: String? = null,
    val note: String? = null,
)

sealed interface TweakWriteResult {
    data class Success(val method: String, val appliedValue: String) : TweakWriteResult
    data class PermissionRequired(
        val tier: AccessTier,
        val adbCommand: String,
        val reason: String,
    ) : TweakWriteResult
    data class Failed(val message: String, val adbCommand: String) : TweakWriteResult
}

enum class ShizukuState {
    NOT_INSTALLED,
    NOT_RUNNING,
    PERMISSION_REQUIRED,
    CONNECTING,
    READY,
}

@Immutable
data class AccessStatus(
    val canWriteSystem: Boolean = false,
    val hasWriteSecureSettings: Boolean = false,
    val shizukuState: ShizukuState = ShizukuState.NOT_INSTALLED,
    val shizukuUid: Int = -1,
    val shizukuBound: Boolean = false,
) {
    val activeTierLabel: String
        get() = when {
            shizukuState == ShizukuState.READY && shizukuBound -> "Shizuku Shell"
            hasWriteSecureSettings -> "ADB Secure"
            canWriteSystem -> "System Only"
            else -> "Preview / Read-Only"
        }

    val tierScore: Int
        get() {
            var score = 0
            if (canWriteSystem) score++
            if (hasWriteSecureSettings) score++
            if (shizukuState == ShizukuState.READY) score++
            return score
        }
}

@Immutable
data class DeviceSnapshot(
    val brand: String,
    val model: String,
    val marketName: String,
    val androidRelease: String,
    val sdkInt: Int,
    val colorOsVersion: String,
    val isOplusDevice: Boolean,
    val isColorOs17: Boolean,
    val displayResolution: String,
    val densityDpi: Int,
    val currentRefreshRate: Float,
    val maxRefreshRate: Float,
    val supportedRefreshRates: List<Float>,
    val buildId: String,
)
