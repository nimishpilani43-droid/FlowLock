package com.flowlock.coloros.data

import android.provider.Settings
import com.flowlock.coloros.core.HiddenActivitySpec

/**
 * Curated hidden and hard-to-reach Android & ColorOS 17 system screens.
 * Every entry is resolved via PackageManager before launching so it never crashes.
 */
object HiddenActivities {
    val items: List<HiddenActivitySpec> = listOf(
        HiddenActivitySpec(
            id = "notif_history",
            title = "Notification History",
            subtitle = "View dismissed and snoozed alerts",
            category = "System UI",
            componentPackage = "com.android.settings",
            componentClass = "com.android.settings.Settings\$NotificationStationActivity",
            fallbackAction = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
        ),
        HiddenActivitySpec(
            id = "dev_options",
            title = "Developer Options",
            subtitle = "Toggle Wireless Debugging & Permission monitoring",
            category = "Access",
            action = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            note = "On ColorOS, turn OFF 'Permission monitoring' here to keep Shizuku working smoothly."
        ),
        HiddenActivitySpec(
            id = "wireless_debug",
            title = "Wireless Debugging",
            subtitle = "Direct jump for Shizuku pairing",
            category = "Access",
            componentPackage = "com.android.settings",
            componentClass = "com.android.settings.Settings\$WirelessDebuggingActivity",
            fallbackAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        ),
        HiddenActivitySpec(
            id = "radio_info",
            title = "Radio & 5G Network Info",
            subtitle = "Force NR/LTE modes & inspect signal dBm",
            category = "Radio",
            componentPackage = "com.android.phone",
            componentClass = "com.android.phone.settings.RadioInfo",
            fallbackAction = Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            note = "Hidden on some regional ColorOS firmware builds."
        ),
        HiddenActivitySpec(
            id = "testing_settings",
            title = "Android Testing Menu",
            subtitle = "Phone info, usage stats & Wi-Fi info",
            category = "Radio",
            componentPackage = "com.android.settings",
            componentClass = "com.android.settings.TestingSettings",
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS
        ),
        HiddenActivitySpec(
            id = "private_dns",
            title = "Network & Private DNS",
            subtitle = "Configure encrypted DNS-over-TLS",
            category = "Connectivity",
            action = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS
        ),
        HiddenActivitySpec(
            id = "display_settings",
            title = "Display & Brightness",
            subtitle = "Stock ColorOS refresh rate & screen color",
            category = "Display",
            action = Settings.ACTION_DISPLAY_SETTINGS
        ),
        HiddenActivitySpec(
            id = "battery_optimization",
            title = "Battery Optimization",
            subtitle = "Whitelist FlowLock & Shizuku from Athena/Powerkeeper",
            category = "Power",
            action = Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
        ),
        HiddenActivitySpec(
            id = "sound_settings",
            title = "Sound & Vibration",
            subtitle = "Haptics, ringtones & spatial audio",
            category = "Audio",
            action = Settings.ACTION_SOUND_SETTINGS
        ),
        HiddenActivitySpec(
            id = "accessibility",
            title = "Accessibility Services",
            subtitle = "Text contrast, mono audio & animation removal",
            category = "System UI",
            action = Settings.ACTION_ACCESSIBILITY_SETTINGS
        ),
        HiddenActivitySpec(
            id = "write_system",
            title = "Modify System Settings",
            subtitle = "Grant FlowLock direct System table write permission",
            category = "Access",
            action = Settings.ACTION_MANAGE_WRITE_SETTINGS
        ),
        HiddenActivitySpec(
            id = "usage_access",
            title = "Usage Data Access",
            subtitle = "Manage app usage permissions",
            category = "Privacy",
            action = Settings.ACTION_USAGE_ACCESS_SETTINGS
        ),
        HiddenActivitySpec(
            id = "demo_mode",
            title = "System UI Demo Mode",
            subtitle = "Clean 100% battery / full bars for screenshots",
            category = "System UI",
            componentPackage = "com.android.systemui",
            componentClass = "com.android.systemui.DemoMode",
            fallbackAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        ),
    )
}
