package com.flowlock.coloros.core

import android.Manifest
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pure helper utilities for CSV status bar icon blacklists and batch ADB scripts.
 * Easily unit-testable without an Android device.
 */
object SettingsCodec {

    fun parseBlacklist(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toCollection(linkedSetOf())
    }

    fun updateBlacklist(raw: String?, token: String, hide: Boolean): String {
        val items = parseBlacklist(raw).toMutableSet()
        if (hide) items.add(token) else items.remove(token)
        return items.joinToString(",")
    }

    fun isIconHidden(raw: String?, token: String): Boolean =
        parseBlacklist(raw).contains(token)

    fun formatFloatScale(value: Float): String {
        val rounded = (value * 100f).toInt() / 100f
        return if (rounded == rounded.toInt().toFloat()) {
            "${rounded.toInt()}.0"
        } else {
            rounded.toString()
        }
    }

    fun buildBatchAdbScript(
        title: String,
        commands: List<String>,
        packageName: String = "com.flowlock.coloros",
    ): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("# FlowLock ($title) — Generated ADB Script")
        appendLine("# Tip: grant permanent direct access once:")
        appendLine("# adb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS")
        appendLine()
        commands.distinct().forEach { appendLine(it) }
    }
}

/**
 * Reads and writes Android & ColorOS 17 settings via the strongest available tier:
 * 1. ContentResolver (`WRITE_SETTINGS` for System, `WRITE_SECURE_SETTINGS` for Secure/Global)
 * 2. Shizuku shell UserService (UID 2000) for anything restricted or shell-only (`wm density`)
 * 3. Graceful fallback returning an exact copyable `adb shell` command.
 */
