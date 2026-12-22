package com.flowlock.coloros.data

import com.flowlock.coloros.core.AccessTier
import com.flowlock.coloros.core.ConfidenceLevel
import com.flowlock.coloros.core.FlowModule
import com.flowlock.coloros.core.ModuleId
import com.flowlock.coloros.core.SettingTable
import com.flowlock.coloros.core.TweakKind
import com.flowlock.coloros.core.TweakOption
import com.flowlock.coloros.core.TweakSpec

/**
 * Curated catalog of real Android & ColorOS 17 (OPlus) customization keys,
 * organized into Samsung Good Lock-style modules.
 */
object TweaksCatalog {

    val modules: List<FlowModule> = listOf(
        FlowModule(
            id = ModuleId.QUICK_STAR,
            name = "QuickStar",
            goodLockCounterpart = "QuickStar",
            tagline = "Status bar icons, clock seconds & indicator clutter",
            accentHex = 0xFF2DD4BFL,
            secondaryHex = 0xFF0EA5E9L,
            tweaks = listOf(
                TweakSpec(
                    id = "qs_clock_seconds",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Show Clock Seconds",
                    description = "Displays seconds (HH:MM:SS) in the status bar clock.",
                    table = SettingTable.SECURE,
                    key = "clock_seconds",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "Works on standard SystemUI; some ColorOS builds override clock layout."
                ),
                TweakSpec(
                    id = "qs_battery_percent",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Battery Percentage",
                    description = "Always show the numeric battery percent in the status bar.",
                    table = SettingTable.SYSTEM,
                    key = "status_bar_show_battery_percent",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_vpn",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide VPN Key Icon",
                    description = "Removes the persistent VPN key icon from the status bar.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("vpn"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_alarm",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Alarm Icon",
                    description = "Keeps alarms active while hiding the status bar alarm clock icon.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("alarm_clock"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_nfc",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide NFC Icon",
                    description = "Hides the NFC badge while keeping tap-to-pay enabled.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("nfc"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_bluetooth",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Bluetooth Icon",
                    description = "Declutters the status bar by hiding the Bluetooth indicator.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("bluetooth"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_rotate",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Rotation Lock Icon",
                    description = "Removes the portrait-lock symbol from the status bar.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("rotate"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_cast",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Cast Icon",
                    description = "Hides the screen-cast indicator icon.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("cast"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_headset",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Headset Icon",
                    description = "Removes the headphone/earbuds indicator from the status bar.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("headset"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_volte",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide VoLTE / HD Icon",
                    description = "Hides carrier HD/VoLTE call icons when supported by SystemUI.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("volte"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM
                ),
                TweakSpec(
                    id = "qs_hide_wifi",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Wi-Fi Icon",
                    description = "For ultra-minimal setups; hides the Wi-Fi signal icon.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("wifi"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "qs_hide_mobile",
                    moduleId = ModuleId.QUICK_STAR,
                    title = "Hide Cellular Bars",
                    description = "Hides mobile signal bars in the status bar.",
                    table = SettingTable.SECURE,
                    key = "icon_blacklist",
                    kind = TweakKind.StatusBarIconHide("mobile"),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
            )
        ),
        FlowModule(
            id = ModuleId.LOCK_STAR,
            name = "LockStar",
            goodLockCounterpart = "LockStar",
            tagline = "Always-On Display, notification privacy & lock timing",
            accentHex = 0xFFA78BFAL,
            secondaryHex = 0xFFEC4899L,
            tweaks = listOf(
                TweakSpec(
                    id = "ls_aod",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Always-On Display (AOD)",
                    description = "Keep ambient clock and Living Flow lighting visible while locked.",
                    table = SettingTable.SECURE,
                    key = "doze_always_on",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "On ColorOS 17, Flux/AOD themes may also require enabling AOD in Settings > Wallpapers & style."
                ),
                TweakSpec(
                    id = "ls_doze_wake_gesture",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Raise / Motion Wake",
                    description = "Wake ambient display automatically when you pick up the phone.",
                    table = SettingTable.SECURE,
                    key = "doze_wake_screen_gesture",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.MEDIUM
                ),
                TweakSpec(
                    id = "ls_show_notifs",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Lock Screen Notifications",
                    description = "Show incoming notification cards on the lock screen.",
                    table = SettingTable.SECURE,
                    key = "lock_screen_show_notifications",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ls_private_notifs",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Show Sensitive Content",
                    description = "Reveal full message text before unlocking. Turn off for max privacy.",
                    table = SettingTable.SECURE,
                    key = "lock_screen_allow_private_notifications",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ls_power_locks",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Power Button Instant Lock",
                    description = "Lock immediately when pressing the side button instead of waiting for grace timeout.",
                    table = SettingTable.SECURE,
                    key = "power_button_instantly_locks",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ls_lock_timeout",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "Lock Grace Timeout",
                    description = "Delay before requiring PIN/biometric after screen turns off.",
                    table = SettingTable.SECURE,
                    key = "lock_screen_lock_after_timeout",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Instant", "0"),
                            TweakOption("5 sec", "5000"),
                            TweakOption("15 sec", "15000"),
                            TweakOption("30 sec", "30000"),
                            TweakOption("1 min", "60000"),
                            TweakOption("5 min", "300000"),
                        )
                    ),
                    defaultValue = "5000",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ls_skip_speed_unlock",
                    moduleId = ModuleId.LOCK_STAR,
                    title = "ColorOS Full Auth Unlock",
                    description = "Enforces full verification rather than fast skip-speed unlock.",
                    table = SettingTable.SECURE,
                    key = "skip_speed_unlock",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "OPlus security key observed across ColorOS builds; toggle off for faster unlock feel."
                ),
            )
        ),
        FlowModule(
            id = ModuleId.FLOW_UP,
            name = "FlowUp",
            goodLockCounterpart = "Home Up",
            tagline = "Living Flow animation speeds, DPI scaling & touch feel",
            accentHex = 0xFF38BDF8L,
            secondaryHex = 0xFF6366F1L,
            tweaks = listOf(
                TweakSpec(
                    id = "fu_window_anim",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Window Animation Scale",
                    description = "Controls speed of app window openings, dialogs, and popups.",
                    table = SettingTable.GLOBAL,
                    key = "window_animation_scale",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "0.0"),
                            TweakOption("0.25x", "0.25", "Ultra snappy"),
                            TweakOption("0.5x", "0.5", "Living Flow crisp"),
                            TweakOption("0.75x", "0.75", "Balanced"),
                            TweakOption("1.0x", "1.0", "Stock"),
                            TweakOption("1.5x", "1.5", "Lush & slow"),
                        )
                    ),
                    defaultValue = "1.0",
                    confidence = ConfidenceLevel.HIGH,
                    colorOsNote = "ColorOS 17 hides an 'Off' option in its UI; setting 0.0–0.25x unlocks instant feel."
                ),
                TweakSpec(
                    id = "fu_transition_anim",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Transition Animation Scale",
                    description = "Speed of page-to-page transitions inside Settings and system apps.",
                    table = SettingTable.GLOBAL,
                    key = "transition_animation_scale",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "0.0"),
                            TweakOption("0.25x", "0.25"),
                            TweakOption("0.5x", "0.5"),
                            TweakOption("0.75x", "0.75"),
                            TweakOption("1.0x", "1.0"),
                            TweakOption("1.5x", "1.5"),
                        )
                    ),
                    defaultValue = "1.0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "fu_animator_scale",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Animator Duration Scale",
                    description = "Controls spring, ripple, and elastic feedback duration across UI elements.",
                    table = SettingTable.GLOBAL,
                    key = "animator_duration_scale",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "0.0"),
                            TweakOption("0.25x", "0.25"),
                            TweakOption("0.5x", "0.5"),
                            TweakOption("0.75x", "0.75"),
                            TweakOption("1.0x", "1.0"),
                            TweakOption("1.5x", "1.5"),
                        )
                    ),
                    defaultValue = "1.0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "fu_display_dpi",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Smallest Width / Display DPI",
                    description = "Shrink UI to fit more icons and content, or enlarge for comfort.",
                    table = SettingTable.SHELL,
                    key = "wm_density",
                    kind = TweakKind.DisplayDensity(
                        listOf(
                            TweakOption("Stock", "reset", "Default DPI"),
                            TweakOption("Compact", "360"),
                            TweakOption("Crisp", "411"),
                            TweakOption("Pro Dense", "450"),
                            TweakOption("Large", "520"),
                        )
                    ),
                    defaultValue = "reset",
                    accessTier = AccessTier.SHIZUKU_SHELL,
                    confidence = ConfidenceLevel.HIGH,
                    colorOsNote = "Applied via `wm density`. Lower numbers make UI elements smaller."
                ),
                TweakSpec(
                    id = "fu_font_scale",
                    moduleId = ModuleId.FLOW_UP,
                    title = "System Font Scale",
                    description = "Fine-tune global text scaling beyond stock slider stops.",
                    table = SettingTable.SYSTEM,
                    key = "font_scale",
                    kind = TweakKind.Slider(min = 0.80f, max = 1.40f, step = 0.05f, unit = "x"),
                    defaultValue = "1.0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "fu_long_press",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Touch & Hold Delay",
                    description = "Adjust how quickly long-press context menus trigger.",
                    table = SettingTable.SECURE,
                    key = "long_press_timeout",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Snappy (250ms)", "250"),
                            TweakOption("Short (400ms)", "400"),
                            TweakOption("Medium (500ms)", "500"),
                            TweakOption("Long (1000ms)", "1000"),
                        )
                    ),
                    defaultValue = "400",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "fu_pointer_speed",
                    moduleId = ModuleId.FLOW_UP,
                    title = "Pointer / Trackpad Speed",
                    description = "Adjust cursor sensitivity for mice, docks, and desktop mode.",
                    table = SettingTable.SYSTEM,
                    key = "pointer_speed",
                    kind = TweakKind.Slider(min = -7f, max = 7f, step = 1f, formatAsInt = true),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
            )
        ),
        FlowModule(
            id = ModuleId.DISPLAY_LAB,
            name = "DisplayLab",
            goodLockCounterpart = "Display Assistant",
            tagline = "Refresh rate lock, OSIE video boost & visual tuning",
            accentHex = 0xFFFB923CL,
            secondaryHex = 0xFFF43F5EL,
            tweaks = listOf(
                TweakSpec(
                    id = "dl_peak_hz",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Peak Refresh Rate",
                    description = "Upper refresh ceiling for UI scrolling and supported apps.",
                    table = SettingTable.SYSTEM,
                    key = "peak_refresh_rate",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("60 Hz", "60.0"),
                            TweakOption("90 Hz", "90.0"),
                            TweakOption("120 Hz", "120.0"),
                            TweakOption("144 Hz", "144.0"),
                            TweakOption("165 Hz", "165.0"),
                        )
                    ),
                    defaultValue = "120.0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "On ColorOS 17 LTPO devices, SystemUI may cap individual apps; pair with Min Refresh Rate."
                ),
                TweakSpec(
                    id = "dl_min_hz",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Minimum Refresh Rate",
                    description = "Raises the refresh floor to prevent 60Hz drops in browsers and recents.",
                    table = SettingTable.SYSTEM,
                    key = "min_refresh_rate",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Adaptive (1 Hz)", "1.0", "Best battery"),
                            TweakOption("60 Hz", "60.0"),
                            TweakOption("90 Hz", "90.0"),
                            TweakOption("120 Hz", "120.0", "Locked fluid"),
                            TweakOption("144 Hz", "144.0"),
                            TweakOption("165 Hz", "165.0"),
                        )
                    ),
                    defaultValue = "60.0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "Some ColorOS builds revert min_refresh_rate after reboot or when battery drops below 20%."
                ),
                TweakSpec(
                    id = "dl_oplus_hz_mode",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "ColorOS Refresh Rate Mode",
                    description = "OPlus internal screen refresh policy flag.",
                    table = SettingTable.SECURE,
                    key = "oplus_customize_screen_refresh_rate",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Auto (0)", "0"),
                            TweakOption("High (1)", "1"),
                            TweakOption("Standard 60Hz (2)", "2"),
                            TweakOption("Max / Unlocked (3)", "3"),
                        )
                    ),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.EXPERIMENTAL,
                    colorOsNote = "Device-dependent OPlus key; mode 3 unlocks max Hz on supported OnePlus/OPPO flagships."
                ),
                TweakSpec(
                    id = "dl_osie",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "OSIE Vision Effect",
                    description = "ColorOS Ultra-clear visual enhancement for supported video apps.",
                    table = SettingTable.SECURE,
                    key = "customize_multimedia_osie",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "Slightly increases display power draw during streaming video playback."
                ),
                TweakSpec(
                    id = "dl_sharpness",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Display Sharpness Enhancer",
                    description = "Enables OPlus hardware-assisted image/video sharpness processing.",
                    table = SettingTable.SECURE,
                    key = "customize_resolution_display_sharpness_switch",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM
                ),
                TweakSpec(
                    id = "dl_timeout",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Screen Timeout",
                    description = "Inactivity duration before the screen automatically sleeps.",
                    table = SettingTable.SYSTEM,
                    key = "screen_off_timeout",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("15s", "15000"),
                            TweakOption("30s", "30000"),
                            TweakOption("1m", "60000"),
                            TweakOption("2m", "120000"),
                            TweakOption("5m", "300000"),
                            TweakOption("10m", "600000"),
                            TweakOption("30m", "1800000"),
                        )
                    ),
                    defaultValue = "60000",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "dl_auto_brightness",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Adaptive Brightness",
                    description = "Automatically tune screen luminance using ambient sensors.",
                    table = SettingTable.SYSTEM,
                    key = "screen_brightness_mode",
                    kind = TweakKind.Toggle(onValue = "1", offValue = "0"),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "dl_night_light",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "Eye Comfort / Night Display",
                    description = "Toggles warm amber tint to reduce blue light at night.",
                    table = SettingTable.SECURE,
                    key = "night_display_activated",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "dl_high_contrast_text",
                    moduleId = ModuleId.DISPLAY_LAB,
                    title = "High-Contrast Text",
                    description = "Adds crisp text outlines across light and dark translucent glass surfaces.",
                    table = SettingTable.SECURE,
                    key = "high_text_contrast_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
            )
        ),
        FlowModule(
            id = ModuleId.SOUND_ASSIST,
            name = "SoundAssist",
            goodLockCounterpart = "SoundAssistant",
            tagline = "Volume safety, haptics, mono balance & system audio",
            accentHex = 0xFF34D399L,
            secondaryHex = 0xFF14B8A6L,
            tweaks = listOf(
                TweakSpec(
                    id = "sa_haptics",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "System Haptic Feedback",
                    description = "Global switch for OPlus linear motor vibration on UI taps.",
                    table = SettingTable.SYSTEM,
                    key = "haptic_feedback_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_safe_volume",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Disable Safe Volume Warning",
                    description = "Bypasses the headphone high-volume popup prompt.",
                    table = SettingTable.GLOBAL,
                    key = "audio_safe_volume_state",
                    kind = TweakKind.Toggle(onValue = "2", offValue = "3"),
                    defaultValue = "3",
                    confidence = ConfidenceLevel.MEDIUM,
                    colorOsNote = "Value 2 = disabled warning, 3 = active protection. Protect your hearing!"
                ),
                TweakSpec(
                    id = "sa_charging_sound",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Charging Chime",
                    description = "Play chime when plugging in SuperVOOC / wireless charger.",
                    table = SettingTable.GLOBAL,
                    key = "charging_sounds_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_lock_sound",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Screen Lock Sounds",
                    description = "Play audio click when locking and unlocking the screen.",
                    table = SettingTable.SYSTEM,
                    key = "lockscreen_sounds_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_touch_sound",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Touch Sounds",
                    description = "Audible tap sound on buttons and navigation controls.",
                    table = SettingTable.SYSTEM,
                    key = "sound_effects_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_dtmf",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Dial Pad Tones",
                    description = "Play DTMF keypad tones in the Phone app.",
                    table = SettingTable.SYSTEM,
                    key = "dtmf_tone",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_mono",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Mono Audio",
                    description = "Combine left and right stereo channels into one balanced stream.",
                    table = SettingTable.SYSTEM,
                    key = "master_mono",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_balance",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Left / Right Audio Balance",
                    description = "Shift stereo channel balance (-1.0 Left to +1.0 Right).",
                    table = SettingTable.SYSTEM,
                    key = "master_balance",
                    kind = TweakKind.Slider(min = -1.0f, max = 1.0f, step = 0.1f),
                    defaultValue = "0.0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "sa_usb_audio",
                    moduleId = ModuleId.SOUND_ASSIST,
                    title = "Disable USB Audio Auto-Route",
                    description = "Stops Android from forcing audio to connected USB accessories.",
                    table = SettingTable.SECURE,
                    key = "usb_audio_automatic_routing_disabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
            )
        ),
        FlowModule(
            id = ModuleId.MULTI_STAR,
            name = "MultiStar",
            goodLockCounterpart = "MultiStar & Routines",
            tagline = "Freeform windows, gaming boost, DNS & battery power",
            accentHex = 0xFFFACC15L,
            secondaryHex = 0xFFF97316L,
            tweaks = listOf(
                TweakSpec(
                    id = "ms_force_resizable",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Force All Apps Resizable",
                    description = "Allow split-screen and floating windows for every installed app.",
                    table = SettingTable.GLOBAL,
                    key = "force_resizable_activities",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH,
                    requiresReboot = true
                ),
                TweakSpec(
                    id = "ms_freeform",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Enable Freeform Windows",
                    description = "Unlocks Android's resizable floating window mode.",
                    table = SettingTable.GLOBAL,
                    key = "enable_freeform_support",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    requiresReboot = true
                ),
                TweakSpec(
                    id = "ms_desktop_mode",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Force External Desktop Mode",
                    description = "Enables experimental desktop layout on external USB-C monitors.",
                    table = SettingTable.GLOBAL,
                    key = "force_desktop_mode_on_external_displays",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM,
                    requiresReboot = true
                ),
                TweakSpec(
                    id = "ms_stay_awake",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Stay Awake While Charging",
                    description = "Prevents screen sleep when plugged into USB/AC/wireless power.",
                    table = SettingTable.GLOBAL,
                    key = "stay_on_while_plugged_in",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "0"),
                            TweakOption("AC only", "1"),
                            TweakOption("USB only", "2"),
                            TweakOption("AC + USB", "3"),
                            TweakOption("All chargers", "7"),
                        )
                    ),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_private_dns_mode",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Private DNS Mode",
                    description = "Switch between Off, Opportunistic, or Custom DoT hostname.",
                    table = SettingTable.GLOBAL,
                    key = "private_dns_mode",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "off"),
                            TweakOption("Auto", "opportunistic"),
                            TweakOption("Custom Host", "hostname"),
                        )
                    ),
                    defaultValue = "opportunistic",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_private_dns_host",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Private DNS Hostname",
                    description = "DNS-over-TLS provider for ad-blocking or encrypted browsing.",
                    table = SettingTable.GLOBAL,
                    key = "private_dns_specifier",
                    kind = TweakKind.TextValue(
                        placeholder = "dns.adguard-dns.com",
                        suggestions = listOf(
                            "dns.adguard-dns.com",
                            "one.one.one.one",
                            "dns.quad9.net",
                            "dns.google",
                        )
                    ),
                    defaultValue = "",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_game_fps_boost",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "OPlus Game FPS Boost",
                    description = "ColorOS Game Space high-frame-rate switch key.",
                    table = SettingTable.SECURE,
                    key = "oplus_games_incerase_frame_rate_switch_key",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.EXPERIMENTAL,
                    colorOsNote = "Uses OPlus's literal internal key spelling ('incerase'). May increase battery drain and heat."
                ),
                TweakSpec(
                    id = "ms_mobile_data_active",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Keep Mobile Data Active",
                    description = "Faster Wi-Fi ↔ 5G handoff when enabled; disable to save standby battery.",
                    table = SettingTable.GLOBAL,
                    key = "mobile_data_always_active",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_adaptive_battery",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Adaptive Battery",
                    description = "Restrict rarely used apps from running in the background.",
                    table = SettingTable.GLOBAL,
                    key = "adaptive_battery_management_enabled",
                    kind = TweakKind.Toggle(),
                    defaultValue = "1",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_low_power_trigger",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Auto Power Saver Threshold",
                    description = "Battery percentage that triggers power saver automatically.",
                    table = SettingTable.GLOBAL,
                    key = "low_power_trigger_level",
                    kind = TweakKind.Choice(
                        listOf(
                            TweakOption("Off", "0"),
                            TweakOption("10%", "10"),
                            TweakOption("15%", "15"),
                            TweakOption("20%", "20"),
                            TweakOption("30%", "30"),
                        )
                    ),
                    defaultValue = "15",
                    confidence = ConfidenceLevel.HIGH
                ),
                TweakSpec(
                    id = "ms_limit_ad_tracking",
                    moduleId = ModuleId.MULTI_STAR,
                    title = "Limit Ad Tracking Flag",
                    description = "Requests apps honor ad-tracking opt-out globally.",
                    table = SettingTable.GLOBAL,
                    key = "advertising_id_limit_ad_tracking",
                    kind = TweakKind.Toggle(),
                    defaultValue = "0",
                    confidence = ConfidenceLevel.MEDIUM
                ),
            )
        ),
    )

    val allTweaks: List<TweakSpec> by lazy { modules.flatMap { it.tweaks } }

    fun moduleById(id: ModuleId): FlowModule = modules.first { it.id == id }

    fun tweakById(id: String): TweakSpec? = allTweaks.firstOrNull { it.id == id }
}
