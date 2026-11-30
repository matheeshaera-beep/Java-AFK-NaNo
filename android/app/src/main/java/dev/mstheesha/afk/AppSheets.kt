package dev.mstheesha.afk

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Unified-height bottom sheet for managing encrypted Microsoft accounts,
 * displaying each account's Minecraft skin head avatar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val accounts by EngineHost.accountsFlow().collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var signingIn by remember { mutableStateOf(false) }
    var deviceCode by remember { mutableStateOf<Pair<String, String>?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<AccountInfo?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(SHEET_HEIGHT_FRACTION)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Microsoft accounts", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) { Text("Done") }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (accounts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "No accounts signed in yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    accounts.forEach { acc ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PlayerAvatar(
                                    uuid = acc.uuid,
                                    name = acc.name,
                                    size = 38.dp,
                                    cornerRadius = 10.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        acc.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        if (acc.key == KeystoreTokenStore.DEFAULT_KEY) "Default"
                                        else "Alt · ${acc.uuid.take(8)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { pendingDelete = acc }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove account")
                                }
                            }
                        }
                    }
                }

                if (statusError != null) {
                    Text(
                        statusError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Button(
                onClick = {
                    if (signingIn) return@Button
                    signingIn = true
                    statusError = null
                    val slotKey = if (accounts.none { it.key == KeystoreTokenStore.DEFAULT_KEY }) {
                        KeystoreTokenStore.DEFAULT_KEY
                    } else {
                        "acct_${UUID.randomUUID().toString().take(8)}"
                    }
                    EngineHost.signInAccount(
                        accountKey = slotKey,
                        onCode = { url, code -> deviceCode = url to code },
                        onResult = { res ->
                            signingIn = false
                            deviceCode = null
                            res.onFailure { statusError = it.message ?: "Sign-in failed" }
                        },
                    )
                },
                enabled = !signingIn,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (signingIn) {
                    ExpressiveLoadingIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        size = 18.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Waiting for sign-in…")
                } else {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Microsoft account")
                }
            }
        }
    }

    pendingDelete?.let { acc ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove account?") },
            text = { Text("Remove \"${acc.name}\" from this device? Servers using it will ask to sign in again.") },
            confirmButton = {
                TextButton(onClick = {
                    EngineHost.clearTokens(acc.key)
                    pendingDelete = null
                }) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    deviceCode?.let { (url, code) ->
        AlertDialog(
            onDismissRequest = { deviceCode = null },
            title = { Text("Finish Microsoft sign-in") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Open $url and enter this code:")
                    Text(
                        code,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("code", code))
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }) { Text("Copy & Open") }
            },
            dismissButton = {
                TextButton(onClick = { deviceCode = null }) { Text("Close") }
            },
        )
    }
}

