package com.flowlock.coloros.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flowlock.coloros.core.FlowModule
import com.flowlock.coloros.core.ModuleId
import com.flowlock.coloros.core.TweakSpec
import com.flowlock.coloros.data.BuiltInProfiles
import com.flowlock.coloros.data.TweaksCatalog
import com.flowlock.coloros.ui.FlowUiState
import com.flowlock.coloros.ui.components.ElasticSurface
import com.flowlock.coloros.ui.components.MiniBadge
import com.flowlock.coloros.ui.components.SelectablePill
import com.flowlock.coloros.ui.components.StatusBarPreviewStrip
import com.flowlock.coloros.ui.components.TweakCard
import com.flowlock.coloros.ui.theme.LocalFlowPalette

fun moduleIcon(id: ModuleId): ImageVector = when (id) {
    ModuleId.QUICK_STAR -> Icons.Rounded.Widgets
    ModuleId.LOCK_STAR -> Icons.Rounded.Lock
    ModuleId.FLOW_UP -> Icons.Rounded.AutoAwesomeMotion
    ModuleId.DISPLAY_LAB -> Icons.Rounded.Brightness6
    ModuleId.SOUND_ASSIST -> Icons.Rounded.VolumeUp
    ModuleId.MULTI_STAR -> Icons.Rounded.GridView
}

