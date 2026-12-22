package com.flowlock.coloros.data

import com.flowlock.coloros.core.FlowProfile

/**
 * Ready-to-run Good Lock-style routines/presets that apply coordinated setting bundles in one tap.
 */
object BuiltInProfiles {
    val profiles: List<FlowProfile> = listOf(
        FlowProfile(
            id = "living_flow_snappy",
            name = "Living Flow Snappy",
            description = "Crisp 0.5x elastic animations, snappy long-press, and 120Hz fluidity.",
            accentHex = 0xFF38BDF8L,
            values = mapOf(
                "fu_window_anim" to "0.5",
                "fu_transition_anim" to "0.5",
                "fu_animator_scale" to "0.5",
                "fu_long_press" to "250",
                "dl_peak_hz" to "120.0",
            )
        ),
        FlowProfile(
            id = "hz_butter",
            name = "120Hz Butter Lock",
            description = "Locks min and peak refresh rate to 120Hz to stop 60Hz drops in browsers.",
            accentHex = 0xFFFB923CL,
            values = mapOf(
                "dl_peak_hz" to "120.0",
                "dl_min_hz" to "120.0",
                "fu_window_anim" to "0.5",
                "fu_transition_anim" to "0.5",
                "fu_animator_scale" to "0.5",
            )
        ),
        FlowProfile(
            id = "minimal_status",
            name = "Minimal Status Bar",
            description = "Hides VPN, Alarm, NFC, Bluetooth, Rotation, and VoLTE clutter icons.",
            accentHex = 0xFF2DD4BFL,
            values = mapOf(
                "qs_hide_vpn" to "1",
                "qs_hide_alarm" to "1",
                "qs_hide_nfc" to "1",
                "qs_hide_bluetooth" to "1",
                "qs_hide_rotate" to "1",
                "qs_hide_volte" to "1",
                "qs_battery_percent" to "1",
            )
        ),
        FlowProfile(
            id = "battery_max",
            name = "Ultra Endurance",
            description = "Adaptive 1–60Hz, disables always-active data, OSIE off, 30s timeout.",
            accentHex = 0xFF34D399L,
            values = mapOf(
                "dl_peak_hz" to "60.0",
                "dl_min_hz" to "1.0",
                "dl_osie" to "0",
                "dl_timeout" to "30000",
                "ms_mobile_data_active" to "0",
                "ms_adaptive_battery" to "1",
                "ms_low_power_trigger" to "20",
            )
        ),
        FlowProfile(
            id = "gaming_boost",
            name = "Gaming Pro",
            description = "Max Hz, 0.25x animations, FPS boost flag on, disables safe volume popup.",
            accentHex = 0xFFFACC15L,
            values = mapOf(
                "fu_window_anim" to "0.25",
                "fu_transition_anim" to "0.25",
                "fu_animator_scale" to "0.25",
                "dl_peak_hz" to "120.0",
                "dl_min_hz" to "120.0",
                "ms_game_fps_boost" to "1",
                "sa_safe_volume" to "2",
            )
        ),
        FlowProfile(
            id = "stock_balanced",
            name = "Stock Balanced",
            description = "Restores standard 1.0x animations, adaptive brightness, and clean defaults.",
            accentHex = 0xFFA78BFAL,
            values = mapOf(
                "fu_window_anim" to "1.0",
                "fu_transition_anim" to "1.0",
                "fu_animator_scale" to "1.0",
                "fu_long_press" to "400",
                "dl_peak_hz" to "120.0",
                "dl_min_hz" to "60.0",
                "dl_osie" to "0",
                "ms_game_fps_boost" to "0",
            )
        ),
    )
}
