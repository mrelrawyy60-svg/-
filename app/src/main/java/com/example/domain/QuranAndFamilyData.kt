package com.example.domain

enum class TajweedRuleType(
    val title: String,
    val shortGuide: String
) {
    GHUNNAH(
        title = "الغنة (حركتان)",
        shortGuide = "صوت جميل يخرج من الأنف عند النون والميم المشددتين (نّ / مّ)."
    ),
    QALQALAH(
        title = "القلقلة",
        shortGuide = "اهتزاز خفيف في الحرف الساكن من حروف (ق ط ب ج د) خاصة عند الوقف."
    ),
    MADD(
        title = "المدّ",
        shortGuide = "إطالة الصوت بحرف المد (ا، و، ي) بوضوح ودون تعجل."
    ),
    IKHFA_IDGHAM(
        title = "الإدغام والإخفاء",
        shortGuide = "دمج النون الساكنة أو التنوين في الحرف التالي أو إخفاؤها بغنة لطيفة."
    ),
    TAFKHEEM(
        title = "التفخيم",
        shortGuide = "تغليظ نطق الحرف أو لام لفظ الجلالة «اللَّه» بعد الفتح أو الضم."
    )
}

data class TajweedTip(
    val word: String,
    val rule: TajweedRuleType,
    val note: String
)

data class QuranSurah(
    val id: String,
    val surahNumber: Int,
    val startGlobalAyah: Int,
    val name: String,
    val meaningForKids: String,
    val ayahs: List<String>,
    val ayahTajweedTips: List<List<TajweedTip>> = emptyList()
) {
    fun getHusaryMuallimUrl(ayahIndex: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = (ayahIndex + 1).toString().padStart(3, '0')
        return "https://www.everyayah.com/data/Husary_Muallim_128kbps/$s$a.mp3"
    }

    fun getHusaryBackupUrl(ayahIndex: Int): String {
        val globalAyah = startGlobalAyah + ayahIndex
        return "https://cdn.islamic.network/quran/audio/128/ar.husary/$globalAyah.mp3"
    }
}

data class TasmiaResult(
    val accuracyPercent: Int,
    val matchedWords: Int,
    val totalWords: Int,
    val wordMatches: List<Pair<String, Boolean>>
)

enum class SalahSlot(
    val id: String,
    val title: String,
    val emoji: String,
    val encouragement: String
) {
    FAJR("FAJR", "الفجر", "🌅", "بارك الله فيك! صلاة الفجر بداية يوم مليء بالبركة والنشاط."),
    DHUHR("DHUHR", "الظهر", "☀️", "أحسنت! المحافظة على صلاة الظهر تريح القلب في منتصف اليوم."),
    ASR("ASR", "العصر", "🌤️", "رائع! من صلى العصر في وقتها حفظه الله وأسعد يومه."),
    MAGHRIB("MAGHRIB", "المغرب", "🌇", "ما شاء الله! وقت المغرب أجمل وقت تجتمع فيه الأسرة على الخير."),
    ISHA("ISHA", "العشاء", "🌙", "بطل اليوم! ختمت يومك بصلاة العشاء لتنام في حفظ الله.")
}

data class FamilyTimeSlot(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val tip: String
)

data class HadithItem(
    val id: String,
    val category: String,
    val title: String,
    val text: String,
    val source: String,
    val explanation: String,
    val suitableTimeIds: List<String>
)

object QuranAndFamilyData {

