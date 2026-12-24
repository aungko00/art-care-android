package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.AppLanguage
import com.example.ui.theme.statusColors

data class ConfirmDoseStrings(
    val title: String,
    val body: String,
    val yesLabel: String,
    val noLabel: String,
    val snoozeExhaustedNote: String,
    val notifSnoozeLockedBody: String
)

fun confirmDoseStringsFor(language: AppLanguage): ConfirmDoseStrings = when (language) {
    AppLanguage.MYANMAR -> ConfirmDoseStrings(
        title = "ဆေးသောက်ပြီးကြောင်း\nအတည်ပြုမလား?",
        body = "ယနေ့အတွက် သင့် ART ဆေးကို သောက်ပြီးပါပြီလား?\nအတည်ပြုပြီးပါက ယနေ့သတိပေးချက်ကို ရပ်နားပါမည်။",
        yesLabel = "ဟုတ်ကဲ့၊ သောက်ပြီးပါပြီ",
        noLabel = "မသောက်ရသေးပါ",
        snoozeExhaustedNote = "ခဏရွှေ့ဆိုင်း (Snooze) ကို တစ်ကြိမ်သုံးပြီးပါပြီ။ ဆေးသောက်ပြီးကြောင်း အတည်ပြုမှသာ သတိပေးသံ ရပ်ပါမည်။",
        notifSnoozeLockedBody = "ခဏရွှေ့ဆိုင်း အကြိမ်ပြည့်ပါပြီ — ဆေးသောက်ပြီးကြောင်း အတည်ပြုပေးပါ။"
    )
    AppLanguage.THAI -> ConfirmDoseStrings(
        title = "ยืนยันว่าทานยาแล้ว?",
        body = "คุณทานยา ART ของวันนี้แล้วหรือยัง? หากยืนยัน ระบบจะหยุดการแจ้งเตือนของวันนี้",
        yesLabel = "ใช่ ทานแล้ว",
        noLabel = "ยังไม่ได้ทาน",
        snoozeExhaustedNote = "ใช้การเลื่อนเตือนครบแล้ว กรุณายืนยันการทานยาเพื่อหยุดเสียงเตือน",
        notifSnoozeLockedBody = "เลื่อนเตือนซ้ำไม่ได้แล้ว กรุณายืนยันการทานยา"
    )
    AppLanguage.CHINESE -> ConfirmDoseStrings(
        title = "确认已服药？",
        body = "您确认已服用今天的 ART 药物吗？确认后将停止今天的提醒。",
        yesLabel = "是的，已服用",
        noLabel = "还未服用",
        snoozeExhaustedNote = "稍后提醒已用完，请确认服药后才能停止提醒。",
        notifSnoozeLockedBody = "无法再次延后，请确认已服药以停止提醒。"
    )
    AppLanguage.JAPANESE -> ConfirmDoseStrings(
        title = "服用を確認しますか？",
        body = "本日の ART のお薬を服用しましたか？確認すると本日のリマインダーを停止します。",
        yesLabel = "はい、服用しました",
        noLabel = "まだです",
        snoozeExhaustedNote = "スヌーズは1回使用済みです。服用を確認するまで通知が続きます。",
        notifSnoozeLockedBody = "再スヌーズできません。服用を確認してください。"
    )
    AppLanguage.KOREAN -> ConfirmDoseStrings(
        title = "복용을 확인하시겠습니까?",
        body = "오늘의 ART 약을 복용하셨나요? 확인하시면 오늘 알림이 중지됩니다.",
        yesLabel = "네, 복용했어요",
        noLabel = "아직이에요",
        snoozeExhaustedNote = "다시 알림을 이미 사용했습니다. 복용을 확인해야 알림이 꺼집니다.",
        notifSnoozeLockedBody = "더 이상 미룰 수 없습니다. 복용을 확인해 주세요."
    )
    AppLanguage.HINDI -> ConfirmDoseStrings(
        title = "दवा लेने की पुष्टि करें?",
        body = "क्या आपने आज की ART दवा ले ली है? पुष्टि करने पर आज का रिमाइंडर बंद हो जाएगा।",
        yesLabel = "हाँ, ले ली है",
        noLabel = "अभी नहीं",
        snoozeExhaustedNote = "स्नूज़ की सीमा समाप्त हो चुकी है। अलर्ट रोकने के लिए दवा की पुष्टि करें।",
        notifSnoozeLockedBody = "दोबारा स्नूज़ नहीं कर सकते — कृपया दवा लेने की पुष्टि करें।"
    )
    AppLanguage.FRENCH -> ConfirmDoseStrings(
        title = "Confirmer la prise ?",
        body = "Avez-vous bien pris votre dose ART d'aujourd'hui ? La confirmation arrêtera le rappel du jour.",
        yesLabel = "Oui, prise",
        noLabel = "Pas encore",
        snoozeExhaustedNote = "Le rappel différé a déjà été utilisé. Confirmez la prise pour arrêter l'alerte.",
        notifSnoozeLockedBody = "Report indisponible — confirmez votre prise pour arrêter l'alerte."
    )
    AppLanguage.SPANISH -> ConfirmDoseStrings(
        title = "¿Confirmar dosis tomada?",
        body = "¿Ya tomaste tu dosis de ART de hoy? Al confirmar, se detendrá el recordatorio de hoy.",
        yesLabel = "Sí, tomada",
        noLabel = "Todavía no",
        snoozeExhaustedNote = "Ya usaste el aplazamiento. Confirma tu dosis para detener la alerta.",
        notifSnoozeLockedBody = "No se puede aplazar más — confirma tu dosis para detener la alerta."
    )
    AppLanguage.MALAY -> ConfirmDoseStrings(
        title = "Sahkan dos telah diambil?",
        body = "Adakah anda sudah mengambil dos ART hari ini? Pengesahan akan menghentikan peringatan hari ini.",
        yesLabel = "Ya, sudah ambil",
        noLabel = "Belum lagi",
        snoozeExhaustedNote = "Had tunda telah digunakan. Sahkan pengambilan dos untuk menghentikan amaran.",
        notifSnoozeLockedBody = "Tidak boleh tunda lagi — sila sahkan dos anda."
    )
    else -> ConfirmDoseStrings(
        title = "Confirm Dose Taken?",
        body = "Have you taken today's ART dose? Confirming will stop today's reminder.",
        yesLabel = "Yes, Taken",
        noLabel = "Not Yet",
        snoozeExhaustedNote = "Snooze has already been used. Confirm your dose to stop this alert.",
        notifSnoozeLockedBody = "Snooze limit reached — confirm your dose to stop this alert."
    )
}

