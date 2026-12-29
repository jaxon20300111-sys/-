package com.example.data

import java.util.Calendar

data class SukoonStrings(
    val isArabic: Boolean,
    val brandArabic: String,
    val brandEnglish: String,
    val tagline: String,
    val navHome: String,
    val navQuran: String,
    val navEnvironments: String,
    val navSettings: String,
    val modeCountdown: String,
    val modeStopwatch: String,
    val start: String,
    val pause: String,
    val resume: String,
    val reset: String,
    val customDuration: String,
    val minutesLabel: String,
    val hoursLabel: String,
    val secondsLabel: String,
    val confirm: String,
    val cancel: String,
    val focusMode: String,
    val exitFocus: String,
    val timerFinishedTitle: String,
    val timerFinishedBody: String,
    val finishesAtPrefix: String,
    val quranTitle: String,
    val quranSubtitle: String,
    val recitersTitle: String,
    val searchSurahHint: String,
    val tabFeatured: String,
    val tabReciters: String,
    val tabAllSurahs: String,
    val tabFavorites: String,
    val tabRecent: String,
    val featuredTitle: String,
    val featuredSubtitle: String,
    val featuredSurahsTitle: String,
    val sortLabel: String,
    val regionLabel: String,
    val styleLabel: String,
    val editionsTitle: String,
    val availableSurahsTitle: String,
    val reciterBioTitle: String,
    val favoriteReciter: String,
    val favoritedReciter: String,
    val favoriteRecitersTitle: String,
    val favoriteSurahsTitle: String,
    val openProfile: String,
    val closeProfile: String,
    val playSelected: String,
    val speedLabel: String,
    val shuffleOn: String,
    val shuffleOff: String,
    val catalogLoading: String,
    val catalogOfflineTitle: String,
    val catalogAttribution: String,
    val liveRecitersSuffix: String,
    val reciterUnavailableNote: String,
    val ayahsSuffix: String,
    val surahsSuffix: String,
    val meccan: String,
    val medinan: String,
    val emptyFavorites: String,
    val emptyFavoritesHint: String,
    val emptyRecent: String,
    val emptyRecentHint: String,
    val emptySearch: String,
    val buffering: String,
    val audioUnavailableTitle: String,
    val retry: String,
    val previousSurah: String,
    val nextSurah: String,
    val seekBack10: String,
    val seekForward10: String,
    val resumeFromPrefix: String,
    val ambientTitle: String,
    val ambientOffAll: String,
    val ambientMutedNote: String,
    val ambientVolumeLabel: String,
    val quranVolumeLabel: String,
    val environmentsTitle: String,
    val environmentsSubtitle: String,
    val activeBadge: String,
    val ambientEffectsToggle: String,
    val settingsTitle: String,
    val settingsSubtitle: String,
    val languageLabel: String,
    val appearanceLabel: String,
    val darkMode: String,
    val lightMode: String,
    val defaultDurationLabel: String,
    val defaultReciterLabel: String,
    val autoPlayLabel: String,
    val autoPlayDesc: String,
    val autoStopLabel: String,
    val autoStopDesc: String,
    val muteAmbientWithQuranLabel: String,
    val muteAmbientWithQuranDesc: String,
    val notificationsLabel: String,
    val notificationsDesc: String,
    val audioSourceSection: String,
    val audioSourceValue: String,
    val resetPreferences: String,
    val resetConfirmTitle: String,
    val resetConfirmBody: String,
    val sessionActiveLabel: String,
    val nowPlaying: String,
    val tapToListen: String,
    val repeatNone: String,
    val repeatSurah: String,
    val repeatPlaylist: String,
    val closeSheet: String,
    val connectedBadge: String,
    val connectingBadge: String,
) {
    fun peacefulGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (isArabic) {
            when (hour) {
                in 4..11 -> "صباحٌ عامرٌ بالسكينة والطمأنينة"
                in 12..16 -> "ظهيرةٌ هادئة، خذ لحظة مع كتاب الله"
                in 17..20 -> "مساءٌ ساكن، آية بعد آية"
                else -> "ليلةٌ مطمئنة بين السكون والذكر"
            }
        } else {
            when (hour) {
                in 4..11 -> "A calm morning filled with serenity"
                in 12..16 -> "A quiet afternoon with the Quran"
                in 17..20 -> "A peaceful evening, verse by verse"
                else -> "A tranquil night of reflection"
            }
        }
    }
}

