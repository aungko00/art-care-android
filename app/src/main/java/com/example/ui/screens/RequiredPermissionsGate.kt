package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.components.Soft3DPillSurface
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.FredokaDisplayFamily
import com.example.ui.theme.statusColors

private data class GateStrings(
    val title: String,
    val subtitle: String,
    val notifTitle: String,
    val notifDesc: String,
    val alarmTitle: String,
    val alarmDesc: String,
    val fullScreenTitle: String,
    val fullScreenDesc: String,
    val allowButton: String,
    val allowedBadge: String,
    val footerNote: String
)

private fun gateStringsFor(language: AppLanguage): GateStrings = when (language) {
    AppLanguage.MYANMAR -> GateStrings(
        title = "လိုအပ်သော ခွင့်ပြုချက်များ ပေးပါ",
        subtitle = "ဆေးသောက်ချိန် Alarm နှင့် Notification များ အချိန်မှန် အမြဲပေါ်စေရန် အောက်ပါခွင့်ပြုချက်အားလုံးကို ခွင့်ပြုမှသာ အက်ပ်ကို အသုံးပြုနိုင်ပါမည်။",
        notifTitle = "Notification ခွင့်ပြုချက်",
        notifDesc = "ဆေးသောက်ချိန် သတိပေးချက်များ ပြသရန် မဖြစ်မနေ လိုအပ်ပါသည်",
        alarmTitle = "အချိန်တိကျ Alarm ခွင့်ပြုချက်",
        alarmDesc = "ဖုန်းအိပ်နေချိန်တွင်ပင် စက္ကန့်မလွဲ အချိန်မှန် မြည်စေရန် လိုအပ်ပါသည်",
        fullScreenTitle = "မျက်နှာပြင်အပြည့် သတိပေးခွင့်",
        fullScreenDesc = "Screen ပိတ်ထားချိန်တွင်လည်း ဆေးသောက်ချိန်ကတ် အပြည့်ပေါ်စေရန် လိုအပ်ပါသည်",
        allowButton = "ခွင့်ပြုမည်",
        allowedBadge = "ခွင့်ပြုပြီး",
        footerNote = "ခွင့်ပြုချက်အားလုံး Allow ပြီးသည်နှင့် အက်ပ်ထဲသို့ အလိုအလျောက် ဝင်ရောက်ပါမည်။"
    )
    else -> GateStrings(
        title = "Required Permissions",
        subtitle = "Allow all notification permissions below so ART Care can deliver reliable, on-time medication alerts before using the app.",
        notifTitle = "Notifications",
        notifDesc = "Required to show your persistent daily medication reminders",
        alarmTitle = "Exact Alarms",
        alarmDesc = "Required to ring precisely on time even while your phone sleeps",
        fullScreenTitle = "Full-Screen Alerts",
        fullScreenDesc = "Required to display your reminder clearly over the lock screen",
        allowButton = "Allow",
        allowedBadge = "Allowed",
        footerNote = "Once every required permission is enabled, the app will unlock automatically."
    )
}

@Composable
fun RequiredPermissionsGate(
    language: AppLanguage,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    canUseFullScreenIntent: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAllowNotifications: () -> Unit,
    onAllowExactAlarms: () -> Unit,
    onAllowFullScreenAlerts: () -> Unit
) {
    val g = remember(language) { gateStringsFor(language) }
    val status = MaterialTheme.statusColors
    val needsExactAlarm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val needsFullScreen = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Floating Pill Header Bar matching main app top bar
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
                            .height(56.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "ART Care",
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
                            selectedLanguage = language,
                            onLanguageSelected = onLanguageSelected
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = g.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = g.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                PermissionGateCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = g.notifTitle,
                    description = g.notifDesc,
                    granted = hasNotificationPermission,
                    allowText = g.allowButton,
                    allowedText = g.allowedBadge,
                    onAllow = onAllowNotifications,
                    testTag = "gate_allow_notifications_button"
                )

                if (needsExactAlarm) {
                    PermissionGateCard(
                        icon = Icons.Rounded.Alarm,
                        title = g.alarmTitle,
                        description = g.alarmDesc,
                        granted = canScheduleExactAlarms,
                        allowText = g.allowButton,
                        allowedText = g.allowedBadge,
                        onAllow = onAllowExactAlarms,
                        testTag = "gate_allow_exact_alarm_button"
                    )
                }

                if (needsFullScreen) {
                    PermissionGateCard(
                        icon = Icons.Rounded.Fullscreen,
                        title = g.fullScreenTitle,
                        description = g.fullScreenDesc,
                        granted = canUseFullScreenIntent,
                        allowText = g.allowButton,
                        allowedText = g.allowedBadge,
                        onAllow = onAllowFullScreenAlerts,
                        testTag = "gate_allow_fullscreen_button"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = g.footerNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionGateCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    allowText: String,
    allowedText: String,
    onAllow: () -> Unit,
    testTag: String
) {
    val status = MaterialTheme.statusColors

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (granted) status.takenBorder else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (granted) status.takenBg else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (granted) status.takenFg else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (granted) {
                Soft3DPillSurface(
                    shape = RoundedCornerShape(50),
                    elevation = 4.dp,
                    borderWidth = 1.4.dp,
                    tint = status.takenFg,
                    tintStrength = 0.05f,
                    borderAccent = status.takenFg,
                    borderAccentStrength = 0.28f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = status.takenFg,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = " $allowedText",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = status.takenFg
                        )
                    }
                }
            } else {
                ArtPrimaryButton(
                    text = allowText,
                    onClick = onAllow,
                    testTag = testTag
                )
            }
        }
    }
}