    val surahs: List<QuranSurah> = listOf(
        QuranSurah(
            id = "fatiha",
            surahNumber = 1,
            startGlobalAyah = 1,
            name = "سورة الفاتحة",
            meaningForKids = "أعظم سورة في القرآن، نقرؤها في كل صلاة لندعو الله أن يهدينا الطريق المستقيم.",
            ayahs = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "مَالِكِ يَوْمِ الدِّينِ",
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"
            ),
            ayahTajweedTips = listOf(
                listOf(
                    TajweedTip("اللَّهِ", TajweedRuleType.TAFKHEEM, "ترقق لام «اللَّهِ» هنا لأن قبلها كسرة (بِسْمِ)."),
                    TajweedTip("الرَّحِيمِ", TajweedRuleType.MADD, "مد عارض للسكون عند الوقف (2 أو 4 أو 6 حركات).")
                ),
                listOf(
                    TajweedTip("لِلَّهِ", TajweedRuleType.TAFKHEEM, "لام لفظ الجلالة مرققة لسبقها بكسر."),
                    TajweedTip("الْعَالَمِينَ", TajweedRuleType.MADD, "نمد الياء عند الوقف مدّاً عارضاً للسكون.")
                ),
                listOf(
                    TajweedTip("الرَّحْمَٰنِ", TajweedRuleType.MADD, "ألف خنجرية تُمد حركتين مدّاً طبيعياً."),
                    TajweedTip("الرَّحِيمِ", TajweedRuleType.MADD, "مد عارض للسكون عند الوقف على آخر الآية.")
                ),
                listOf(
                    TajweedTip("الدِّينِ", TajweedRuleType.MADD, "تشديد الدال مع كسرها ثم مد الياء عند الوقف.")
                ),
                listOf(
                    TajweedTip("نَسْتَعِينُ", TajweedRuleType.MADD, "مد عارض للسكون مع تسكين النون عند الوقف.")
                ),
                listOf(
                    TajweedTip("الصِّرَاطَ", TajweedRuleType.TAFKHEEM, "الصاد والطاء مفخمتان، فنميز الصاد عن السين.")
                ),
                listOf(
                    TajweedTip("أَنْعَمْتَ", TajweedRuleType.IKHFA_IDGHAM, "إظهار النون الساكنة بوضوح قبل حرف العين، وإظهار الميم قبل التاء."),
                    TajweedTip("الضَّالِّينَ", TajweedRuleType.MADD, "مد لازم كلمي مثقل بمقدار 6 حركات ثم تشديد اللام.")
                )
            )
        ),
        QuranSurah(
            id = "ikhlas",
            surahNumber = 112,
            startGlobalAyah = 6222,
            name = "سورة الإخلاص",
            meaningForKids = "تعلمنا أن الله واحد أحد، لا يشبهه شيء، وهو الغني الذي نلجأ إليه في كل حاجاتنا.",
            ayahs = listOf(
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "اللَّهُ الصَّمَدُ",
                "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"
            ),
            ayahTajweedTips = listOf(
                listOf(
                    TajweedTip("اللَّهُ", TajweedRuleType.TAFKHEEM, "تفخيم لام لفظ الجلالة لأن قبلها ضمة (هُوَ -> واو مفتوحة ثم لفظ الجلالة)."),
                    TajweedTip("أَحَدٌ", TajweedRuleType.QALQALAH, "قلقلة كبرى على الدال عند الوقف عليها ساكنة.")
                ),
                listOf(
                    TajweedTip("الصَّمَدُ", TajweedRuleType.QALQALAH, "تفخيم الصاد، وقلقلة الدال عند الوقف عليها.")
                ),
                listOf(
                    TajweedTip("يَلِدْ / يُولَدْ", TajweedRuleType.QALQALAH, "قلقلة صغرى في «يَلِدْ» وقلقلة كبرى في «يُولَدْ» عند الوقف.")
                ),
                listOf(
                    TajweedTip("يَكُن لَّهُ", TajweedRuleType.IKHFA_IDGHAM, "إدغام النون الساكنة في اللام إدغاماً كاملاً بغير غنة."),
                    TajweedTip("أَحَدٌ", TajweedRuleType.QALQALAH, "قلقلة الدال عند الوقف، وإظهار تنوين «كُفُوًا» قبل الهمزة.")
                )
            )
        ),
        QuranSurah(
            id = "falaq",
            surahNumber = 113,
            startGlobalAyah = 6226,
            name = "سورة الفلق",
            meaningForKids = "نقرؤها في الصباح والمساء وعند النوم لنحفظ أنفسنا بالله من كل شر.",
            ayahs = listOf(
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                "مِن شَرِّ مَا خَلَقَ",
                "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ"
            ),
            ayahTajweedTips = listOf(
                listOf(TajweedTip("الْفَلَقِ", TajweedRuleType.QALQALAH, "قلقلة القاف المفخمة عند الوقف عليها.")),
                listOf(
                    TajweedTip("مِن شَرِّ", TajweedRuleType.IKHFA_IDGHAM, "إخفاء النون الساكنة عند الشين مع غنة لطيفة."),
                    TajweedTip("خَلَقَ", TajweedRuleType.QALQALAH, "قلقلة القاف عند الوقف.")
                ),
                listOf(
                    TajweedTip("مِن شَرِّ", TajweedRuleType.IKHFA_IDGHAM, "إخفاء النون عند الشين بغنة حركتين."),
                    TajweedTip("وَقَبَ", TajweedRuleType.QALQALAH, "قلقلة الباء عند الوقف.")
                ),
                listOf(
                    TajweedTip("النَّفَّاثَاتِ", TajweedRuleType.GHUNNAH, "غنة النون المشددة بمقدار حركتين، مع إخراج طرف اللسان في الثاء."),
                    TajweedTip("الْعُقَدِ", TajweedRuleType.QALQALAH, "قلقلة الدال عند الوقف.")
                ),
                listOf(
                    TajweedTip("حَاسِدٍ إِذَا", TajweedRuleType.IKHFA_IDGHAM, "إظهار التنوين بوضوح قبل الهمزة."),
                    TajweedTip("حَسَدَ", TajweedRuleType.QALQALAH, "قلقلة الدال عند الوقف.")
                )
            )
        ),
        QuranSurah(
            id = "nas",
            surahNumber = 114,
            startGlobalAyah = 6231,
            name = "سورة الناس",
            meaningForKids = "نستعيذ فيها برب الناس وملكهم وإلههم من وسوسة الشيطان حتى يبقى قلبنا مطمئناً.",
            ayahs = listOf(
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                "مَلِكِ النَّاسِ",
                "إِلَٰهِ النَّاسِ",
                "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                "مِنَ الْجِنَّةِ وَالنَّاسِ"
            ),
            ayahTajweedTips = listOf(
                listOf(TajweedTip("النَّاسِ", TajweedRuleType.GHUNNAH, "غنة كاملة في النون المشددة بمقدار حركتين مع مد الألف عند الوقف.")),
                listOf(TajweedTip("النَّاسِ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين.")),
                listOf(
                    TajweedTip("إِلَٰهِ", TajweedRuleType.MADD, "مد طبيعي حركتان في الألف الخنجرية."),
                    TajweedTip("النَّاسِ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين.")
                ),
                listOf(
                    TajweedTip("مِن شَرِّ", TajweedRuleType.IKHFA_IDGHAM, "إخفاء النون الساكنة عند الشين بغنة."),
                    TajweedTip("الْخَنَّاسِ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين.")
                ),
                listOf(
                    TajweedTip("النَّاسِ", TajweedRuleType.GHUNNAH, "غنة النون المشددة، وتفخيم الصاد في «صُدُورِ».")
                ),
                listOf(
                    TajweedTip("الْجِنَّةِ وَالنَّاسِ", TajweedRuleType.GHUNNAH, "غنة حركتان في نون «الْجِنَّةِ» ونون «النَّاسِ».")
                )
            )
        ),
        QuranSurah(
            id = "kawthar",
            surahNumber = 108,
            startGlobalAyah = 6205,
            name = "سورة الكوثر",
            meaningForKids = "تذكرنا بنعم الله الكثيرة وبأن نشكر الله بالصلاة والقربان والإحسان.",
            ayahs = listOf(
                "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
                "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
            ),
            ayahTajweedTips = listOf(
                listOf(
                    TajweedTip("إِنَّا أَعْطَيْنَاكَ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتان، ثم مد منفصل (4 حركات) في «إِنَّا أَعْطَيْنَاكَ».")
                ),
                listOf(
                    TajweedTip("وَانْحَرْ", TajweedRuleType.IKHFA_IDGHAM, "إظهار النون الساكنة قبل الحاء وتفخيم الراء الساكنة المفتوح ما قبلها.")
                ),
                listOf(
                    TajweedTip("إِنَّ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين."),
                    TajweedTip("الْأَبْتَرُ", TajweedRuleType.QALQALAH, "قلقلة الباء الساكنة قلقلة صغرى.")
                )
            )
        ),
        QuranSurah(
            id = "asr",
            surahNumber = 103,
            startGlobalAyah = 6177,
            name = "سورة العصر",
            meaningForKids = "تعلمنا قيمة الوقت، وأن الفوز بالإيمان والعمل الصالح والتواصي بالحق والصبر.",
            ayahs = listOf(
                "وَالْعَصْرِ",
                "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ",
                "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ"
            ),
            ayahTajweedTips = listOf(
                listOf(TajweedTip("وَالْعَصْرِ", TajweedRuleType.TAFKHEEM, "نحافظ على تفخيم الصاد والراء عند الوقف دون قلقلة.")),
                listOf(
                    TajweedTip("إِنَّ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين."),
                    TajweedTip("الْإِنسَانَ", TajweedRuleType.IKHFA_IDGHAM, "إخفاء النون الساكنة عند السين بغنة.")
                ),
                listOf(
                    TajweedTip("بِالْحَقِّ", TajweedRuleType.QALQALAH, "قلقلة القاف المشددة عند الوقف عليها."),
                    TajweedTip("بِالصَّبْرِ", TajweedRuleType.QALQALAH, "قلقلة الباء الساكنة وسط الكلمة.")
                )
            )
        ),
        QuranSurah(
            id = "nasr",
            surahNumber = 110,
            startGlobalAyah = 6214,
            name = "سورة النصر",
            meaningForKids = "تعلمنا أن نشكر الله ونسبحه ونستغفره دائماً عند كل نجاح وتوفيق.",
            ayahs = listOf(
                "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
                "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا",
                "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ إِنَّهُ كَانَ تَوَّابًا"
            ),
            ayahTajweedTips = listOf(
                listOf(
                    TajweedTip("جَاءَ", TajweedRuleType.MADD, "مد واجب متصل بمقدار 4 أو 5 حركات."),
                    TajweedTip("اللَّهِ", TajweedRuleType.TAFKHEEM, "تفخيم لام لفظ الجلالة لسبقها بضمة.")
                ),
                listOf(
                    TajweedTip("النَّاسَ", TajweedRuleType.GHUNNAH, "غنة النون المشددة حركتين."),
                    TajweedTip("يَدْخُلُونَ", TajweedRuleType.QALQALAH, "قلقلة الدال الساكنة قلقلة صغرى.")
                ),
                listOf(
                    TajweedTip("إِنَّهُ", TajweedRuleType.GHUNNAH, "غنة النون المشددة مع مد الصلة الصغرى حركتين."),
                    TajweedTip("تَوَّابًا", TajweedRuleType.MADD, "مد عوض عن التنوين بالفتح بمقدار حركتين عند الوقف.")
                )
            )
        ),
        QuranSurah(
            id = "quraysh",
            surahNumber = 106,
            startGlobalAyah = 6194,
            name = "سورة قريش",
            meaningForKids = "تذكرنا بنعمة الطعام والأمان، فنشكر رب البيت الحرام ونعبده وحده.",
            ayahs = listOf(
                "لِإِيلَافِ قُرَيْشٍ",
                "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ",
                "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ",
                "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ"
            ),
            ayahTajweedTips = listOf(
                listOf(TajweedTip("قُرَيْشٍ", TajweedRuleType.MADD, "مد لين عارض للسكون عند الوقف على الياء الساكنة.")),
                listOf(TajweedTip("الشِّتَاءِ", TajweedRuleType.MADD, "مد واجب متصل بمقدار 4 أو 5 حركات.")),
                listOf(TajweedTip("هَٰذَا", TajweedRuleType.MADD, "مد طبيعي بالألف الخنجرية حركتين.")),
                listOf(
                    TajweedTip("أَطْعَمَهُم مِّن", TajweedRuleType.QALQALAH, "قلقلة الطاء الساكنة، وإدغام الميمين بغنة كاملة."),
                    TajweedTip("مِّن جُوعٍ وَآمَنَهُم", TajweedRuleType.IKHFA_IDGHAM, "إخفاء النون عند الجيم بغنة، وإدغام التنوين في الواو بغنة.")
                )
            )
        )
    )

    fun normalizeArabicForTasmia(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            when {
                ch in '\u064B'..'\u065F' -> Unit
                ch == '\u0670' || ch == '\u0640' -> Unit
                ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> sb.append('ا')
                ch == 'ى' -> sb.append('ي')
                ch == 'ة' -> sb.append('ه')
                ch == 'ؤ' -> sb.append('و')
                ch == 'ئ' -> sb.append('ي')
                ch.isLetterOrDigit() || ch.isWhitespace() -> sb.append(ch)
                else -> sb.append(' ')
            }
        }
        return sb.toString().trim().replace(Regex("\\s+"), " ")
    }

    fun evaluateTasmia(expected: String, actual: String): TasmiaResult {
        val expectedRawWords = expected.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val expectedNorm = expectedRawWords.map { normalizeArabicForTasmia(it) }
        val actualNorm = normalizeArabicForTasmia(actual).split(" ").filter { it.isNotBlank() }

        if (expectedNorm.isEmpty()) {
            return TasmiaResult(0, 0, 0, emptyList())
        }

        val actualSet = actualNorm.toMutableList()
        var matched = 0
        val matches = expectedRawWords.mapIndexed { idx, rawWord ->
            val target = expectedNorm[idx]
            val foundIndex = actualSet.indexOfFirst { it == target }
            if (foundIndex >= 0) {
                actualSet.removeAt(foundIndex)
                matched++
                rawWord to true
            } else {
                rawWord to false
            }
        }
        val percent = ((matched * 100f) / expectedNorm.size).toInt().coerceIn(0, 100)
        return TasmiaResult(
            accuracyPercent = percent,
            matchedWords = matched,
            totalWords = expectedNorm.size,
            wordMatches = matches
        )
    }

    val familyTimeSlots: List<FamilyTimeSlot> = listOf(
        FamilyTimeSlot(
            id = "after_fajr",
            title = "بعد صلاة الفجر",
            emoji = "🌅",
            description = "وقت البركة والصفاء قبل بدء اليوم المدرسي",
            tip = "مناسب لأذكار الصباح وآية قصيرة تفتح يومنا بالخير."
        ),
        FamilyTimeSlot(
            id = "after_asr",
            title = "بعد صلاة العصر",
            emoji = "☀️",
            description = "استراحة عائلية لطيفة مع كوب عصير وحديث قصير",
            tip = "مناسب لأحاديث الصدق ومساعدة الآخرين والأخلاق في المدرسة."
        ),
        FamilyTimeSlot(
            id = "after_maghrib",
            title = "بعد صلاة المغرب",
            emoji = "🌇",
            description = "أفضل وقت لتجمع الأسرة ومراجعة السور والآداب",
            tip = "وقت هادئ يجتمع فيه الأب والأم والأبناء لتلاوة سورة وتبادل الابتسامات."
        ),
        FamilyTimeSlot(
            id = "before_sleep",
            title = "بعد العشاء وقبل النوم",
            emoji = "🌙",
            description = "جلسة دافئة للهدوء وقراءة حديث لطيف وأذكار النوم",
            tip = "مناسب لأحاديث الرفق، الشكر، ومحاسبة النفس بلطف قبل النوم."
        ),
        FamilyTimeSlot(
            id = "friday_morning",
            title = "صباح يوم الجمعة",
            emoji = "🕌",
            description = "اجتماع مبارك مع الأسرة وتذكير بصلة الرحم والصلاة على النبي ﷺ",
            tip = "مناسب لأحاديث بر الوالدين وصلة الرحم والتسامح."
        )
    )

    val hadiths: List<HadithItem> = listOf(
        HadithItem(
            id = "h_prayer",
            category = "الصلاة",
            title = "أحب الأعمال إلى الله",
            text = "قال رسول الله ﷺ: «أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ الصَّلاَةُ عَلَى وَقْتِهَا، ثُمَّ بِرُّ الْوَالِدَيْنِ».",
            source = "متفق عليه",
            explanation = "عندما نسمع الأذان ونصلي في الوقت المناسب مع الابتسامة وطاعة أمنا وأبينا، نفوز بأحب الأعمال إلى الله.",
            suitableTimeIds = listOf("after_fajr", "after_maghrib")
        ),
        HadithItem(
            id = "h_family_best",
            category = "الأسرة",
            title = "خيركم لأهله",
            text = "قال رسول الله ﷺ: «خَيْرُكُمْ خَيْرُكُمْ لِأَهْلِهِ، وَأَنَا خَيْرُكُمْ لِأَهْلِي».",
            source = "رواه الترمذي",
            explanation = "أفضل بطل هو من يكون لطيفاً ومتعاوناً مع أمه وأبيه وإخوته في البيت قبل أي مكان آخر.",
            suitableTimeIds = listOf("after_maghrib", "friday_morning")
        ),
        HadithItem(
            id = "h_quran_gathering",
            category = "مجلس القرآن",
            title = "الاجتماع على الذكر والقرآن",
            text = "قال رسول الله ﷺ: «مَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ إِلَّا نَزَلَتْ عَلَيْهِمُ السَّكِينَةُ وَغَشِيَتْهُمُ الرَّحْمَةُ».",
            source = "رواه مسلم",
            explanation = "تجمعنا مع الأسرة لقراءة القرآن وتسميعه ينشر الطمأنينة والمحبة والبركة في البيت كله.",
            suitableTimeIds = listOf("after_maghrib", "after_fajr", "friday_morning")
        ),
        HadithItem(
            id = "h_truth",
            category = "الصدق",
            title = "الصدق يهدي إلى البر",
            text = "قال رسول الله ﷺ: «عَلَيْكُمْ بِالصِّدْقِ، فَإِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ، وَإِنَّ الْبِرَّ يَهْدِي إِلَى الْجَنَّةِ».",
            source = "متفق عليه",
            explanation = "قول الحقيقة دائماً يقودنا إلى كل عمل طيب ويجعلنا من أهل الجنة المحبوبين.",
            suitableTimeIds = listOf("after_asr", "after_maghrib")
        ),
        HadithItem(
            id = "h_kindness",
            category = "الرفق والكلمة الطيبة",
            title = "تبسمك صدقة",
            text = "قال رسول الله ﷺ: «تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ، وَإِمَاطَتُكَ الأَذَى عَنِ الطَّرِيقِ صَدَقَةٌ».",
            source = "رواه الترمذي",
            explanation = "حتى الابتسامة الدافئة لأفراد أسرتنا وأصدقائنا هي صدقة نؤجر عليها!",
            suitableTimeIds = listOf("after_asr", "friday_morning")
        ),
        HadithItem(
            id = "h_sleep_thanks",
            category = "الشكر والسكينة",
            title = "حمد الله وشكره",
            text = "قال رسول الله ﷺ: «الطَّاعِمُ الشَّاكِرُ بِمَنْزِلَةِ الصَّائِمِ الصَّابِرِ».",
            source = "رواه الترمذي",
            explanation = "قبل النوم أو بعد الطعام نتذكر نعم الله الكثيرة علينا ونقول: الحمد لله رب العالمين.",
            suitableTimeIds = listOf("before_sleep", "after_asr")
        ),
        HadithItem(
            id = "h_silat_rahim",
            category = "صلة الرحم",
            title = "بركة صلة الرحم",
            text = "قال رسول الله ﷺ: «مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ، وَيُنْسَأَ لَهُ فِي أَثَرِهِ، فَلْيَصِلْ رَحِمَهُ».",
            source = "متفق عليه",
            explanation = "السؤال عن الجد والجدة والأقارب وزيارتهم في الأوقات المباركة يجلب الرزق والبركة وطول العمر بالخير.",
            suitableTimeIds = listOf("friday_morning", "after_maghrib")
        )
    )

    fun encouragementMessages(childName: String): List<String> = listOf(
        "يا $childName، الصلاة في وقتها نور لقلبك وراحة ليومك كله! هل توضأت واستعددت للصلاة القادمة؟ 🕌",
        "يا $childName، أجمل دقائق اليوم هي حين تجتمع مع أمك وأبيك وإخوتك على آية أو حديث شريف! 👨‍👩‍👧‍👦",
        "أبطال المستقبل يا $childName يحافظون على صلواتهم الخمس، ويذكرون الله قبل النوم وعند الاستيقاظ! ⭐",
        "يا $childName، ادعُ أسرتك اليوم إلى جلسة هادئة بعد صلاة المغرب لقراءة سورة قصيرة والابتسام معاً! 🌇",
        "تذكر يا $childName: بسم الله قبل كل عمل، والحمد لله بعد كل نعمة، وصلاتك هي سر قوتك وتفوقك! 🌟"
    )
}
