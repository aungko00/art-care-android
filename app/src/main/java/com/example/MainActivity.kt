package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.AppTab
import com.example.ui.MedicationViewModel
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DayDetailSheet
import com.example.ui.screens.RequiredPermissionsGate
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.ArtCareTheme
import com.example.ui.theme.FredokaDisplayFamily

import androidx.core.view.WindowCompat
import com.example.i18n.upgradeStringsFor
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.theme.resolveIsDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MedicationViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = remember(state.settings.language) { stringsFor(state.settings.language) }
            val isDark = resolveIsDark(state.settings.themeMode)

            DisposableEffect(isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
                onDispose {}
            }

            ArtCareTheme(
                themeMode = state.settings.themeMode,
                isMyanmar = state.settings.language == AppLanguage.MYANMAR,
                language = state.settings.language
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    ArtCareAppShell(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtCareAppShell(viewModel: MedicationViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh notification, exact alarm, and local clock when returning to app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClockAndPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Keep greeting and today snapshot synced with device local clock
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            viewModel.refreshClockOnly()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshClockAndPermissions()
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshClockAndPermissions()
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if OEM blocks direct settings screen
            }
        }
    }

    val openAppNotificationSettings: () -> Unit = {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                )
            } catch (_: Exception) {
                // Gracefully ignore if OEM blocks settings navigation
            }
        }
    }

    val openFullScreenIntentSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                openAppNotificationSettings()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var notifPromptAttempted by rememberSaveable { mutableStateOf(false) }

    val allRequiredPermissionsGranted =
        state.hasNotificationPermission &&
            state.canScheduleExactAlarms &&
            state.canUseFullScreenIntent

    if (!allRequiredPermissionsGranted) {
        RequiredPermissionsGate(
            language = state.settings.language,
            hasNotificationPermission = state.hasNotificationPermission,
            canScheduleExactAlarms = state.canScheduleExactAlarms,
            canUseFullScreenIntent = state.canUseFullScreenIntent,
            onLanguageSelected = viewModel::setLanguage,
            onAllowNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val activity = context as? ComponentActivity
                    val shouldShowRationale = activity?.shouldShowRequestPermissionRationale(
                        Manifest.permission.POST_NOTIFICATIONS
                    ) ?: false
                    if (!notifPromptAttempted || shouldShowRationale) {
                        notifPromptAttempted = true
                        requestNotificationPermission()
                    } else {
                        openAppNotificationSettings()
                    }
                } else {
                    openAppNotificationSettings()
                }
            },
            onAllowExactAlarms = openExactAlarmSettings,
            onAllowFullScreenAlerts = openFullScreenIntentSettings
        )
        return
    }

    // Back press on secondary tabs returns cleanly to Today
    BackHandler(enabled = state.selectedTab != AppTab.TODAY) {
        viewModel.selectTab(AppTab.TODAY)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = if (useRail) 12.dp else 4.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(22.dp),
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            },
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("floating_header_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_launcher_emblem),
                                    contentDescription = strings.appTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FredokaDisplayFamily,
                                        fontSize = 19.sp,
                                        lineHeight = 22.sp,
                                        platformStyle = ArtCarePlatformTextStyle,
                                        lineHeightStyle = ArtCareLineHeightStyle
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            LanguageDropdownButton(
                                selectedLanguage = state.settings.language,
                                onLanguageSelected = viewModel::setLanguage
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    BentoFloatingBottomNav(
                        selectedTab = state.selectedTab,
                        items = listOf(
                            NavItemData(AppTab.TODAY, strings.tabToday, Icons.Rounded.Medication, Icons.Outlined.Medication, "nav_today"),
                            NavItemData(AppTab.CALENDAR, strings.tabCalendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
                            NavItemData(AppTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
                        ),
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        listOf(
                            NavItemData(AppTab.TODAY, strings.tabToday, Icons.Rounded.Medication, Icons.Outlined.Medication, "nav_today"),
                            NavItemData(AppTab.CALENDAR, strings.tabCalendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
                            NavItemData(AppTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
                        ).forEach { item ->
                            NavigationRailItem(
                                selected = state.selectedTab == item.tab,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (state.selectedTab == item.tab) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            val movingForward = targetState.ordinal > initialState.ordinal
                            val enter = slideInHorizontally(
                                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                initialOffsetX = { fullWidth -> if (movingForward) fullWidth / 3 else -fullWidth / 3 }
                            ) + fadeIn(animationSpec = tween(durationMillis = 240))
                            val exit = slideOutHorizontally(
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                targetOffsetX = { fullWidth -> if (movingForward) -fullWidth / 3 else fullWidth / 3 }
                            ) + fadeOut(animationSpec = tween(durationMillis = 180))
                            (enter togetherWith exit) using androidx.compose.animation.SizeTransform(clip = false)
                        },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            AppTab.TODAY -> TodayScreen(
                                state = state,
                                onConfirmTaken = viewModel::confirmTodayTaken,
                                onUndoToday = viewModel::undoTodayDose,
                                onUpdateTime = viewModel::setReminderTime,
                                onDayTap = viewModel::openDaySheet,
                                onOpenCalendar = { viewModel.selectTab(AppTab.CALENDAR) },
                                onRequestNotificationPermission = requestNotificationPermission,
                                onOpenExactAlarmSettings = openExactAlarmSettings
                            )

                            AppTab.CALENDAR -> CalendarScreen(
                                state = state,
                                onPrevMonth = viewModel::prevMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpToToday = viewModel::jumpToToday,
                                onDayTap = viewModel::openDaySheet
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onSelectSubTab = viewModel::selectSettingsSubTab,
                                onToggleReminder = viewModel::setReminderEnabled,
                                onUpdateTime = viewModel::setReminderTime,
                                onUpdateMedicationLabel = viewModel::setMedicationLabel,
                                onToggleSound = viewModel::setSoundEnabled,
                                onToggleVibration = viewModel::setVibrationEnabled,
                                onUpdateSnooze = viewModel::setSnoozeMinutes,
                                onSendTestNotification = viewModel::sendTestNotification,
                                onLanguageSelected = viewModel::setLanguage,
                                onSelectTheme = viewModel::setThemeMode,
                                onSelectTone = viewModel::selectTone,
                                onPreviewTone = viewModel::previewTone,
                                onPreviewSelectedTone = viewModel::previewSelectedTone,
                                onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                                onRequestNotificationPermission = requestNotificationPermission,
                                onOpenExactAlarmSettings = openExactAlarmSettings,
                                onClearAllRecords = viewModel::clearAllRecords
                            )
                        }
                    }
                }
            }
        }
    }

    // Shared Day Detail Modal Bottom Sheet
    state.selectedSheetDate?.let { selectedDate ->
        DayDetailSheet(
            dateKey = selectedDate,
            today = state.today,
            language = state.settings.language,
            existingRecord = state.recordsByDate[selectedDate.key],
            onSave = { status, note ->
                viewModel.saveDayEntry(selectedDate, status, note)
            },
            onDelete = {
                viewModel.deleteDayEntry(selectedDate)
            },
            onDismiss = viewModel::closeDaySheet
        )
    }

    // GitHub In-App Update Modal Dialog
    val pendingRelease = state.updateState.pendingRelease
    if (state.updateState.showUpdateDialog && pendingRelease != null) {
        val upgradeStrings = remember(state.settings.language) {
            upgradeStringsFor(state.settings.language)
        }
        UpdateAvailableDialog(
            release = pendingRelease,
            language = state.settings.language,
            upgradeStrings = upgradeStrings,
            isDownloading = state.updateState.isDownloading,
            downloadProgress = state.updateState.downloadProgress,
            downloadedApk = state.updateState.downloadedApk,
            downloadError = state.updateState.downloadError,
            onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
            onInstallDownloaded = viewModel::installDownloadedApk,
            onSkipVersion = viewModel::skipPendingUpdate,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}

@Composable
private fun BentoFloatingBottomNav(
    selectedTab: AppTab,
    items: List<NavItemData>,
    onSelectTab: (AppTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = selectedTab == item.tab
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "nav_pill_bg_${item.testTag}"
                    )
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                        label = "nav_pill_tint_${item.testTag}"
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.testTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = contentTint,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentTint,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemData(
    val tab: AppTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
