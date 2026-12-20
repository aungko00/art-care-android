package com.example.i18n

import androidx.compose.runtime.Immutable
import com.example.ui.theme.AppThemeMode
import com.example.voice.VoiceCategory

@Immutable
data class UpgradeStrings(
    // Segmented Settings tabs
    val tabSchedule: String,
    val tabVoice: String,
    val tabTheme: String,
    val tabUpdates: String,
    val tabPrivacy: String,
    // Theme names & labels
    val themeTitle: String,
    val themeSubtitle: String,
    val themeActive: String,
    val themeSoftIndigo: String,
    val themeLightGray: String,
    val themeDarkGraphite: String,
    val themeWarmOlive: String,
    val themeCalmTeal: String,
    // Voice reminder strings
    val voiceSectionTitle: String,
    val voiceEnableTitle: String,
    val voiceEnableDesc: String,
    val voiceLanguageLabel: String,
    val voicePhrasePreviewLabel: String,
    val voiceSearchHint: String,
    val voiceFilterAll: String,
    val voiceFilterFemale: String,
    val voiceFilterMale: String,
    val voiceFilterAi: String,
    val voiceDefaultBadge: String,
    val voicePlayDesc: String,
    val voiceStopDesc: String,
    val voicePackMissingTitle: String,
    val voicePackMissingBody: String,
    val voiceInstallPackButton: String,
    val voiceTestSpeakButton: String,
    val voiceEmptySearch: String,
    val voiceCloudAiNoticeTitle: String,
    val voiceCloudAiNoticeBody: String,
    // Notification & Alarm songs
    val toneFilterNotification: String,
    val toneFilterAlarm: String,
    val toneDefaultNotifLabel: String,
    val toneDefaultAlarmLabel: String,
    val toneSectionSubtitle: String,
    val toneSelectedLabel: String,
    val toneTestPlayButton: String,
    val toneTestStopButton: String,
    val toneEmptySearch: String,
    val toneSearchHint: String,
    // Voice descriptors
    val descWarm: String,
    val descBright: String,
    val descGentle: String,
    val descCalm: String,
    val descClear: String,
    val descSteady: String,
    val descAiCrisp: String,
    val descAiWarm: String,
    val descAiDeep: String,
    // Public In-App Update strings (no token, no toggle, no Full Changelog links)
    val updateSectionTitle: String,
    val updateCurrentVersion: String,
    val updateNewVersion: String,
    val updateCheckButton: String,
    val updateChecking: String,
    val updateUpToDate: String,
    val updateHistoryTitle: String,
    val updateNoHistory: String,
    val updateBugFixesOnly: String,
    val updateModalTitle: String,
    val updateModalSubtitle: String,
    val updateWhatsNew: String,
    val updateApkFileLabel: String,
    val updateDownloadInstall: String,
    val updateDownloading: String,
    val updateInstallNow: String,
    val updateSkipVersion: String,
    val updateLater: String,
    val updateErrorNetwork: String,
    val updateErrorNoRelease: String,
    val updatePermissionHint: String,
    val updateCurrentBadge: String,
    val closeButton: String
)

fun UpgradeStrings.themeLabel(mode: AppThemeMode): String = when (mode) {
    AppThemeMode.SOFT_INDIGO -> themeSoftIndigo
    AppThemeMode.LIGHT_GRAY -> themeLightGray
    AppThemeMode.DARK_GRAPHITE -> themeDarkGraphite
    AppThemeMode.WARM_OLIVE -> themeWarmOlive
    AppThemeMode.CALM_TEAL -> themeCalmTeal
}

fun UpgradeStrings.voiceFilterLabel(category: VoiceCategory): String = when (category) {
    VoiceCategory.ALL -> voiceFilterAll
    VoiceCategory.FEMALE -> voiceFilterFemale
    VoiceCategory.MALE -> voiceFilterMale
    VoiceCategory.AI -> voiceFilterAi
}

fun UpgradeStrings.voiceDescriptor(key: String): String = when (key) {
    "warm" -> descWarm
    "bright" -> descBright
    "gentle" -> descGentle
    "calm" -> descCalm
    "clear" -> descClear
    "steady" -> descSteady
    "ai_crisp" -> descAiCrisp
    "ai_warm" -> descAiWarm
    "ai_deep" -> descAiDeep
    else -> descWarm
}