class SettingsEngine(
    private val context: Context,
    private val shizuku: ShizukuManager,
    val snapshotStore: SnapshotStore,
) {
    private val resolver: ContentResolver get() = context.contentResolver

    fun checkAccessStatus(): AccessStatus = AccessStatus(
        canWriteSystem = runCatching { Settings.System.canWrite(context) }.getOrDefault(false),
        hasWriteSecureSettings = context.checkSelfPermission(
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED,
        shizukuState = shizuku.state.value,
        shizukuUid = shizuku.uid.value,
        shizukuBound = shizuku.bound.value,
    )

    fun readRaw(table: SettingTable, key: String): String? = runCatching {
        when (table) {
            SettingTable.SYSTEM -> Settings.System.getString(resolver, key)
            SettingTable.SECURE -> Settings.Secure.getString(resolver, key)
            SettingTable.GLOBAL -> Settings.Global.getString(resolver, key)
            SettingTable.SHELL -> if (key == "wm_density") {
                context.resources.displayMetrics.densityDpi.toString()
            } else null
        }
    }.getOrNull()

    fun readTweakDisplayValue(spec: TweakSpec): String {
        return when (val kind = spec.kind) {
            is TweakKind.StatusBarIconHide -> {
                val raw = readRaw(SettingTable.SECURE, "icon_blacklist")
                if (SettingsCodec.isIconHidden(raw, kind.iconToken)) "1" else "0"
            }
            is TweakKind.DisplayDensity -> {
                context.resources.displayMetrics.densityDpi.toString()
            }
            else -> readRaw(spec.table, spec.key) ?: spec.defaultValue
        }
    }

    suspend fun writeTweak(spec: TweakSpec, newValue: String): TweakWriteResult =
        withContext(Dispatchers.IO) {
            when (val kind = spec.kind) {
                is TweakKind.StatusBarIconHide -> {
                    val currentRaw = readRaw(SettingTable.SECURE, "icon_blacklist")
                    snapshotStore.recordOriginalIfAbsent(SettingTable.SECURE, "icon_blacklist", currentRaw)
                    val hide = newValue == "1"
                    val updated = SettingsCodec.updateBlacklist(currentRaw, kind.iconToken, hide)
                    writeRaw(SettingTable.SECURE, "icon_blacklist", updated)
                }
                is TweakKind.DisplayDensity -> {
                    val cmd = if (newValue == "reset") "wm density reset" else "wm density $newValue"
                    val fullAdb = "adb shell $cmd"
                    if (shizuku.state.value == ShizukuState.READY && shizuku.bound.value) {
                        shizuku.exec(cmd).fold(
                            onSuccess = {
                                snapshotStore.appendHistory("Shell: $cmd")
                                TweakWriteResult.Success("Shizuku", newValue)
                            },
                            onFailure = { err ->
                                TweakWriteResult.Failed(err.message ?: "Shell failed", fullAdb)
                            }
                        )
                    } else {
                        TweakWriteResult.PermissionRequired(
                            tier = AccessTier.SHIZUKU_SHELL,
                            adbCommand = fullAdb,
                            reason = "Changing display DPI uses `wm density`, which requires Shizuku or ADB.",
                        )
                    }
                }
                else -> {
                    val current = readRaw(spec.table, spec.key)
                    snapshotStore.recordOriginalIfAbsent(spec.table, spec.key, current)
                    writeRaw(spec.table, spec.key, newValue)
                }
            }
        }

    suspend fun writeRaw(table: SettingTable, key: String, value: String): TweakWriteResult =
        withContext(Dispatchers.IO) {
            val adbCmd = if (value.isEmpty()) {
                "adb shell settings delete ${table.adbName} $key"
            } else {
                val quoted = if (value.any { it.isWhitespace() || it == ',' || it == ';' }) {
                    "'${value.replace("'", "'\\''")}'"
                } else value
                "adb shell settings put ${table.adbName} $key $quoted"
            }

            // 1. Try direct ContentResolver for System table
            if (table == SettingTable.SYSTEM && runCatching { Settings.System.canWrite(context) }.getOrDefault(false)) {
                val direct = runCatching {
                    Settings.System.putString(resolver, key, value.ifEmpty { null })
                }
                if (direct.isSuccess) {
                    snapshotStore.appendHistory("system.$key = ${value.ifEmpty { "<deleted>" }}")
                    return@withContext TweakWriteResult.Success("WRITE_SETTINGS", value)
                }
            }

            // 2. Try direct ContentResolver for Secure / Global if WRITE_SECURE_SETTINGS is granted
            val hasSecure = context.checkSelfPermission(
                Manifest.permission.WRITE_SECURE_SETTINGS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasSecure && (table == SettingTable.SECURE || table == SettingTable.GLOBAL)) {
                val direct = runCatching {
                    if (table == SettingTable.SECURE) {
                        Settings.Secure.putString(resolver, key, value.ifEmpty { null })
                    } else {
                        Settings.Global.putString(resolver, key, value.ifEmpty { null })
                    }
                }
                if (direct.isSuccess) {
                    snapshotStore.appendHistory("${table.adbName}.$key = ${value.ifEmpty { "<deleted>" }}")
                    return@withContext TweakWriteResult.Success("WRITE_SECURE_SETTINGS", value)
                }
            }

            // 3. Try Shizuku shell UserService (UID 2000)
            if (shizuku.state.value == ShizukuState.READY && shizuku.bound.value) {
                val shellCmd = if (value.isEmpty()) {
                    "settings delete ${table.adbName} $key"
                } else {
                    val quoted = if (value.any { it.isWhitespace() || it == ',' || it == ';' }) {
                        "'${value.replace("'", "'\\''")}'"
                    } else value
                    "settings put ${table.adbName} $key $quoted"
                }
                val res = shizuku.exec(shellCmd)
                return@withContext res.fold(
                    onSuccess = {
                        snapshotStore.appendHistory("Shizuku: ${table.adbName}.$key = ${value.ifEmpty { "<deleted>" }}")
                        TweakWriteResult.Success("Shizuku", value)
                    },
                    onFailure = { err ->
                        TweakWriteResult.Failed(err.message ?: "Shizuku command failed", adbCmd)
                    }
                )
            }

            // 4. Fallback: tell UI which permission / ADB command unlocks it
            val tier = if (table == SettingTable.SYSTEM) AccessTier.STANDARD else AccessTier.ADB_SECURE
            val reason = when {
                table == SettingTable.SYSTEM ->
                    "Enable \"Modify system settings\" for FlowLock in Access Hub."
                else ->
                    "Grant WRITE_SECURE_SETTINGS via ADB once or connect Shizuku to apply ${table.label} tweaks."
            }
            TweakWriteResult.PermissionRequired(tier, adbCmd, reason)
        }

    suspend fun restoreOriginal(spec: TweakSpec): TweakWriteResult {
        if (spec.kind is TweakKind.DisplayDensity) {
            return writeTweak(spec, "reset")
        }
        val (exists, original) = snapshotStore.getOriginal(spec.table, spec.key)
        val target = if (exists) original.orEmpty() else spec.defaultValue
        val res = writeRaw(spec.table, spec.key, target)
        if (res is TweakWriteResult.Success) {
            snapshotStore.clearOriginal(spec.table, spec.key)
        }
        return res
    }

    suspend fun restoreAllOriginals(): Pair<Int, Int> {
        val all = snapshotStore.getAllOriginals()
        var ok = 0
        var fail = 0
        all.forEach { (id, value) ->
            val parts = id.split(":", limit = 2)
            if (parts.size != 2) return@forEach
            val table = SettingTable.entries.firstOrNull { it.adbName == parts[0] } ?: return@forEach
            val key = parts[1]
            val result = writeRaw(table, key, value.orEmpty())
            if (result is TweakWriteResult.Success) {
                snapshotStore.clearOriginal(table, key)
                ok++
            } else {
                fail++
            }
        }
        return ok to fail
    }

    suspend fun loadTableEntries(table: SettingTable): List<RawSettingEntry> =
        withContext(Dispatchers.IO) {
            val uri = when (table) {
                SettingTable.SYSTEM -> Settings.System.CONTENT_URI
                SettingTable.SECURE -> Settings.Secure.CONTENT_URI
                SettingTable.GLOBAL -> Settings.Global.CONTENT_URI
                SettingTable.SHELL -> return@withContext emptyList()
            }
            runCatching {
                buildList {
                    resolver.query(uri, arrayOf("name", "value"), null, null, "name ASC")
                        ?.use { cursor ->
                            val nameIdx = cursor.getColumnIndex("name")
                            val valIdx = cursor.getColumnIndex("value")
                            while (cursor.moveToNext()) {
                                val k = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                                val v = if (valIdx >= 0) cursor.getString(valIdx).orEmpty() else ""
                                if (k.isNotEmpty()) {
                                    add(RawSettingEntry(table, k, v))
                                }
                            }
                        }
                }
            }.getOrDefault(emptyList())
        }

    fun grantSecureSettingsCommand(): String =
        "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
}
