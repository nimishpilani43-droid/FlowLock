package com.flowlock.coloros.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowlock.coloros.core.AccessTier
import com.flowlock.coloros.core.ConfidenceLevel
import com.flowlock.coloros.core.SettingsCodec
import com.flowlock.coloros.core.TweakKind
import com.flowlock.coloros.core.TweakSpec
import com.flowlock.coloros.ui.AdbPrompt
import com.flowlock.coloros.ui.NavTab
import com.flowlock.coloros.ui.theme.LocalFlowPalette

/** Elastic Living Flow press wrapper */
@Composable
fun ElasticSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    background: Color = LocalFlowPalette.current.surfaceGlass,
    borderColor: Color = LocalFlowPalette.current.stroke,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "elasticScale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        content()
    }
}

/** ColorOS 17 signature floating translucent pill bottom navigation bar */
@Composable
fun FloatingFlowNavBar(
    current: NavTab,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalFlowPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(palette.navPillBg)
                .border(1.dp, palette.stroke, RoundedCornerShape(32.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavTab.entries.forEach { tab ->
                val active = tab == current
                val bg by animateColorAsState(
                    if (active) palette.accent.copy(alpha = 0.18f) else Color.Transparent,
                    label = "navBg",
                )
                val tint by animateColorAsState(
                    if (active) palette.accent else palette.textMuted,
                    label = "navTint",
                )
                val icon = when (tab) {
                    NavTab.HOME -> Icons.Rounded.DashboardCustomize
                    NavTab.PROFILES -> Icons.Rounded.AutoAwesome
                    NavTab.LAB -> Icons.Rounded.Science
                    NavTab.RAW -> Icons.Rounded.Code
                    NavTab.ACCESS -> Icons.Rounded.Shield
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = tint,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Live interactive preview strip mimicking the ColorOS 17 status bar for QuickStar */
@Composable
fun StatusBarPreviewStrip(
    hiddenValues: Map<String, String>,
    accent: Color,
) {
    val palette = LocalFlowPalette.current
    val showSeconds = hiddenValues["qs_clock_seconds"] == "1"
    val showBatteryPct = hiddenValues["qs_battery_percent"] != "0"

    val iconItems: List<Pair<String, ImageVector>> = listOf(
        "qs_hide_vpn" to Icons.Rounded.Key,
        "qs_hide_alarm" to Icons.Rounded.Alarm,
        "qs_hide_nfc" to Icons.Rounded.Nfc,
        "qs_hide_bluetooth" to Icons.Rounded.Bluetooth,
        "qs_hide_rotate" to Icons.Rounded.ScreenRotation,
        "qs_hide_cast" to Icons.Rounded.Cast,
        "qs_hide_headset" to Icons.Rounded.Headset,
        "qs_hide_wifi" to Icons.Rounded.Wifi,
        "qs_hide_mobile" to Icons.Rounded.SignalCellularAlt,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = if (palette.isDark) 0.18f else 0.14f),
                        palette.surfaceElevated,
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "LIVE STATUS BAR PREVIEW",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (palette.isDark) Color(0xFF05070B) else Color(0xFF1E293B))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (showSeconds) "11:53:42" else "11:53",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                iconItems.forEach { (id, icon) ->
                    val hidden = hiddenValues[id] == "1"
                    if (!hidden) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                if (hiddenValues["qs_hide_volte"] != "1") {
                    Text(
                        text = "VoLTE",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (showBatteryPct) {
                    Text(
                        text = "86%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TweakCard(
    spec: TweakSpec,
    currentValue: String,
    accent: Color,
    onApply: (String) -> Unit,
    onRestore: () -> Unit,
    onCopyAdb: (String) -> Unit,
) {
    val palette = LocalFlowPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surfaceGlass)
            .border(1.dp, palette.stroke, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = spec.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (spec.kind is TweakKind.Toggle || spec.kind is TweakKind.StatusBarIconHide) {
                val onVal = if (spec.kind is TweakKind.Toggle) spec.kind.onValue else "1"
                val offVal = if (spec.kind is TweakKind.Toggle) spec.kind.offValue else "0"
                val checked = currentValue == onVal
                Switch(
                    checked = checked,
                    onCheckedChange = { onApply(if (it) onVal else offVal) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF042F2E),
                        checkedTrackColor = accent,
                        uncheckedThumbColor = palette.textSecondary,
                        uncheckedTrackColor = palette.surfaceElevated,
                        uncheckedBorderColor = palette.stroke,
                    ),
                )
            }
        }

        // Control body for non-toggle tweaks
        when (val kind = spec.kind) {
            is TweakKind.Choice -> {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    kind.options.forEach { opt ->
                        val selected = currentValue == opt.value ||
                            (currentValue.toFloatOrNull() != null &&
                                opt.value.toFloatOrNull() != null &&
                                currentValue.toFloat() == opt.value.toFloat())
                        SelectablePill(
                            label = opt.label,
                            subtitle = opt.subtitle,
                            selected = selected,
                            accent = accent,
                            onClick = { onApply(opt.value) },
                        )
                    }
                }
            }
            is TweakKind.DisplayDensity -> {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Current live density: ${currentValue} dpi",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    kind.presets.forEach { opt ->
                        SelectablePill(
                            label = opt.label,
                            subtitle = if (opt.value == "reset") "Reset" else "${opt.value} dpi",
                            selected = currentValue == opt.value,
                            accent = accent,
                            onClick = { onApply(opt.value) },
                        )
                    }
                }
            }
            is TweakKind.Slider -> {
                val parsed = currentValue.toFloatOrNull()?.coerceIn(kind.min, kind.max)
                    ?: spec.defaultValue.toFloatOrNull()?.coerceIn(kind.min, kind.max)
                    ?: kind.min
                var draft by remember(currentValue) { mutableFloatStateOf(parsed) }
                val displayText = if (kind.formatAsInt) {
                    "${draft.toInt()}${kind.unit}"
                } else {
                    "${SettingsCodec.formatFloatScale(draft)}${kind.unit}"
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Slider(
                        value = draft,
                        onValueChange = { draft = it },
                        onValueChangeFinished = {
                            val out = if (kind.formatAsInt) draft.toInt().toString()
                            else SettingsCodec.formatFloatScale(draft)
                            onApply(out)
                        },
                        valueRange = kind.min..kind.max,
                        steps = ((kind.max - kind.min) / kind.step).toInt().coerceAtLeast(1) - 1,
                        colors = SliderDefaults.colors(
                            thumbColor = accent,
                            activeTrackColor = accent,
                            inactiveTrackColor = palette.surfaceElevated,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
            is TweakKind.TextValue -> {
                var draft by remember(currentValue) { mutableStateOf(currentValue) }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(kind.placeholder, fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { onApply(draft.trim()) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF042F2E),
                        ),
                    ) {
                        Text("Apply")
                    }
                }
                if (kind.suggestions.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        kind.suggestions.forEach { host ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceElevated)
                                    .clickable {
                                        draft = host
                                        onApply(host)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(host, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
            is TweakKind.Toggle, is TweakKind.StatusBarIconHide -> Unit
        }

        // Metadata badges + quick actions
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                MiniBadge(
                    label = "${spec.table.adbName}:${spec.key}",
                    color = palette.textMuted,
                    mono = true,
                )
                if (spec.confidence != ConfidenceLevel.HIGH) {
                    MiniBadge(
                        label = spec.confidence.label,
                        color = if (spec.confidence == ConfidenceLevel.EXPERIMENTAL) palette.warn else palette.accentAlt,
                    )
                }
                if (spec.requiresReboot) {
                    MiniBadge(label = "Reboot", color = palette.danger)
                }
            }
            Row {
                IconButton(
                    onClick = { onCopyAdb(spec.adbCommand(currentValue)) },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy ADB command",
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(
                    onClick = onRestore,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = "Restore original",
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        if (!spec.colorOsNote.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = spec.colorOsNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
fun SelectablePill(
    label: String,
    subtitle: String? = null,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else palette.surfaceElevated)
            .border(
                width = 1.dp,
                color = if (selected) accent else palette.stroke,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else palette.textPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun MiniBadge(
    label: String,
    color: Color,
    mono: Boolean = false,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AdbCommandDialog(
    prompt: AdbPrompt,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    onOpenAccess: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = palette.accent)
            }
        },
        title = {
            Text(prompt.title, color = palette.textPrimary, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniBadge(label = prompt.tier.badge, color = palette.warn)
                Text(
                    text = prompt.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF05070C))
                        .border(1.dp, palette.stroke, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = prompt.command,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = Color(0xFF67E8F9),
                        lineHeight = 16.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCopy(prompt.command)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color(0xFF042F2E),
                ),
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Command")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onDismiss()
                    onOpenAccess()
                }) {
                    Text("Open Access", color = palette.accentAlt)
                }
                OutlinedButton(onClick = onDismiss) {
                    Text("Close", color = palette.textSecondary)
                }
            }
        },
    )
}
