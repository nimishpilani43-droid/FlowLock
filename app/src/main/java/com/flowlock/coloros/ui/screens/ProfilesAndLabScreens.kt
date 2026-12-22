package com.flowlock.coloros.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flowlock.coloros.core.FlowProfile
import com.flowlock.coloros.core.HiddenActivitySpec
import com.flowlock.coloros.data.HiddenActivities
import com.flowlock.coloros.ui.FlowUiState
import com.flowlock.coloros.ui.components.ElasticSurface
import com.flowlock.coloros.ui.components.MiniBadge
import com.flowlock.coloros.ui.components.SelectablePill
import com.flowlock.coloros.ui.theme.LocalFlowPalette

@Composable
fun ProfilesScreen(
    state: FlowUiState,
    onApplyProfile: (FlowProfile) -> Unit,
    onSaveCurrent: (String, String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onRestoreAll: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String, String) -> Boolean,
    onCopyAdbScript: () -> Unit,
    onCopyText: (String, String) -> Unit,
) {
    val palette = LocalFlowPalette.current
    var showSaveDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Profiles & Backup", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                Text(
                    text = "One-tap ColorOS 17 routines, snapshots & ADB scripts",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }

        // Action row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showSaveDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color(0xFF042F2E),
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Snapshot")
                }
                OutlinedButton(
                    onClick = { showExportDialog = onExportJson() },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export JSON")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import JSON")
                }
                OutlinedButton(
                    onClick = onCopyAdbScript,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ADB Script")
                }
            }
        }

        if (state.originalsCount > 0) {
            item {
                ElasticSurface(
                    onClick = onRestoreAll,
                    background = palette.danger.copy(alpha = 0.12f),
                    borderColor = palette.danger.copy(alpha = 0.35f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = palette.danger)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Restore Original Backup",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    "${state.originalsCount} modified key(s) safely recorded",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                        Text("Undo All", color = palette.danger, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Text(
                text = "ROUTINES (${state.allProfiles.size})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textMuted,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        items(state.allProfiles, key = { it.id }) { profile ->
            val accent = Color(profile.accentHex)
            val applying = state.activeProfileApplying == profile.id
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = if (palette.isDark) 0.14f else 0.09f), palette.surfaceGlass)
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(profile.name, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                            MiniBadge(
                                label = if (profile.isBuiltIn) "Preset" else "Custom",
                                color = accent,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(profile.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        MiniBadge(label = "${profile.values.size} settings", color = palette.textMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!profile.isBuiltIn) {
                            IconButton(onClick = { onDeleteProfile(profile.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = palette.danger)
                            }
                        }
                        Button(
                            onClick = { onApplyProfile(profile) },
                            enabled = !applying,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color(0xFF04101A),
                            ),
                        ) {
                            if (applying) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Run")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Save Current Snapshot", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Profile name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description (optional)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCurrent(name, desc)
                        showSaveDialog = false
                    },
                    enabled = name.isNotBlank(),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } },
        )
    }

    showExportDialog?.let { json ->
        AlertDialog(
            onDismissRequest = { showExportDialog = null },
            containerColor = palette.surfaceElevated,
            title = { Text("Exported JSON Snapshot", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = json,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 12,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCopyText("JSON Snapshot", json)
                    showExportDialog = null
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy JSON")
                }
            },
            dismissButton = { TextButton(onClick = { showExportDialog = null }) { Text("Close") } },
        )
    }

    if (showImportDialog) {
        var name by remember { mutableStateOf("Imported Profile") }
        var json by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Import JSON Profile", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Profile name") }, singleLine = true)
                    OutlinedTextField(
                        value = json,
                        onValueChange = { json = it; error = null },
                        label = { Text("Paste exported JSON") },
                        minLines = 5,
                        maxLines = 8,
                    )
                    error?.let { Text(it, color = palette.danger, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (onImportJson(name, json)) showImportDialog = false
                    else error = "Invalid JSON format"
                }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun HiddenLabScreen(onNotify: (String) -> Unit) {
    val palette = LocalFlowPalette.current
    val context = LocalContext.current
    val categories = remember {
        listOf("All") + HiddenActivities.items.map { it.category }.distinct()
    }
    var selectedCat by remember { mutableStateOf("All") }
    val filtered = HiddenActivities.items.filter {
        selectedCat == "All" || it.category == selectedCat
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Hidden Lab", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                Text(
                    text = "Launch buried ColorOS 17 & Android system screens safely",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    SelectablePill(
                        label = cat,
                        selected = cat == selectedCat,
                        accent = palette.accentAlt,
                        onClick = { selectedCat = cat },
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { spec ->
            ElasticSurface(
                onClick = {
                    val launched = launchHiddenActivity(context, spec)
                    if (!launched) {
                        onNotify("\"${spec.title}\" is unavailable on this firmware build")
                    }
                },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(spec.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            MiniBadge(label = spec.category, color = palette.accentAlt)
                        }
                        Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        spec.note?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = palette.warn)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Launch",
                        tint = palette.accentAlt,
                    )
                }
            }
        }
    }
}

private fun launchHiddenActivity(context: Context, spec: HiddenActivitySpec): Boolean {
    val candidates = mutableListOf<Intent>()
    if (spec.componentPackage != null && spec.componentClass != null) {
        candidates.add(Intent().apply {
            component = ComponentName(spec.componentPackage, spec.componentClass)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
    if (spec.action != null) {
        candidates.add(Intent(spec.action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
    }
    if (spec.fallbackAction != null) {
        candidates.add(Intent(spec.fallbackAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
    }
    candidates.forEach { intent ->
        val ok = runCatching {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else false
        }.getOrDefault(false)
        if (ok) return true
    }
    return false
}