/**
 * Unified-height, tabbed bottom sheet for app-wide settings:
 * Appearance · Guardrails · Console.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppSettingsSheet(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    val themeMode by Prefs.themeModeFlow.collectAsState()
    val dynamicColor by Prefs.dynamicColorFlow.collectAsState()
    val wifiOnly by Prefs.wifiOnlyFlow.collectAsState()
    val batteryGuard by Prefs.batteryGuardFlow.collectAsState()
    val maxBots by Prefs.maxBotsFlow.collectAsState()
    val timestamps by Prefs.chatTimestampsFlow.collectAsState()
    val quickCmds by Prefs.quickCommandsFlow.collectAsState()
    var quickCmdsText by remember { mutableStateOf(quickCmds.joinToString("\n")) }

    var ignoringBatteryOpt by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ignoringBatteryOpt = isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(SHEET_HEIGHT_FRACTION)
                .navigationBarsPadding(),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("App settings", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) {
                    Text("Done", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(6.dp))

            val tabs = listOf("Appearance", "Guardrails", "Console")
            PrimaryTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = pagerState.currentPage == idx,
                        onClick = {
                            if (pagerState.currentPage != idx) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    if (reduced) pagerState.scrollToPage(idx)
                                    else pagerState.animateScrollToPage(idx)
                                }
                            }
                        },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.Top,
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (page) {
                        0 -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Theme",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        ThemeMode.entries.forEach { mode ->
                                            FilterChip(
                                                selected = themeMode == mode,
                                                onClick = { Prefs.setThemeMode(context, mode) },
                                                label = { Text(mode.label) },
                                            )
                                        }
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text("Material You colors", style = MaterialTheme.typography.bodyLarge)
                                            Switch(
                                                checked = dynamicColor,
                                                onCheckedChange = { Prefs.setDynamicColor(context, it) },
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "About & Support",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        "Open-source under GPL-3.0. Found an issue or want to inspect the code?",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { openExternalUrl(context, GITHUB_REPO_URL) },
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Source Code", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        FilledTonalButton(
                                            onClick = { openExternalUrl(context, buildBugReportUrl()) },
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Report a Bug", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Power & network",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Background execution", style = MaterialTheme.typography.bodyLarge)
                                        if (ignoringBatteryOpt) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                            ) {
                                                Text(
                                                    "Unrestricted",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                        } else {
                                            TextButton(onClick = { requestIgnoreBatteryOptimizations(context) }) {
                                                Text("Allow")
                                            }
                                        }
                                    }
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Wi-Fi only", style = MaterialTheme.typography.bodyLarge)
                                        Switch(
                                            checked = wifiOnly,
                                            onCheckedChange = { v ->
                                                Prefs.setWifiOnly(context, v)
                                                if (AppGraph.hasActiveSessions()) {
                                                    context.startService(
                                                        Intent(context, AfkService::class.java)
                                                            .setAction(AfkService.ACTION_REFRESH_GUARD),
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Limits",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Auto-stop on low battery", style = MaterialTheme.typography.bodyMedium)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(0 to "Off", 10 to "10%", 15 to "15%", 20 to "20%").forEach { (pct, label) ->
                                                FilterChip(
                                                    selected = batteryGuard == pct,
                                                    onClick = { Prefs.setBatteryGuardPercent(context, pct) },
                                                    label = { Text(label) },
                                                )
                                            }
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Max concurrent bots", style = MaterialTheme.typography.bodyMedium)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(0 to "Unlimited", 3 to "3", 6 to "6", 10 to "10").forEach { (cap, label) ->
                                                FilterChip(
                                                    selected = maxBots == cap,
                                                    onClick = { Prefs.setMaxBots(context, cap) },
                                                    label = { Text(label) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Chat console",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Show chat timestamps", style = MaterialTheme.typography.bodyLarge)
                                        Switch(
                                            checked = timestamps,
                                            onCheckedChange = { Prefs.setChatTimestamps(context, it) },
                                        )
                                    }
                                    OutlinedTextField(
                                        value = quickCmdsText,
                                        onValueChange = {
                                            quickCmdsText = it
                                            val list = it.split('\n').map { s -> s.trim() }.filter { s -> s.isNotEmpty() }
                                            Prefs.setQuickCommands(context, list)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Quick commands (one per line)") },
                                        minLines = 3,
                                        maxLines = 5,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SettingsFooter()
        }
    }
}

@Composable
private fun SettingsFooter() {
    val activeCount by AppGraph.activeCount.collectAsState(initial = 0)
    var stats by remember { mutableStateOf<AppStats?>(null) }
    var smoothCpu by remember { mutableFloatStateOf(0f) }

    // Sample once on open (plus one short delta for CPU%), then only keep polling
    // while bots are actually running — zero wakeups when idle.
    LaunchedEffect(activeCount > 0) {
        val first = withContext(Dispatchers.IO) { ResourceMonitor.sample() }
        stats = first
        if (activeCount <= 0) {
            delay(1500)
            val second = withContext(Dispatchers.IO) { ResourceMonitor.sample() }
            stats = second
            smoothCpu = second.cpuPercent
            return@LaunchedEffect
        }
        while (true) {
            delay(4000)
            val sample = withContext(Dispatchers.IO) { ResourceMonitor.sample() }
            stats = sample
            smoothCpu =
                if (smoothCpu == 0f) sample.cpuPercent
                else smoothCpu * 0.65f + sample.cpuPercent * 0.35f
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stats?.let { "CPU %.0f%% · RAM %d MB".format(smoothCpu, it.rssMB) } ?: "Sampling…",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "Java AFK NaNo v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(PowerManager::class.java)
    return pm?.isIgnoringBatteryOptimizations(context.packageName) == true
}

private const val GITHUB_REPO_URL = "https://github.com/matheeshaera-beep/Java-AFK-NaNo"
private const val GITHUB_NEW_ISSUE_URL = "https://github.com/matheeshaera-beep/Java-AFK-NaNo/issues/new"

private fun buildBugReportUrl(): String {
    val device = listOf(Build.MANUFACTURER, Build.MODEL)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" ")
    val body = buildString {
        appendLine("## Describe the bug")
        appendLine()
        appendLine()
        appendLine("## Steps to reproduce")
        appendLine("1. ")
        appendLine()
        appendLine("## Environment")
        appendLine("- **App version:** v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        appendLine("- **Android version:** Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("- **Device model:** $device")
        appendLine("- **Minecraft server version & software:** ")
    }
    return Uri.parse(GITHUB_NEW_ISSUE_URL)
        .buildUpon()
        .appendQueryParameter("template", "bug_report.md")
        .appendQueryParameter("body", body)
        .build()
        .toString()
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

private fun requestIgnoreBatteryOptimizations(context: Context) {
    if (isIgnoringBatteryOptimizations(context)) return
    try {
        context.startActivity(
            Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: Exception) {
        }
    }
}