fun upgradeStringsFor(language: AppLanguage): UpgradeStrings = when (language) {
    AppLanguage.MYANMAR -> UpgradeStrings(
        tabSchedule = "အချိန်",
        tabVoice = "သံစဉ်",
        tabTheme = "Theme",
        tabUpdates = "Update",
        tabPrivacy = "ဘာသာ",
        themeTitle = "အက်ပ်အရောင်ပုံစံ (Theme)",
        themeSubtitle = "နှစ်သက်ရာ အရောင်ပုံစံကို တိုက်ရိုက်ပြောင်းလဲနိုင်သည်",
        themeActive = "အသုံးပြုနေသည်",
        themeSoftIndigo = "နူးညံ့သော မဲနယ်ပြာ",
        themeLightGray = "အလင်းနှင့် မီးခိုးရောင်",
        themeDarkGraphite = "အမှောင် မီးခိုးရောင်",
        themeWarmOlive = "နွေးထွေးသော သံလွင်စိမ်း",
        themeCalmTeal = "ငြိမ်းချမ်းသော အစိမ်းပြာ",
        voiceSectionTitle = "Notification နှင့် Alarm အသံများ",
        voiceEnableTitle = "ဆေးသောက်ချိန် အသံမြည်မည်",
        voiceEnableDesc = "Alarm မြည်ချိန်တွင် ရွေးထားသောအသံကို ဖွင့်ပြမည်",
        voiceLanguageLabel = "ပြောစေချင်သော အသံဘာသာစကား",
        voicePhrasePreviewLabel = "သတိပေးမည့် စာသား",
        voiceSearchHint = "အသံနာမည် ရှာရန်...",
        voiceFilterAll = "အားလုံး",
        voiceFilterFemale = "မ (Female)",
        voiceFilterMale = "ကျား (Male)",
        voiceFilterAi = "AI",
        voiceDefaultBadge = "ပုံသေ",
        voicePlayDesc = "အသံနမူနာ နားထောင်ရန်",
        voiceStopDesc = "ရပ်ရန်",
        voicePackMissingTitle = "ဖုန်းတွင် ဤဘာသာစကား အသံဖိုင် မရှိသေးပါ",
        voicePackMissingBody = "အသံထွက်မှန်ကန်စေရန် Google Speech voice pack ထည့်သွင်းပါ (Studio Cloud AI အသံများအတွက် Firebase AI Logic လိုအပ်ပါသည်)",
        voiceInstallPackButton = "အသံဖိုင် ထည့်သွင်းမည်",
        voiceTestSpeakButton = "ယခု စမ်းပြောကြည့်မည်",
        voiceEmptySearch = "ကိုက်ညီသောအသံ မတွေ့ပါ",
        voiceCloudAiNoticeTitle = "Cloud Gemini AI အသံ အသုံးမပြုနိုင်သေးပါ",
        voiceCloudAiNoticeBody = "Cloud AI အသံအတွက် Firebase လိုအပ်ပါသည်။ လက်ရှိတွင် ဖုန်းတွင်းအသံ (on-device) ကို placeholder အဖြစ် အသုံးပြုနေပါသည်။",
        toneFilterNotification = "Notification",
        toneFilterAlarm = "Alarm",
        toneDefaultNotifLabel = "မူလ Notification သံ",
        toneDefaultAlarmLabel = "မူလ Alarm သံ",
        toneSectionSubtitle = "ဆေးသောက်ချိန်ရောက်လျှင် မြည်မည့် Notification / Alarm သီချင်းကို ရွေးပါ",
        toneSelectedLabel = "ရွေးချယ်ထားသော အသံ",
        toneTestPlayButton = "ရွေးထားသောအသံကို နားထောင်မည်",
        toneTestStopButton = "ရပ်မည်",
        toneEmptySearch = "ကိုက်ညီသော သီချင်း/အသံ မတွေ့ပါ",
        toneSearchHint = "Notification သို့မဟုတ် Alarm အသံရှာရန်...",
        descWarm = "နူးညံ့ • မ",
        descBright = "ကြည်လင် • မ",
        descGentle = "ငြိမ်းချမ်း • မ",
        descCalm = "တည်ငြိမ် • ကျား",
        descClear = "ပြတ်သား • ကျား",
        descSteady = "နှေးညက် • ကျား",
        descAiCrisp = "AI • ကြည်လင်",
        descAiWarm = "AI • နွေးထွေး",
        descAiDeep = "AI • နက်ရှိုင်း",
        updateSectionTitle = "APP UPDATE နှင့် ဗားရှင်း",
        updateCurrentVersion = "လက်ရှိ App ဗားရှင်း",
        updateNewVersion = "ဗားရှင်းအသစ်",
        updateCheckButton = "Update အသစ် စစ်ဆေးမည်",
        updateChecking = "စစ်ဆေးနေပါသည်...",
        updateUpToDate = "နောက်ဆုံးထွက် ဗားရှင်းကို အသုံးပြုနေပါသည်",
        updateHistoryTitle = "ဗားရှင်းအလိုက် အသစ်ပါဝင်ချက်များ",
        updateNoHistory = "ဗားရှင်းမှတ်တမ်း မရှိသေးပါ",
        updateBugFixesOnly = "• Bug ပြင်ဆင်ချက်များ ပြုလုပ်ထားပါသည်။",
        updateModalTitle = "App ဗားရှင်းအသစ် ရရှိနိုင်ပါပြီ",
        updateModalSubtitle = "ART Care ဗားရှင်းအသစ် ထွက်ရှိနေပါပြီ",
        updateWhatsNew = "အသစ်ပါဝင်ချက်များ",
        updateApkFileLabel = "Android APK ဖိုင်",
        updateDownloadInstall = "Update ကို Download ဆွဲပြီး Install လုပ်မည်",
        updateDownloading = "Download ဆွဲနေပါသည်...",
        updateInstallNow = "Install လုပ်မည်",
        updateSkipVersion = "ဤဗားရှင်းကို ကျော်မည်",
        updateLater = "နောက်မှ",
        updateErrorNetwork = "အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပြီး ပြန်ကြိုးစားပါ",
        updateErrorNoRelease = "ဗားရှင်းအသစ် မရှိသေးပါ",
        updatePermissionHint = "Install လုပ်ရန် 'Unknown apps' ခွင့်ပြုချက် ဖွင့်ပေးပါ",
        updateCurrentBadge = "လက်ရှိဗားရှင်း",
        closeButton = "ပိတ်မည်"
    )
    AppLanguage.ENGLISH -> UpgradeStrings(
        tabSchedule = "Schedule",
        tabVoice = "Sounds",
        tabTheme = "Theme",
        tabUpdates = "Updates",
        tabPrivacy = "Language",
        themeTitle = "App Themes",
        themeSubtitle = "Switch color style instantly across the app",
        themeActive = "Active",
        themeSoftIndigo = "Soft Indigo",
        themeLightGray = "Light & Gray",
        themeDarkGraphite = "Dark Graphite",
        themeWarmOlive = "Warm Olive & Cream",
        themeCalmTeal = "Calm Teal",
        voiceSectionTitle = "Notification & Alarm Sounds",
        voiceEnableTitle = "Play sound at dose time",
        voiceEnableDesc = "Plays your selected Notification or Alarm song",
        voiceLanguageLabel = "Spoken voice language",
        voicePhrasePreviewLabel = "Spoken message",
        voiceSearchHint = "Search voice name...",
        voiceFilterAll = "All",
        voiceFilterFemale = "Female",
        voiceFilterMale = "Male",
        voiceFilterAi = "AI",
        voiceDefaultBadge = "Default",
        voicePlayDesc = "Preview voice",
        voiceStopDesc = "Stop preview",
        voicePackMissingTitle = "Voice pack missing on device",
        voicePackMissingBody = "Install the Google Speech voice pack for accurate pronunciation (cloud Gemini AI voices require Firebase)",
        voiceInstallPackButton = "Install voice data",
        voiceTestSpeakButton = "Test voice now",
        voiceEmptySearch = "No matching voices found",
        voiceCloudAiNoticeTitle = "Cloud Gemini AI voice requires Firebase",
        voiceCloudAiNoticeBody = "AI voices currently use on-device TTS as a placeholder. Enable Firebase to connect Gemini AI voices.",
        toneFilterNotification = "Notification",
        toneFilterAlarm = "Alarm",
        toneDefaultNotifLabel = "Default Notification",
        toneDefaultAlarmLabel = "Default Alarm",
        toneSectionSubtitle = "Choose the Notification or Alarm song that plays at dose time",
        toneSelectedLabel = "Selected sound",
        toneTestPlayButton = "Preview selected sound",
        toneTestStopButton = "Stop preview",
        toneEmptySearch = "No matching sounds found",
        toneSearchHint = "Search notification or alarm sound...",
        descWarm = "Warm • Female",
        descBright = "Bright • Female",
        descGentle = "Gentle • Female",
        descCalm = "Calm • Male",
        descClear = "Clear • Male",
        descSteady = "Steady • Male",
        descAiCrisp = "AI • Crisp",
        descAiWarm = "AI • Warm",
        descAiDeep = "AI • Deep",
        updateSectionTitle = "APP UPDATES & VERSION",
        updateCurrentVersion = "Current version",
        updateNewVersion = "New version",
        updateCheckButton = "Check for updates",
        updateChecking = "Checking...",
        updateUpToDate = "You are on the latest version",
        updateHistoryTitle = "Version history & What's New",
        updateNoHistory = "No release history available yet.",
        updateBugFixesOnly = "• Bug fixes and improvements.",
        updateModalTitle = "App Update Available",
        updateModalSubtitle = "A newer version of ART Care is ready to install",
        updateWhatsNew = "What's New",
        updateApkFileLabel = "Android APK",
        updateDownloadInstall = "Download & Install Update",
        updateDownloading = "Downloading update...",
        updateInstallNow = "Install now",
        updateSkipVersion = "Skip this version",
        updateLater = "Later",
        updateErrorNetwork = "Could not check for updates. Check your internet connection.",
        updateErrorNoRelease = "No new version available yet.",
        updatePermissionHint = "Allow installing unknown apps to finish updating",
        updateCurrentBadge = "Current",
        closeButton = "Close"
    )
    else -> upgradeFallbackStrings(language)
}

