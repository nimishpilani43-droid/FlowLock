package com.flowlock.coloros

import com.flowlock.coloros.core.SettingTable
import com.flowlock.coloros.core.SettingsCodec
import com.flowlock.coloros.data.BuiltInProfiles
import com.flowlock.coloros.data.TweaksCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlowLockCoreTest {

    @Test
    fun blacklistAddRemoveAndCheck() {
        val initial = "vpn, alarm_clock"
        assertTrue(SettingsCodec.isIconHidden(initial, "vpn"))
        assertTrue(SettingsCodec.isIconHidden(initial, "alarm_clock"))
        assertFalse(SettingsCodec.isIconHidden(initial, "nfc"))

        val withNfc = SettingsCodec.updateBlacklist(initial, "nfc", hide = true)
        assertEquals("vpn,alarm_clock,nfc", withNfc)

        val withoutVpn = SettingsCodec.updateBlacklist(withNfc, "vpn", hide = false)
        assertEquals("alarm_clock,nfc", withoutVpn)
        assertFalse(SettingsCodec.isIconHidden(withoutVpn, "vpn"))
    }

    @Test
    fun blacklistHandlesNullAndEmpty() {
        assertTrue(SettingsCodec.parseBlacklist(null).isEmpty())
        assertTrue(SettingsCodec.parseBlacklist("   ").isEmpty())
        assertEquals("rotate", SettingsCodec.updateBlacklist(null, "rotate", hide = true))
        assertEquals("", SettingsCodec.updateBlacklist("rotate", "rotate", hide = false))
    }

    @Test
    fun floatScaleFormatting() {
        assertEquals("1.0", SettingsCodec.formatFloatScale(1.0f))
        assertEquals("0.5", SettingsCodec.formatFloatScale(0.5f))
        assertEquals("0.25", SettingsCodec.formatFloatScale(0.25f))
        assertEquals("1.2", SettingsCodec.formatFloatScale(1.20f))
    }

    @Test
    fun adbCommandGenerationAndQuoting() {
        val windowSpec = TweaksCatalog.tweakById("fu_window_anim")
        assertNotNull(windowSpec)
        assertEquals(
            "adb shell settings put global window_animation_scale 0.5",
            windowSpec!!.adbCommand("0.5")
        )

        val dnsSpec = TweaksCatalog.tweakById("ms_private_dns_host")!!
        assertEquals(
            "adb shell settings delete global private_dns_specifier",
            dnsSpec.adbCommand("")
        )

        val densitySpec = TweaksCatalog.tweakById("fu_display_dpi")!!
        assertEquals(SettingTable.SHELL, densitySpec.table)
        assertEquals("adb shell wm density reset", densitySpec.adbCommand("reset"))
        assertEquals("adb shell wm density 411", densitySpec.adbCommand("411"))
    }

    @Test
    fun batchAdbScriptContainsGrantHintAndCommands() {
        val script = SettingsCodec.buildBatchAdbScript(
            title = "Test Preset",
            commands = listOf(
                "adb shell settings put global window_animation_scale 0.5",
                "adb shell settings put global window_animation_scale 0.5",
                "adb shell settings put system peak_refresh_rate 120.0",
            )
        )
        assertTrue(script.contains("WRITE_SECURE_SETTINGS"))
        assertTrue(script.contains("Test Preset"))
        val occurrences = Regex("window_animation_scale").findAll(script).count()
        assertEquals(1, occurrences)
    }

    @Test
    fun catalogAndProfilesIntegrity() {
        val allIds = TweaksCatalog.allTweaks.map { it.id }
        assertEquals("Duplicate tweak IDs detected", allIds.size, allIds.toSet().size)
        assertEquals(6, TweaksCatalog.modules.size)
        TweaksCatalog.modules.forEach { mod ->
            assertTrue("Module ${mod.name} must have tweaks", mod.tweaks.isNotEmpty())
        }
        BuiltInProfiles.profiles.forEach { profile ->
            assertTrue("Profile ${profile.name} must have values", profile.values.isNotEmpty())
            profile.values.keys.forEach { tweakId ->
                assertNotNull(
                    "Profile ${profile.name} references unknown tweak ID: $tweakId",
                    TweaksCatalog.tweakById(tweakId)
                )
            }
        }
    }
}
