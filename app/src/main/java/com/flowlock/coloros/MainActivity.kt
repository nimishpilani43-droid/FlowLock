package com.flowlock.coloros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flowlock.coloros.data.BuiltInProfiles
import com.flowlock.coloros.data.TweaksCatalog
import com.flowlock.coloros.ui.FlowLockViewModel
import com.flowlock.coloros.ui.NavTab
import com.flowlock.coloros.ui.components.AdbCommandDialog
import com.flowlock.coloros.ui.components.FloatingFlowNavBar
import com.flowlock.coloros.ui.screens.AccessHubScreen
import com.flowlock.coloros.ui.screens.HiddenLabScreen
import com.flowlock.coloros.ui.screens.ModuleDetailScreen
import com.flowlock.coloros.ui.screens.ModulesHomeScreen
import com.flowlock.coloros.ui.screens.ProfilesScreen
import com.flowlock.coloros.ui.screens.RawSettingsScreen
import com.flowlock.coloros.ui.theme.FlowLockTheme
import com.flowlock.coloros.ui.theme.LocalFlowPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: FlowLockViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()

            FlowLockTheme(darkTheme = state.darkTheme) {
                FlowLockRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun FlowLockRoot(vm: FlowLockViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val palette = LocalFlowPalette.current
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHost.showSnackbar(msg)
        vm.clearMessage()
    }

    BackHandler(enabled = state.selectedModule != null) {
        vm.openModule(null)
    }

    // Living Flow ambient luminous backdrop
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = if (palette.isDark) listOf(
                        Color(0xFF0E2A3A),
                        palette.canvas,
                    ) else listOf(
                        Color(0xFFD9F2F7),
                        palette.canvas,
                    ),
                    center = Offset(180f, 120f),
                    radius = 1200f,
                )
            )
    ) {
        AnimatedContent(
            targetState = Triple(state.tab, state.selectedModule, Unit),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "mainContent",
        ) { (tab, moduleId, _) ->
            when {
                moduleId != null -> {
                    val mod = TweaksCatalog.moduleById(moduleId)
                    ModuleDetailScreen(
                        module = mod,
                        state = state,
                        onBack = { vm.openModule(null) },
                        onApplyTweak = vm::applyTweak,
                        onRestoreTweak = vm::restoreTweak,
                        onCopyAdb = { cmd -> vm.copyToClipboard("ADB command", cmd) },
                    )
                }
                tab == NavTab.HOME -> {
                    ModulesHomeScreen(
                        state = state,
                        onOpenModule = vm::openModule,
                        onSearchChange = vm::updateSearch,
                        onToggleTheme = vm::toggleTheme,
                        onRefresh = vm::refreshAll,
                        onOpenAccess = { vm.selectTab(NavTab.ACCESS) },
                        onApplyTweak = vm::applyTweak,
                        onRestoreTweak = vm::restoreTweak,
                        onCopyAdb = { cmd -> vm.copyToClipboard("ADB command", cmd) },
                        onApplyQuickProfile = { profileId ->
                            BuiltInProfiles.profiles.firstOrNull { it.id == profileId }
                                ?.let(vm::applyProfile)
                        },
                        onRestoreAll = vm::restoreAllOriginals,
                    )
                }
                tab == NavTab.PROFILES -> {
                    ProfilesScreen(
                        state = state,
                        onApplyProfile = vm::applyProfile,
                        onSaveCurrent = vm::saveCurrentAsProfile,
                        onDeleteProfile = vm::deleteCustomProfile,
                        onRestoreAll = vm::restoreAllOriginals,
                        onExportJson = vm::buildExportJson,
                        onImportJson = vm::importProfileFromJson,
                        onCopyAdbScript = {
                            vm.copyToClipboard("ADB script", vm.buildFullAdbScript())
                        },
                        onCopyText = vm::copyToClipboard,
                    )
                }
                tab == NavTab.LAB -> {
                    HiddenLabScreen(onNotify = vm::postMessage)
                }
                tab == NavTab.RAW -> {
                    RawSettingsScreen(
                        state = state,
                        onSelectTable = vm::loadRawTable,
                        onSearchChange = vm::updateRawSearch,
                        onWriteRaw = vm::writeRawSetting,
                        onCopyText = vm::copyToClipboard,
                    )
                }
                tab == NavTab.ACCESS -> {
                    AccessHubScreen(
                        state = state,
                        grantSecureCommand = vm.grantSecureCommand(),
                        onRequestShizuku = vm::requestShizuku,
                        onRefreshAccess = vm::refreshAccess,
                        onCopyText = vm::copyToClipboard,
                    )
                }
            }
        }

        // Floating Snackbar positioned above the pill nav bar
        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = palette.surfaceElevated,
                contentColor = palette.textPrimary,
            )
        }

        // Signature ColorOS 17 Floating Pill Navigation Bar
        FloatingFlowNavBar(
            current = state.tab,
            onSelect = vm::selectTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        state.adbPrompt?.let { prompt ->
            AdbCommandDialog(
                prompt = prompt,
                onDismiss = vm::dismissAdbPrompt,
                onCopy = { vm.copyToClipboard("ADB command", it) },
                onOpenAccess = { vm.selectTab(NavTab.ACCESS) },
            )
        }
    }
}
