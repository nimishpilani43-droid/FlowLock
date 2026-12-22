package com.flowlock.coloros.core

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import kotlin.math.roundToInt

/**
 * Inspects device metadata, ColorOS / OPlus ROM version, and display refresh modes.
 */
object DeviceInfo {

    fun collect(context: Context): DeviceSnapshot {
        val brand = Build.BRAND.orEmpty().replaceFirstChar { it.uppercaseChar() }
        val model = Build.MODEL.orEmpty()
        val marketName = readProp("ro.vendor.oplus.market.name")
            .ifEmpty { readProp("ro.product.marketname") }
            .ifEmpty { "$brand $model".trim() }

        val oplusRom = readProp("ro.build.version.oplusrom.display")
            .ifEmpty { readProp("ro.build.version.oplusrom") }
            .ifEmpty { readProp("ro.build.version.opporom") }
            .ifEmpty { readProp("ro.build.version.realmeui") }
            .ifEmpty { readProp("ro.rom.version") }

        val lowerBrand = Build.BRAND.orEmpty().lowercase()
        val lowerMfg = Build.MANUFACTURER.orEmpty().lowercase()
        val isOplus = oplusRom.isNotEmpty() ||
            lowerBrand in setOf("oppo", "oneplus", "realme") ||
            lowerMfg in setOf("oppo", "oneplus", "realme", "oplus")

        val colorOsDisplay = when {
            oplusRom.isNotEmpty() -> {
                if (oplusRom.contains("ColorOS", ignoreCase = true) ||
                    oplusRom.contains("OxygenOS", ignoreCase = true) ||
                    oplusRom.contains("Realme", ignoreCase = true)
                ) oplusRom else "ColorOS $oplusRom"
            }
            isOplus && Build.VERSION.SDK_INT >= 36 -> "ColorOS 17 (Detected by API)"
            isOplus -> "$brand OS (Android ${Build.VERSION.RELEASE})"
            else -> "Generic Android ${Build.VERSION.RELEASE}"
        }

        val isColorOs17 = colorOsDisplay.contains("17") ||
            (isOplus && Build.VERSION.SDK_INT >= 37) ||
            Build.DISPLAY.contains("17")

        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        val modes = display?.supportedModes.orEmpty()
        val uniqueRates = modes
            .map { (it.refreshRate * 10f).roundToInt() / 10f }
            .distinct()
            .sorted()
            .ifEmpty { listOf(60f) }
        val maxRate = uniqueRates.maxOrNull() ?: 60f
        val curRate = display?.refreshRate ?: 60f
        val metrics = context.resources.displayMetrics
        val resolution = display?.mode?.let { "${it.physicalWidth} × ${it.physicalHeight}" }
            ?: "${metrics.widthPixels} × ${metrics.heightPixels}"

        return DeviceSnapshot(
            brand = brand,
            model = model,
            marketName = marketName,
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            colorOsVersion = colorOsDisplay,
            isOplusDevice = isOplus,
            isColorOs17 = isColorOs17,
            displayResolution = resolution,
            densityDpi = metrics.densityDpi,
            currentRefreshRate = curRate,
            maxRefreshRate = maxRate,
            supportedRefreshRates = uniqueRates,
            buildId = Build.DISPLAY.orEmpty(),
        )
    }

    @SuppressLint("PrivateApi")
    private fun readProp(key: String): String = runCatching {
        val sp = Class.forName("android.os.SystemProperties")
        val get = sp.getMethod("get", String::class.java, String::class.java)
        (get.invoke(null, key, "") as? String).orEmpty().trim()
    }.getOrDefault("")
}