fun stringsFor(language: AppLanguage): SukoonStrings = when (language) {
    AppLanguage.ARABIC -> SukoonStrings(
        isArabic = true,
        brandArabic = "سُكون",
        brandEnglish = "SUKOON",
        tagline = "مساحة من السكينة، آية بعد آية.",
        navHome = "الرئيسية",
        navQuran = "القرآن",
        navEnvironments = "البيئات",
        navSettings = "الإعدادات",
        modeCountdown = "مؤقت تنازلي",
        modeStopwatch = "ساعة إيقاف",
        start = "ابدأ",
        pause = "إيقاف مؤقت",
        resume = "متابعة",
        reset = "إعادة",
        customDuration = "مدة مخصصة",
        minutesLabel = "دقيقة",
        hoursLabel = "ساعة",
        secondsLabel = "ثانية",
        confirm = "تطبيق",
        cancel = "إلغاء",
        focusMode = "وضع التركيز",
        exitFocus = "خروج",
        timerFinishedTitle = "انتهت جلسة السكون",
        timerFinishedBody = "نسأل الله أن يملأ وقتك بالبركة والطمأنينة.",
        finishesAtPrefix = "ينتهي عند",
        quranTitle = "القرآن الكريم",
        quranSubtitle = "مكتبة تلاوات أصلية من مصادر موثوقة",
        recitersTitle = "القراء",
        searchSurahHint = "ابحث عن شيخ أو سورة أو رواية...",
        tabFeatured = "أشهر التلاوات",
        tabReciters = "القراء",
        tabAllSurahs = "السور",
        tabFavorites = "المفضلة",
        tabRecent = "الأخيرة",
        featuredTitle = "أشهر التلاوات",
        featuredSubtitle = "مختارات تحريرية من روائع التلاوة",
        featuredSurahsTitle = "سور مختارة للاستماع",
        sortLabel = "الترتيب",
        regionLabel = "المدرسة",
        styleLabel = "الأسلوب",
        editionsTitle = "الروايات والإصدارات المتاحة",
        availableSurahsTitle = "السور المتاحة للتشغيل",
        reciterBioTitle = "نبذة عن القارئ",
        favoriteReciter = "إضافة القارئ للمفضلة",
        favoritedReciter = "قارئ مفضل",
        favoriteRecitersTitle = "القراء المفضلون",
        favoriteSurahsTitle = "التلاوات المفضلة",
        openProfile = "ملف القارئ",
        closeProfile = "إغلاق ملف القارئ",
        playSelected = "تشغيل التلاوة",
        speedLabel = "سرعة التلاوة",
        shuffleOn = "تشغيل عشوائي مفعّل",
        shuffleOff = "تشغيل عشوائي",
        catalogLoading = "جارٍ تحديث قائمة القراء والتلاوات الرسمية...",
        catalogOfflineTitle = "تعذر الاتصال بمصدر التلاوات الرسمي",
        catalogAttribution = "المصدر: MP3Quran.net API v3 • تسجيلات أصلية",
        liveRecitersSuffix = "قارئ متاح",
        reciterUnavailableNote = "تلاوات هذا القارئ غير متوفرة حالياً عبر المصدر المباشر. تحقق من الاتصال وأعد المحاولة.",
        ayahsSuffix = "آية",
        surahsSuffix = "سورة",
        meccan = "مكية",
        medinan = "مدنية",
        emptyFavorites = "لا توجد تلاوات مفضلة بعد",
        emptyFavoritesHint = "اضغط على رمز القلب بجانب أي قارئ أو سورة لحفظها هنا.",
        emptyRecent = "لم تبدأ الاستماع بعد",
        emptyRecentHint = "ستظهر آخر السور التي استمعت إليها هنا.",
        emptySearch = "لا توجد نتائج مطابقة للبحث",
        buffering = "جارٍ التحميل من المصدر الرسمي...",
        audioUnavailableTitle = "مصدر التلاوة غير متاح حالياً",
        retry = "إعادة المحاولة",
        previousSurah = "السورة السابقة",
        nextSurah = "السورة التالية",
        seekBack10 = "ترجيع 10 ثوانٍ",
        seekForward10 = "تقديم 10 ثوانٍ",
        resumeFromPrefix = "متابعة من",
        ambientTitle = "الأصوات الطبيعية",
        ambientOffAll = "إيقاف الكل",
        ambientMutedNote = "تُوقف تلقائياً أثناء تلاوة القرآن",
        ambientVolumeLabel = "مستوى الصوت المحيطي",
        quranVolumeLabel = "مستوى التلاوة",
        environmentsTitle = "البيئات الطبيعية",
        environmentsSubtitle = "اختر المشهد الذي يبعث الطمأنينة في نفسك",
        activeBadge = "مُفعّل",
        ambientEffectsToggle = "حركة بيئية لطيفة",
        settingsTitle = "الإعدادات",
        settingsSubtitle = "خصّص مساحتك الهادئة كما تحب",
        languageLabel = "اللغة",
        appearanceLabel = "المظهر",
        darkMode = "داكن",
        lightMode = "فاتح",
        defaultDurationLabel = "المدة الافتراضية للمؤقت",
        defaultReciterLabel = "القارئ الافتراضي",
        autoPlayLabel = "تشغيل التلاوة تلقائياً",
        autoPlayDesc = "ابدأ القرآن عند بدء جلسة التركيز",
        autoStopLabel = "إيقاف التلاوة عند الانتهاء",
        autoStopDesc = "أوقف الصوت تلقائياً مع انتهاء المؤقت",
        muteAmbientWithQuranLabel = "كتم الطبيعة مع التلاوة",
        muteAmbientWithQuranDesc = "يُبقي القرآن نقياً دون تداخل الأصوات",
        notificationsLabel = "إشعارات المؤقت",
        notificationsDesc = "تنبيه هادئ عند اكتمال الجلسة",
        audioSourceSection = "مصدر التلاوات المعتمد",
        audioSourceValue = "MP3Quran.net API v3 (بث مباشر)",
        resetPreferences = "إعادة ضبط التفضيلات",
        resetConfirmTitle = "إعادة ضبط جميع الإعدادات؟",
        resetConfirmBody = "سيتم إرجاع اللغة والمظهر والبيئة وتفضيلات المؤقت إلى الإعدادات الافتراضية.",
        sessionActiveLabel = "جلسة سكون جارية",
        nowPlaying = "قيد التشغيل",
        tapToListen = "اضغط للاستماع",
        repeatNone = "بلا تكرار",
        repeatSurah = "تكرار السورة",
        repeatPlaylist = "تلقائي",
        closeSheet = "إغلاق المشغل",
        connectedBadge = "بث رسمي متصل",
        connectingBadge = "جارٍ الاتصال بالبث",
    )

    AppLanguage.ENGLISH -> SukoonStrings(
        isArabic = false,
        brandArabic = "سُكون",
        brandEnglish = "SUKOON",
        tagline = "A sanctuary of calm, verse by verse.",
        navHome = "Home",
        navQuran = "Quran",
        navEnvironments = "Scenes",
        navSettings = "Settings",
        modeCountdown = "Countdown",
        modeStopwatch = "Stopwatch",
        start = "Start",
        pause = "Pause",
        resume = "Resume",
        reset = "Reset",
        customDuration = "Custom",
        minutesLabel = "min",
        hoursLabel = "hr",
        secondsLabel = "sec",
        confirm = "Apply",
        cancel = "Cancel",
        focusMode = "Focus Session",
        exitFocus = "Exit",
        timerFinishedTitle = "Session complete",
        timerFinishedBody = "May your time be filled with peace and blessing.",
        finishesAtPrefix = "Ends at",
        quranTitle = "The Holy Quran",
        quranSubtitle = "Authentic recordings from verified sources",
        recitersTitle = "Reciters",
        searchSurahHint = "Search reciter, surah, or riwayah...",
        tabFeatured = "Featured",
        tabReciters = "Reciters",
        tabAllSurahs = "Surahs",
        tabFavorites = "Favorites",
        tabRecent = "Recent",
        featuredTitle = "Featured Recitations",
        featuredSubtitle = "Editorial collections of renowned voices",
        featuredSurahsTitle = "Selected Surahs",
        sortLabel = "Sort",
        regionLabel = "Region",
        styleLabel = "Style",
        editionsTitle = "Available Editions & Riwayat",
        availableSurahsTitle = "Available Surahs",
        reciterBioTitle = "About the Reciter",
        favoriteReciter = "Favorite reciter",
        favoritedReciter = "Favorited",
        favoriteRecitersTitle = "Favorite Reciters",
        favoriteSurahsTitle = "Favorite Surahs",
        openProfile = "Open profile",
        closeProfile = "Close profile",
        playSelected = "Play Recitation",
        speedLabel = "Playback Speed",
        shuffleOn = "Shuffle on",
        shuffleOff = "Shuffle off",
        catalogLoading = "Refreshing official reciters library...",
        catalogOfflineTitle = "Official audio library unavailable",
        catalogAttribution = "Source: MP3Quran.net API v3 • Original audio",
        liveRecitersSuffix = "reciters ready",
        reciterUnavailableNote = "Recordings for this reciter are currently unavailable from the live provider. Check your connection and retry.",
        ayahsSuffix = "ayahs",
        surahsSuffix = "surahs",
        meccan = "Meccan",
        medinan = "Medinan",
        emptyFavorites = "No favorites saved yet",
        emptyFavoritesHint = "Tap the heart beside any reciter or surah to keep it here.",
        emptyRecent = "Nothing played yet",
        emptyRecentHint = "Your recently heard surahs will appear here.",
        emptySearch = "No matching results found",
        buffering = "Loading from official stream...",
        audioUnavailableTitle = "Audio source unavailable",
        retry = "Retry",
        previousSurah = "Previous surah",
        nextSurah = "Next surah",
        seekBack10 = "Rewind 10 seconds",
        seekForward10 = "Forward 10 seconds",
        resumeFromPrefix = "Resume at",
        ambientTitle = "Ambient Nature",
        ambientOffAll = "Stop all",
        ambientMutedNote = "Auto-paused during Quran recitation",
        ambientVolumeLabel = "Ambient Volume",
        quranVolumeLabel = "Recitation Volume",
        environmentsTitle = "Nature Scenes",
        environmentsSubtitle = "Choose the atmosphere that calms your mind",
        activeBadge = "Active",
        ambientEffectsToggle = "Subtle environmental motion",
        settingsTitle = "Settings",
        settingsSubtitle = "Shape your sanctuary effortlessly",
        languageLabel = "Language",
        appearanceLabel = "Appearance",
        darkMode = "Dark",
        lightMode = "Light",
        defaultDurationLabel = "Default Timer Duration",
        defaultReciterLabel = "Default Reciter",
        autoPlayLabel = "Auto-play Quran on Start",
        autoPlayDesc = "Begin recitation when starting a session",
        autoStopLabel = "Auto-stop on Timer Finish",
        autoStopDesc = "Stop playback gently when countdown ends",
        muteAmbientWithQuranLabel = "Silence Nature with Quran",
        muteAmbientWithQuranDesc = "Keeps recitation pure and uncluttered",
        notificationsLabel = "Timer Notifications",
        notificationsDesc = "Gentle alert when your session ends",
        audioSourceSection = "Verified Audio Source",
        audioSourceValue = "MP3Quran.net API v3 (Live Stream)",
        resetPreferences = "Reset Preferences",
        resetConfirmTitle = "Reset all preferences?",
        resetConfirmBody = "This restores language, theme, scene, and timer defaults.",
        sessionActiveLabel = "Session in progress",
        nowPlaying = "Now playing",
        tapToListen = "Tap to listen",
        repeatNone = "No repeat",
        repeatSurah = "Repeat surah",
        repeatPlaylist = "Auto next",
        closeSheet = "Close player",
        connectedBadge = "Official stream ready",
        connectingBadge = "Connecting to stream",
    )
}