private fun upgradeFallbackStrings(language: AppLanguage): UpgradeStrings {
    val base = upgradeStringsFor(AppLanguage.ENGLISH)
    return when (language) {
        AppLanguage.THAI -> base.copy(
            tabSchedule = "เวลา", tabVoice = "เสียง", tabTheme = "ธีม", tabUpdates = "อัปเดต", tabPrivacy = "ภาษา",
            themeTitle = "ธีมแอป", themeSoftIndigo = "ครามอ่อน", themeLightGray = "ขาวเทา", themeDarkGraphite = "เทาเข้ม",
            themeWarmOlive = "มะกอกครีม", themeCalmTeal = "เขียวน้ำทะเล",
            voiceSectionTitle = "เสียงแจ้งเตือน", voiceEnableTitle = "อ่านแจ้งเตือนเมื่อถึงเวลาทานยา",
            voiceLanguageLabel = "ภาษาของเสียงพูด", voiceFilterAll = "ทั้งหมด", voiceFilterFemale = "หญิง", voiceFilterMale = "ชาย",
            voiceTestSpeakButton = "ทดสอบเสียง", updateSectionTitle = "อัปเดตแอป", updateCheckButton = "ตรวจสอบอัปเดต",
            updateUpToDate = "ใช้เวอร์ชันล่าสุดแล้ว", updateBugFixesOnly = "• แก้ไขข้อบกพร่องเรียบร้อยแล้ว",
            updateModalTitle = "มีอัปเดตใหม่", updateDownloadInstall = "ดาวน์โหลดและติดตั้ง",
            updateLater = "ภายหลัง", updateSkipVersion = "ข้ามเวอร์ชันนี้", closeButton = "ปิด"
        )
        AppLanguage.CHINESE -> base.copy(
            tabSchedule = "时间", tabVoice = "语音", tabTheme = "主题", tabUpdates = "更新", tabPrivacy = "语言",
            themeTitle = "应用主题", themeSoftIndigo = "柔靛蓝", themeLightGray = "浅灰", themeDarkGraphite = "深灰",
            themeWarmOlive = "暖橄榄", themeCalmTeal = "宁静青",
            voiceSectionTitle = "语音提醒", voiceEnableTitle = "到点语音播报提醒",
            voiceLanguageLabel = "播报语音语言", voiceFilterAll = "全部", voiceFilterFemale = "女声", voiceFilterMale = "男声",
            voiceTestSpeakButton = "试听提醒", updateSectionTitle = "应用更新", updateCheckButton = "检查更新",
            updateUpToDate = "已是最新版本", updateBugFixesOnly = "• 已修复已知问题。",
            updateModalTitle = "发现新版本", updateDownloadInstall = "下载并安装",
            updateLater = "稍后", updateSkipVersion = "跳过此版本", closeButton = "关闭"
        )
        AppLanguage.JAPANESE -> base.copy(
            tabSchedule = "時間", tabVoice = "音声", tabTheme = "テーマ", tabUpdates = "更新", tabPrivacy = "言語",
            themeTitle = "テーマ", themeSoftIndigo = "インディゴ", themeLightGray = "ライトグレー", themeDarkGraphite = "ダークグレー",
            themeWarmOlive = "オリーブ", themeCalmTeal = "ティール",
            voiceSectionTitle = "音声リマインダー", voiceEnableTitle = "服薬時刻に音声で通知",
            voiceLanguageLabel = "音声の言語", voiceFilterAll = "すべて", voiceFilterFemale = "女性", voiceFilterMale = "男性",
            voiceTestSpeakButton = "音声テスト", updateSectionTitle = "アプリ更新", updateCheckButton = "更新を確認",
            updateUpToDate = "最新バージョンです", updateBugFixesOnly = "• 不具合を修正しました。",
            updateModalTitle = "新しいバージョン", updateDownloadInstall = "ダウンロードして更新",
            updateLater = "あとで", updateSkipVersion = "スキップ", closeButton = "閉じる"
        )
        AppLanguage.KOREAN -> base.copy(
            tabSchedule = "시간", tabVoice = "음성", tabTheme = "테마", tabUpdates = "업데이트", tabPrivacy = "언어",
            themeTitle = "앱 테마", themeSoftIndigo = "인디고", themeLightGray = "라이트 그레이", themeDarkGraphite = "다크 그레이",
            themeWarmOlive = "올리브 크림", themeCalmTeal = "틸",
            voiceSectionTitle = "음성 알림", voiceEnableTitle = "복용 시간에 음성으로 안내",
            voiceLanguageLabel = "음성 언어", voiceFilterAll = "전체", voiceFilterFemale = "여성", voiceFilterMale = "남성",
            voiceTestSpeakButton = "음성 테스트", updateSectionTitle = "앱 업데이트", updateCheckButton = "업데이트 확인",
            updateUpToDate = "최신 버전입니다", updateBugFixesOnly = "• 버그가 수정되었습니다.",
            updateModalTitle = "업데이트 가능", updateDownloadInstall = "다운로드 및 설치",
            updateLater = "나중에", updateSkipVersion = "건너뛰기", closeButton = "닫기"
        )
        AppLanguage.HINDI -> base.copy(
            tabSchedule = "समय", tabVoice = "आवाज़", tabTheme = "थीम", tabUpdates = "अपडेट", tabPrivacy = "भाषा",
            themeTitle = "ऐप थीम", themeSoftIndigo = "इंडिगो", themeLightGray = "हल्का ग्रे", themeDarkGraphite = "गहरा ग्रे",
            themeWarmOlive = "ऑलिव", themeCalmTeal = "टीएल",
            voiceSectionTitle = "वॉयस रिमाइंडर", voiceEnableTitle = "दवा के समय बोलकर याद दिलाएँ",
            voiceLanguageLabel = "आवाज़ की भाषा", voiceFilterAll = "सभी", voiceFilterFemale = "महिला", voiceFilterMale = "पुरुष",
            voiceTestSpeakButton = "आवाज़ जाँचें", updateSectionTitle = "ऐप अपडेट", updateCheckButton = "अपडेट जाँचें",
            updateUpToDate = "आप नवीनतम संस्करण पर हैं", updateBugFixesOnly = "• बग ठीक किए गए हैं।",
            updateModalTitle = "नया अपडेट उपलब्ध", updateDownloadInstall = "डाउनलोड और इंस्टॉल करें",
            updateLater = "बाद में", updateSkipVersion = "छोड़ें", closeButton = "बंद करें"
        )
        AppLanguage.FRENCH -> base.copy(
            tabSchedule = "Horaire", tabVoice = "Voix", tabTheme = "Thème", tabUpdates = "Mises à jour", tabPrivacy = "Langue",
            themeTitle = "Thèmes", themeSoftIndigo = "Indigo", themeLightGray = "Gris clair", themeDarkGraphite = "Graphite",
            themeWarmOlive = "Olive", themeCalmTeal = "Sarcelle",
            voiceSectionTitle = "Rappel vocal", voiceEnableTitle = "Annoncer l'heure à voix haute",
            voiceLanguageLabel = "Langue vocale", voiceFilterAll = "Tout", voiceFilterFemale = "Femme", voiceFilterMale = "Homme",
            voiceTestSpeakButton = "Tester la voix", updateSectionTitle = "MISES À JOUR", updateCheckButton = "Rechercher des mises à jour",
            updateUpToDate = "Vous utilisez la dernière version", updateBugFixesOnly = "• Corrections de bugs.",
            updateModalTitle = "Mise à jour disponible", updateDownloadInstall = "Télécharger et installer",
            updateLater = "Plus tard", updateSkipVersion = "Ignorer", closeButton = "Fermer"
        )
        AppLanguage.SPANISH -> base.copy(
            tabSchedule = "Horario", tabVoice = "Voz", tabTheme = "Tema", tabUpdates = "Actualiz.", tabPrivacy = "Idioma",
            themeTitle = "Temas", themeSoftIndigo = "Índigo", themeLightGray = "Gris claro", themeDarkGraphite = "Grafito",
            themeWarmOlive = "Oliva", themeCalmTeal = "Verde azulado",
            voiceSectionTitle = "Recordatorio por voz", voiceEnableTitle = "Anunciar la dosis en voz alta",
            voiceLanguageLabel = "Idioma de voz", voiceFilterAll = "Todos", voiceFilterFemale = "Mujer", voiceFilterMale = "Hombre",
            voiceTestSpeakButton = "Probar voz", updateSectionTitle = "ACTUALIZACIONES", updateCheckButton = "Buscar actualizaciones",
            updateUpToDate = "Tienes la última versión", updateBugFixesOnly = "• Corrección de errores.",
            updateModalTitle = "Actualización disponible", updateDownloadInstall = "Descargar e instalar",
            updateLater = "Más tarde", updateSkipVersion = "Omitir", closeButton = "Cerrar"
        )
        AppLanguage.MALAY -> base.copy(
            tabSchedule = "Jadual", tabVoice = "Suara", tabTheme = "Tema", tabUpdates = "Kemaskini", tabPrivacy = "Bahasa",
            themeTitle = "Tema aplikasi", themeSoftIndigo = "Indigo", themeLightGray = "Kelabu cerah", themeDarkGraphite = "Gelap",
            themeWarmOlive = "Zaitun", themeCalmTeal = "Teal",
            voiceSectionTitle = "Peringatan suara", voiceEnableTitle = "Umumkan masa ubat dengan suara",
            voiceLanguageLabel = "Bahasa suara", voiceFilterAll = "Semua", voiceFilterFemale = "Wanita", voiceFilterMale = "Lelaki",
            voiceTestSpeakButton = "Uji suara", updateSectionTitle = "KEMASKINI APP", updateCheckButton = "Semak kemaskini",
            updateUpToDate = "Versi terkini digunakan", updateBugFixesOnly = "• Pembaikan pepijat.",
            updateModalTitle = "Kemaskini baharu", updateDownloadInstall = "Muat turun & Pasang",
            updateLater = "Nanti", updateSkipVersion = "Langkau", closeButton = "Tutup"
        )
        else -> base
    }
}