/**
 * Centered confirmation dialog matching the Floating Pill Navigation Bar design:
 * 28.dp rounded surface, crisp 1.dp outlineVariant border, soft elevation, and 22.dp pill buttons.
 * Harmonizes with all 5 app themes via MaterialTheme tokens and statusColors.
 */
@Composable
fun ConfirmDoseDialog(
    language: AppLanguage,
    onConfirmYes: () -> Unit,
    onDismissNo: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissNo,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        ConfirmDoseDialogCard(
            language = language,
            onConfirmYes = onConfirmYes,
            onDismissNo = onDismissNo,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
fun ConfirmDoseDialogCard(
    language: AppLanguage,
    onConfirmYes: () -> Unit,
    onDismissNo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val copy = remember(language) { confirmDoseStringsFor(language) }
    val status = MaterialTheme.statusColors
    val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 400.dp)
            .testTag("confirm_dose_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Circular Emerald Check Badge
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(status.takenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = status.takenFg,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Title & Calm Confirmation Prompt
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = copy.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = copy.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Soft-3D Embossed Pearl Pill buttons matching Screenshot 1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isDark = isArtDarkTheme()
                val yesAccent = if (isDark && status.takenFg.luminance() < 0.35f) {
                    Color(0xFF4BE0A8)
                } else {
                    status.takenFg
                }
                val noInk = if (isDark) Color(0xFFF0F3F8) else Color(0xFF1A2029)

                // Primary Yes Pearl Pill
                Soft3DPillSurface(
                    shape = RoundedCornerShape(50),
                    elevation = 6.dp,
                    borderWidth = 1.6.dp,
                    tint = yesAccent,
                    tintStrength = if (isDark) 0.09f else 0.05f,
                    borderAccent = yesAccent,
                    borderAccentStrength = if (isDark) 0.28f else 0.18f,
                    onClick = onConfirmYes,
                    rippleColor = yesAccent,
                    testTag = "confirm_dialog_yes_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = yesAccent,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.yesLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = yesAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Secondary Not Yet Pearl Pill
                Soft3DPillSurface(
                    shape = RoundedCornerShape(50),
                    elevation = 6.dp,
                    borderWidth = 1.5.dp,
                    onClick = onDismissNo,
                    rippleColor = noInk,
                    testTag = "confirm_dialog_cancel_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = noInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = copy.noLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = noInk,
                            fontWeight = FontWeight.Bold,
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