/**
 * Normalizes Arabic text for forgiving, accurate search across Surahs, Reciters, and Riwayat
 * (strips diacritics, unifies alef forms, taa marbuta, and alef maqsura).
 */
fun normalizeArabicForSearch(input: String): String = input
    .trim()
    .lowercase()
    .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
    .replace('أ', 'ا')
    .replace('إ', 'ا')
    .replace('آ', 'ا')
    .replace('ة', 'ه')
    .replace('ى', 'ي')
    .replace("سوره ", "")
    .replace("سورة ", "")
    .replace("الشيخ ", "")
    .trim()

fun filterSurahs(query: String, all: List<Surah> = QuranCatalog.surahs): List<Surah> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return all
    val normalized = normalizeArabicForSearch(trimmed)
    return all.filter { surah ->
        normalizeArabicForSearch(surah.nameAr).contains(normalized) ||
            surah.nameEn.contains(trimmed, ignoreCase = true) ||
            surah.number.toString() == trimmed
    }
}

fun filterReciters(
    query: String,
    region: ReciterRegion = ReciterRegion.ALL,
    style: ReciterStyleFilter = ReciterStyleFilter.ALL,
    sort: LibrarySortOption = LibrarySortOption.CURATED,
    all: List<ResolvedReciter>,
): List<ResolvedReciter> {
    val trimmed = query.trim()
    val norm = normalizeArabicForSearch(trimmed)

    val filtered = all.filter { item ->
        val r = item.reciter
        val matchesRegion = region == ReciterRegion.ALL || r.region == region
        val matchesStyle = when (style) {
            ReciterStyleFilter.ALL -> true
            ReciterStyleFilter.MURATTAL -> item.hasMurattal || (!item.isAvailable && r.tags.contains("murattal"))
            ReciterStyleFilter.MUJAWWAD -> item.hasMujawwad || (!item.isAvailable && r.tags.contains("mujawwad"))
        }
        val matchesQuery = if (trimmed.isEmpty()) {
            true
        } else {
            normalizeArabicForSearch(r.nameAr).contains(norm) ||
                normalizeArabicForSearch(r.shortNameAr).contains(norm) ||
                r.nameEn.contains(trimmed, ignoreCase = true) ||
                r.shortNameEn.contains(trimmed, ignoreCase = true) ||
                normalizeArabicForSearch(r.styleAr).contains(norm) ||
                r.styleEn.contains(trimmed, ignoreCase = true) ||
                normalizeArabicForSearch(r.region.titleAr).contains(norm) ||
                r.region.titleEn.contains(trimmed, ignoreCase = true) ||
                item.editions.any { ed ->
                    normalizeArabicForSearch(ed.riwayahAr).contains(norm) ||
                        normalizeArabicForSearch(ed.nameAr).contains(norm)
                }
        }
        matchesRegion && matchesStyle && matchesQuery
    }

    return when (sort) {
        LibrarySortOption.CURATED -> filtered
        LibrarySortOption.NAME -> filtered.sortedBy { normalizeArabicForSearch(it.reciter.shortNameAr) }
        LibrarySortOption.AVAILABLE_COUNT -> filtered.sortedByDescending { it.totalAvailableSurahs }
    }
}
