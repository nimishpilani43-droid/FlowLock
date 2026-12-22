package com.flowlock.coloros.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowlock.coloros.core.RawSettingEntry
import com.flowlock.coloros.core.SettingTable
import com.flowlock.coloros.core.ShizukuState
import com.flowlock.coloros.ui.FlowUiState
import com.flowlock.coloros.ui.components.MiniBadge
import com.flowlock.coloros.ui.components.SelectablePill
import com.flowlock.coloros.ui.theme.LocalFlowPalette

@Composable
fun RawSettingsScreen(
    state: FlowUiState,
    onSelectTable: (SettingTable) -> Unit,
    onSearchChange: (String) -> Unit,
    onWriteRaw: (SettingTable, String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
) {
    val palette = LocalFlowPalette.current
    var editing by remember { mutableStateOf<RawSettingEntry?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    val filtered = remember(state.rawEntries, state.rawSearch) {
        val q = state.rawSearch.trim()
        if (q.isEmpty()) state.rawEntries
        else state.rawEntries.filter {
            it.key.contains(q, true) || it.value.contains(q, true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Settings Editor", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                    Text(
                        text = "Built-in SetEdit inspector for System, Secure & Global",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                IconButton(
                    onClick = { showAdd = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.18f)),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add setting", tint = palette.accent)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(SettingTable.SYSTEM, SettingTable.SECURE, SettingTable.GLOBAL).forEach { tbl ->
                    SelectablePill(
                        label = tbl.label,
                        selected = tbl == state.rawTable,
                        accent = palette.accent,
                        onClick = { onSelectTable(tbl) },
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { onSelectTable(state.rawTable) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = palette.textSecondary)
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.rawSearch,
                onValueChange = onSearchChange,
                placeholder = { Text("Filter ${state.rawEntries.size} keys in ${state.rawTable.label}…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.rawSearch.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.rawLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = palette.accent)
                }
            }
        } else {
            items(filtered.take(200), key = { "${it.table.adbName}:${it.key}" }) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.stroke, RoundedCornerShape(14.dp))
                        .clickable { editing = entry }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.key,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = entry.value.ifEmpty { "<empty>" },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            color = palette.accentAlt,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = {
                        onCopyText(
                            "ADB command",
                            "adb shell settings put ${entry.table.adbName} ${entry.key} '${entry.value}'"
                        )
                    }) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "Copy",
                            tint = palette.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }

    editing?.let { entry ->
        var value by remember(entry) { mutableStateOf(entry.value) }
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = palette.surfaceElevated,
            title = {
                Column {
                    MiniBadge(label = entry.table.label, color = palette.accent)
                    Spacer(Modifier.height(6.dp))
                    Text(entry.key, fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = palette.textPrimary)
                }
            },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onWriteRaw(entry.table, entry.key, value)
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onWriteRaw(entry.table, entry.key, "")
                        editing = null
                    }) { Text("Delete", color = palette.danger) }
                    TextButton(onClick = { editing = null }) { Text("Cancel") }
                }
            },
        )
    }

    if (showAdd) {
        var key by remember { mutableStateOf("") }
        var value by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Add ${state.rawTable.label} Key", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("Setting key") }, singleLine = true)
                    OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Value") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWriteRaw(state.rawTable, key, value)
                        showAdd = false
                    },
                    enabled = key.isNotBlank(),
                ) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun AccessHubScreen(
    state: FlowUiState,
    grantSecureCommand: String,
    onRequestShizuku: () -> Unit,
    onRefreshAccess: () -> Unit,
    onCopyText: (String, String) -> Unit,
) {
    val palette = LocalFlowPalette.current
    val context = LocalContext.current
    val access = state.access

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Access Hub", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                    Text(
                        text = "No-root permissions for ColorOS 17 customization",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                IconButton(onClick = onRefreshAccess) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh status", tint = palette.accent)
                }
            }
        }

        // Tier 1: Modify System Settings
        item {
            AccessTierCard(
                step = "TIER 1",
                title = "Modify System Settings",
                subtitle = "Unlocks refresh rate, font scale, battery %, haptics & screen timeout.",
                granted = access.canWriteSystem,
                statusText = if (access.canWriteSystem) "Granted" else "Not granted",
                actionLabel = if (access.canWriteSystem) "Open Settings" else "Grant Permission",
                onAction = {
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                },
            )
        }

        // Tier 2: WRITE_SECURE_SETTINGS via ADB
        item {
            AccessTierCard(
                step = "TIER 2",
                title = "Secure & Global Settings (ADB)",
                subtitle = "One-time ADB grant persists across reboots. Unlocks QuickStar icon hiding, animations, AOD, Private DNS & Freeform.",
                granted = access.hasWriteSecureSettings,
                statusText = if (access.hasWriteSecureSettings) "Granted" else "Run ADB once",
                command = grantSecureCommand,
                actionLabel = "Copy ADB Grant",
                onAction = { onCopyText("ADB grant command", grantSecureCommand) },
            )
        }

        // Tier 3: Shizuku Shell Bridge
        item {
            val shizukuStatusLabel = when (access.shizukuState) {
                ShizukuState.READY -> "Connected (UID ${access.shizukuUid})"
                ShizukuState.CONNECTING -> "Binding shell…"
                ShizukuState.PERMISSION_REQUIRED -> "Permission needed"
                ShizukuState.NOT_RUNNING -> "Shizuku not running"
                ShizukuState.NOT_INSTALLED -> "Shizuku not installed"
            }
            val shizukuAction = when (access.shizukuState) {
                ShizukuState.READY -> "Refresh Bridge"
                ShizukuState.PERMISSION_REQUIRED -> "Authorize Shizuku"
                ShizukuState.NOT_RUNNING -> "Open Shizuku"
                ShizukuState.NOT_INSTALLED -> "Check Again"
                ShizukuState.CONNECTING -> "Connecting…"
            }
            AccessTierCard(
                step = "TIER 3",
                title = "Shizuku Shell Bridge (UID 2000)",
                subtitle = "Full non-root shell power for `wm density` DPI changes and restricted OPlus keys without a PC.",
                granted = access.shizukuState == ShizukuState.READY,
                statusText = shizukuStatusLabel,
                actionLabel = shizukuAction,
                onAction = {
                    when (access.shizukuState) {
                        ShizukuState.PERMISSION_REQUIRED -> onRequestShizuku()
                        ShizukuState.NOT_RUNNING -> {
                            val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                            if (launch != null) runCatching { context.startActivity(launch) }
                            else onRefreshAccess()
                        }
                        else -> onRefreshAccess()
                    }
                },
            )
        }

        // ColorOS 17 setup tips card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.warn.copy(alpha = 0.09f))
                    .border(1.dp, palette.warn.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = palette.warn)
                    Text(
                        "ColorOS 17 / OPlus Setup Tips",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                }
                Text(
                    "1. Open Developer options → turn ON \"Disable permission monitoring\" (or OFF \"Permission monitoring\") so ColorOS does not block Shizuku or ADB grants.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Text(
                    "2. Enable \"Disable adb authorization timeout\" so Wireless Debugging stays paired.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Text(
                    "3. Whitelist FlowLock and Shizuku in Battery optimization to keep Quick Settings tiles responsive.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                OutlinedButton(onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }) {
                    Text("Open Developer Options")
                }
            }
        }

        // Recent change history
        if (state.history.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                    Text("RECENT CHANGES", style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
                }
            }
            items(state.history.take(12)) { line ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.stroke, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = line,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccessTierCard(
    step: String,
    title: String,
    subtitle: String,
    granted: Boolean,
    statusText: String,
    command: String? = null,
    actionLabel: String,
    onAction: () -> Unit,
) {
    val palette = LocalFlowPalette.current
    val tone = if (granted) palette.ok else palette.warn
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surfaceGlass)
            .border(1.dp, tone.copy(alpha = if (granted) 0.45f else 0.25f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = tone,
                )
                Column {
                    Text(step, style = MaterialTheme.typography.labelSmall, color = tone, fontWeight = FontWeight.Bold)
                    Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
            }
            MiniBadge(label = statusText, color = tone)
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        if (!command.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF05070C))
                    .border(1.dp, palette.stroke, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = command,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF67E8F9),
                )
            }
        }
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (granted) palette.surfaceElevated else palette.accent,
                contentColor = if (granted) palette.textPrimary else Color(0xFF042F2E),
            ),
        ) {
            Text(actionLabel)
        }
    }
}