@Composable
fun ModulesHomeScreen(
    state: FlowUiState,
    onOpenModule: (ModuleId) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onRefresh: () -> Unit,
    onOpenAccess: () -> Unit,
    onApplyTweak: (TweakSpec, String) -> Unit,
    onRestoreTweak: (TweakSpec) -> Unit,
    onCopyAdb: (String) -> Unit,
    onApplyQuickProfile: (String) -> Unit,
    onRestoreAll: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    val query = state.searchQuery.trim()
    val filteredTweaks = if (query.isNotEmpty()) {
        TweaksCatalog.allTweaks.filter {
            it.title.contains(query, true) ||
                it.description.contains(query, true) ||
                it.key.contains(query, true)
        }
    } else emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "FlowLock",
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Good Lock-style suite for ColorOS 17",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = palette.textSecondary)
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = palette.accent,
                        )
                    }
                }
            }
        }

        // Device & Access hero card
        item {
            val device = state.device
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            if (palette.isDark) listOf(Color(0xFF0E293B), Color(0xFF151C2E), Color(0xFF1E1B3A))
                            else listOf(Color(0xFFE0F2FE), Color(0xFFECFDF5), Color(0xFFEEF2FF))
                        )
                    )
                    .border(1.dp, palette.accent.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenAccess)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device?.marketName ?: "Scanning device…",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = device?.let {
                                    "${it.colorOsVersion} • Android ${it.androidRelease} (API ${it.sdkInt})"
                                } ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (state.access.tierScore >= 2) palette.ok.copy(alpha = 0.18f)
                                    else palette.warn.copy(alpha = 0.18f)
                                )
                                .border(
                                    1.dp,
                                    if (state.access.tierScore >= 2) palette.ok.copy(alpha = 0.5f)
                                    else palette.warn.copy(alpha = 0.5f),
                                    RoundedCornerShape(20.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = state.access.activeTierLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.access.tierScore >= 2) palette.ok else palette.warn,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        device?.let {
                            MiniBadge(label = it.displayResolution, color = palette.accentAlt, mono = true)
                            MiniBadge(label = "${it.maxRefreshRate.toInt()} Hz Max", color = palette.accent)
                            MiniBadge(label = "${it.densityDpi} dpi", color = palette.textSecondary, mono = true)
                        }
                        if (state.originalsCount > 0) {
                            MiniBadge(label = "${state.originalsCount} backed up", color = palette.ok)
                        }
                    }
                }
            }
        }

        // Quick action chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    QuickActionChip(
                        icon = Icons.Rounded.Speed,
                        label = "Living Flow 0.5x",
                        accent = Color(0xFF38BDF8),
                        onClick = { onApplyQuickProfile("living_flow_snappy") },
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Rounded.Brightness6,
                        label = "120Hz Lock",
                        accent = Color(0xFFFB923C),
                        onClick = { onApplyQuickProfile("hz_butter") },
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Rounded.Widgets,
                        label = "Clean Status Bar",
                        accent = Color(0xFF2DD4BF),
                        onClick = { onApplyQuickProfile("minimal_status") },
                    )
                }
                if (state.originalsCount > 0) {
                    item {
                        QuickActionChip(
                            icon = Icons.Rounded.Restore,
                            label = "Undo All (${state.originalsCount})",
                            accent = palette.danger,
                            onClick = onRestoreAll,
                        )
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search ${TweaksCatalog.allTweaks.size} ColorOS tweaks or keys…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surfaceGlass,
                    unfocusedContainerColor = palette.surfaceGlass,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.stroke,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (query.isNotEmpty()) {
            item {
                Text(
                    text = "${filteredTweaks.size} matching tweak(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted,
                )
            }
            items(filteredTweaks, key = { it.id }) { spec ->
                val mod = TweaksCatalog.moduleById(spec.moduleId)
                TweakCard(
                    spec = spec,
                    currentValue = state.values[spec.id] ?: spec.defaultValue,
                    accent = Color(mod.accentHex),
                    onApply = { onApplyTweak(spec, it) },
                    onRestore = { onRestoreTweak(spec) },
                    onCopyAdb = onCopyAdb,
                )
            }
        } else {
            item {
                Text(
                    text = "MODULES",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // 2-column Good Lock style module grid
            val rows = TweaksCatalog.modules.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { mod ->
                        ModuleTileCard(
                            module = mod,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenModule(mod.id) },
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceGlass)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ModuleTileCard(
    module: FlowModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    val accent = Color(module.accentHex)
    val secondary = Color(module.secondaryHex)
    ElasticSurface(
        onClick = onClick,
        modifier = modifier,
        background = palette.surfaceGlass,
        borderColor = accent.copy(alpha = if (palette.isDark) 0.28f else 0.35f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                            Color.Transparent,
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(accent, secondary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = moduleIcon(module.id),
                            contentDescription = null,
                            tint = Color(0xFF04101A),
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    MiniBadge(label = "${module.tweaks.size} tweaks", color = accent)
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = module.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = module.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        minLines = 2,
                        maxLines = 2,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Like ${module.goodLockCounterpart}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun ModuleDetailScreen(
    module: FlowModule,
    state: FlowUiState,
    onBack: () -> Unit,
    onApplyTweak: (TweakSpec, String) -> Unit,
    onRestoreTweak: (TweakSpec) -> Unit,
    onCopyAdb: (String) -> Unit,
) {
    val palette = LocalFlowPalette.current
    val accent = Color(module.accentHex)
    val secondary = Color(module.secondaryHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.stroke, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(module.name, style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                    Text(
                        text = "Inspired by Samsung ${module.goodLockCounterpart}",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(accent, secondary))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(moduleIcon(module.id), contentDescription = null, tint = Color(0xFF04101A))
                }
            }
        }

        // Module-specific interactive header preview
        if (module.id == ModuleId.QUICK_STAR) {
            item {
                StatusBarPreviewStrip(hiddenValues = state.values, accent = accent)
            }
        }

        if (module.id == ModuleId.FLOW_UP) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(accent.copy(alpha = 0.10f))
                        .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "ONE-TAP MOTION PRESETS (ALL 3 SCALES)",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Off" to "0.0", "0.25x" to "0.25", "0.5x" to "0.5", "1.0x" to "1.0").forEach { (label, valStr) ->
                            SelectablePill(
                                label = label,
                                selected = state.values["fu_window_anim"] == valStr &&
                                    state.values["fu_transition_anim"] == valStr &&
                                    state.values["fu_animator_scale"] == valStr,
                                accent = accent,
                                onClick = {
                                    listOf("fu_window_anim", "fu_transition_anim", "fu_animator_scale").forEach { id ->
                                        TweaksCatalog.tweakById(id)?.let { onApplyTweak(it, valStr) }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        items(module.tweaks, key = { it.id }) { spec ->
            TweakCard(
                spec = spec,
                currentValue = state.values[spec.id] ?: spec.defaultValue,
                accent = accent,
                onApply = { onApplyTweak(spec, it) },
                onRestore = { onRestoreTweak(spec) },
                onCopyAdb = onCopyAdb,
            )
        }
    }
}
