package com.flowlock.coloros.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists:
 * 1) Original device values captured BEFORE FlowLock edits a key (for lossless 1-tap restore).
 * 2) Custom user-created Good Lock-style profiles.
 * 3) Recent change history for quick auditing.
 */
class SnapshotStore(context: Context) {

    private val prefs = context.getSharedPreferences("flowlock_store", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ORIGINALS = "originals_json"
        private const val KEY_CUSTOM_PROFILES = "custom_profiles_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_MAX_HISTORY = 40
    }

    /** Records [originalValue] only the first time a setting is touched. */
    fun recordOriginalIfAbsent(table: SettingTable, key: String, originalValue: String?) {
        val id = "${table.adbName}:$key"
        val json = loadJsonObject(KEY_ORIGINALS)
        if (!json.has(id)) {
            json.put(id, originalValue ?: "__NULL__")
            prefs.edit().putString(KEY_ORIGINALS, json.toString()).apply()
        }
    }

    fun getOriginal(table: SettingTable, key: String): Pair<Boolean, String?> {
        val id = "${table.adbName}:$key"
        val json = loadJsonObject(KEY_ORIGINALS)
        if (!json.has(id)) return false to null
        val raw = json.optString(id)
        return true to if (raw == "__NULL__") null else raw
    }

    fun getAllOriginals(): Map<String, String?> {
        val json = loadJsonObject(KEY_ORIGINALS)
        val result = linkedMapOf<String, String?>()
        val iter = json.keys()
        while (iter.hasNext()) {
            val k = iter.next()
            val v = json.optString(k)
            result[k] = if (v == "__NULL__") null else v
        }
        return result
    }

    fun clearOriginal(table: SettingTable, key: String) {
        val id = "${table.adbName}:$key"
        val json = loadJsonObject(KEY_ORIGINALS)
        json.remove(id)
        prefs.edit().putString(KEY_ORIGINALS, json.toString()).apply()
    }

    fun clearAllOriginals() {
        prefs.edit().remove(KEY_ORIGINALS).apply()
    }

    fun saveCustomProfile(profile: FlowProfile) {
        val profiles = loadCustomProfiles().toMutableList()
        profiles.removeAll { it.id == profile.id }
        profiles.add(0, profile.copy(isBuiltIn = false))
        val array = JSONArray()
        profiles.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("description", p.description)
                put("accentHex", p.accentHex)
                val vals = JSONObject()
                p.values.forEach { (k, v) -> vals.put(k, v) }
                put("values", vals)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_PROFILES, array.toString()).apply()
    }

    fun deleteCustomProfile(id: String) {
        val remaining = loadCustomProfiles().filterNot { it.id == id }
        val array = JSONArray()
        remaining.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("description", p.description)
                put("accentHex", p.accentHex)
                val vals = JSONObject()
                p.values.forEach { (k, v) -> vals.put(k, v) }
                put("values", vals)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_PROFILES, array.toString()).apply()
    }

    fun loadCustomProfiles(): List<FlowProfile> {
        val raw = prefs.getString(KEY_CUSTOM_PROFILES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val valsObj = obj.optJSONObject("values") ?: JSONObject()
                    val map = linkedMapOf<String, String>()
                    val keys = valsObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        map[k] = valsObj.optString(k)
                    }
                    add(
                        FlowProfile(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            description = obj.optString("description"),
                            accentHex = obj.optLong("accentHex", 0xFF2DD4BFL),
                            isBuiltIn = false,
                            values = map,
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun exportSnapshotJson(currentValues: Map<String, String>, device: DeviceSnapshot): String {
        val root = JSONObject()
        root.put("app", "FlowLock")
        root.put("schema", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put(
            "device",
            JSONObject().apply {
                put("marketName", device.marketName)
                put("colorOs", device.colorOsVersion)
                put("android", device.androidRelease)
                put("build", device.buildId)
            }
        )
        val tweaks = JSONObject()
        currentValues.forEach { (k, v) -> tweaks.put(k, v) }
        root.put("values", tweaks)
        return root.toString(2)
    }

    fun parseSnapshotJson(raw: String): Map<String, String>? = runCatching {
        val obj = JSONObject(raw)
        val valuesObj = obj.optJSONObject("values") ?: obj
        val map = linkedMapOf<String, String>()
        val keys = valuesObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val value = valuesObj.opt(k)
            if (value is String || value is Number || value is Boolean) {
                map[k] = value.toString()
            }
        }
        map.takeIf { it.isNotEmpty() }
    }.getOrNull()

    fun appendHistory(entry: String) {
        val existing = loadHistory().toMutableList()
        existing.add(0, entry)
        val trimmed = existing.take(KEY_MAX_HISTORY)
        val arr = JSONArray()
        trimmed.forEach { arr.put(it) }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadHistory(): List<String> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }
        }.getOrDefault(emptyList())
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)

    fun setDarkTheme(dark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, dark).apply()
    }

    private fun loadJsonObject(key: String): JSONObject {
        val raw = prefs.getString(key, null) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }
}
