package com.example.domain

object CurriculumData {

    val lessons: List<ValueLesson> = listOf(
        // 1. Manners & Honesty
        ValueLesson(
            id = "l_honesty",
            world = BehaviorWorld.MANNERS_HONESTY,
            title = "الصدق ينجي دائماً",
            ruling = RulingType.HALAL,
            shortSummary = "قول الحقيقة حتى لو أخطأنا، وتجنب الكذب لأنه حرام.",
            detailedGuidance = "الطفل الصادق يحبه الله ويحبه والداه وأصدقاؤه. إذا كسرت كوباً بالخطأ أو تأخرت، قول الحقيقة بشجاعة يجعلك بطلاً أميناً، أما الكذب فهو سلوك محرم يضيع الثقة.",
            wisdomNote = "قال رسول الله ﷺ: «عليكم بالصدق، فإن الصدق يهدي إلى البر»",
            scenarioQuestion = "سقطت الكرة من يدك وكسرت أصيص الزرع في المنزل، ماذا تفعل؟",
            options = listOf(
                "أخبر أمي بالحقيقة وأعتذر وأساعد في التنظيف",
                "أختبئ وأقول إن القطة هي من كسرته",
                "أرمي القطع في سلة المهملات سراً"
            ),
            correctOptionIndex = 0,
            feedbackCorrect = "أحسنت يا بطل! الصدق والاعتذار شجاعة يحبها الله.",
            feedbackWrong = "الكذب لا يحل المشكلة، الصدق يرضي الله ويجعل والديك فخورين بك."
        ),
        ValueLesson(
            id = "l_trust",
            world = BehaviorWorld.MANNERS_HONESTY,
            title = "حفظ الأمانة ورد الحقوق",
            ruling = RulingType.HALAL,
            shortSummary = "حفظ ما يأتمننا عليه الآخرون وعدم أخذ ما ليس لنا.",
            detailedGuidance = "إذا وجدت قلماً أو نقوداً في الفصل أو استعرت لعبة من صديقك، يجب أن تحافظ عليها وتعيدها لصاحبها كاملة، فأخذ مال أو أغراض الغير بغير إذن حرام.",
            wisdomNote = "من صفات المؤمن أداء الأمانة إلى من ائتمنه",
            scenarioQuestion = "وجدت ساعة جميلة في ساحة المدرسة لا تعرف صاحبها، ما التصرف الصحيح؟",
            options = listOf(
                "أضعها في حقيبتي وأحتفظ بها",
                "أسلمها لمعلم الفصل أو الإدارة للبحث عن صاحبها",
                "أعطيها لصديقي هدية"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "رائع! تسليم اللقطة للأستاذ أمانة عظيمة.",
            feedbackWrong = "أغراض الآخرين أمانة، ويجب إعادتها لأصحابها أو تسليمها للمعلم."
        ),
        ValueLesson(
            id = "l_salam",
            world = BehaviorWorld.MANNERS_HONESTY,
            title = "إفشاء السلام والابتسامة",
            ruling = RulingType.ADAB,
            shortSummary = "تحية الآخرين بابتسامة طيبة وقول: السلام عليكم.",
            detailedGuidance = "عندما ندخل البيت أو المدرسة أو نمر بجارنا، نبدأ بالسلام بوجه بشوش. السلام ينشر المحبة والمودة بين الناس وتؤجر عليه بالحسنات.",
            wisdomNote = "قال رسول الله ﷺ: «تبسمك في وجه أخيك لك صدقة»",
            scenarioQuestion = "دخلت غرفة الجلوس وكان جدك وأهلك مجتمعين، ماذا تقول أولاً؟",
            options = listOf(
                "أجلس صامتاً وأشاهد التلفاز فوراً",
                "أقول: السلام عليكم ورحمة الله وبركاته بابتسامة",
                "أطلب الطعام بصوت عالٍ"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "ما شاء الله! إفشاء السلام يملأ البيت بركة ومحبة.",
            feedbackWrong = "البداية بالسلام والابتسامة هي أجمل آداب الدخول."
        ),
        ValueLesson(
            id = "l_kind_animals",
            world = BehaviorWorld.MANNERS_HONESTY,
            title = "الرفق بالحيوان",
            ruling = RulingType.HALAL,
            shortSummary = "إطعام الحيوانات الأليفة وعدم إيذائها أبداً.",
            detailedGuidance = "الحيوانات مخلوقات تشعر بالجوع والألم مثلنا. الرحمة بها وسقايتها وإطعامها سبب في رضا الله، أما تعذيبها أو ضربها فهو حرام وظلم كبير.",
            wisdomNote = "«في كل كبد رطبة أجر» — الرحمة بالحيوان صدقة عظيمة",
            scenarioQuestion = "رأيت قطة صغيرة عطشانة في الحديقة، ماذا تفعل؟",
            options = listOf(
                "أطاردها لأخيفها",
                "أضع لها ماءً نظيفاً في طبق صغير بهدوء",
                "أتجاهلها وأكمل اللعب"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "قلب رحيم! سقي القطة عمل صالح يرضي الله.",
            feedbackWrong = "إيذاء الحيوانات حرام، والرفق بها يجلب الأجر والبركة."
        ),
        ValueLesson(
            id = "l_respect_elders",
            world = BehaviorWorld.MANNERS_HONESTY,
            title = "توقير الكبير ورحمة الصغير",
            ruling = RulingType.ADAB,
            shortSummary = "احترام الكبار ومساعدتهم، واللطف مع الأطفال الأصغر سناً.",
            detailedGuidance = "نخفض صوتنا عندما نتحدث مع والدينا ومعلمينا وكبار السن، ونفسح لهم المكان، ونحمل عنهم الأكياس الثقيلة، ونلاعب إخوتنا الصغار برفق.",
            wisdomNote = "قال رسول الله ﷺ: «ليس منا من لم يرحم صغيرنا ويوقر كبيرنا»",
            scenarioQuestion = "رأيت جارتك المسنة تحمل حقيبة ثقيلة عند الدرج، ماذا تفعل؟",
            options = listOf(
                "أستأذنها بأدب لأساعدها في حمل الحقيبة",
                "أسبقها راكضاً على الدرج",
                "أنظر إليها دون مساعدة"
            ),
            correctOptionIndex = 0,
            feedbackCorrect = "أدب رفيع! مساعدة الكبار من أجمل الأخلاق الإسلامية.",
            feedbackWrong = "المبادرة بمساعدة كبار السن أدب جميل يحبه الله."
        ),

        // 2. Halal Food & Etiquette
        ValueLesson(
            id = "l_bismillah",
            world = BehaviorWorld.HALAL_FOOD,
            title = "التسمية والأكل باليمين",
            ruling = RulingType.ADAB,
            shortSummary = "غسل اليدين وقول بسم الله والأكل باليد اليمنى.",
            detailedGuidance = "قبل الطعام نغسل أيدينا بالماء والصابون، ثم نجلس ونقول «بسم الله»، ونأكل بيدنا اليمنى مما يلينا، وبعد الانتهاء نقول «الحمد لله».",
            wisdomNote = "قال رسول الله ﷺ: «يا غلام سمِّ الله، وكل بيمينك، وكل مما يليك»",
            scenarioQuestion = "جلست لتناول الغداء مع عائلتك، ما أول خطوة بعد غسل اليدين؟",
            options = listOf(
                "أبدأ الأكل بسرعة باليد اليسرى",
                "أقول: بسم الله، وآكل باليد اليمنى من الطبق أمامي",
                "أقف وأتناول الطعام واقفاً"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "بطل السُّنن! التسمية واليمين تجلب البركة في الطعام.",
            feedbackWrong = "لا تنسَ أن تقول بسم الله وتأكل بيدك اليمنى مما يليك."
        ),
        ValueLesson(
            id = "l_check_halal",
            world = BehaviorWorld.HALAL_FOOD,
            title = "تحري الطعام الحلال الطيب",
            ruling = RulingType.HALAL,
            shortSummary = "نتأكد من أن الطعام والشراب حلال وطيب وخالٍ من المحرمات.",
            detailedGuidance = "أمرنا الله أن نأكل من الطيبات الحلال كالفواكه والخضروات واللحوم المذبوحة ذبحاً حلالاً، ونبتعد عن كل ما حرمه الله أو يضر أجسامنا كالمواد المسكرة أو لحم الخنزير.",
            wisdomNote = "قال الله تعالى: ﴿كُلُوا مِنَ الطَّيِّبَاتِ وَاعْمَلُوا صَالِحًا﴾",
            scenarioQuestion = "عُرضت عليك حلوى في متجر ولا تعرف مكوناتها جيداً، ماذا تفعل؟",
            options = listOf(
                "أتناولها فوراً دون أن أسأل",
                "أسأل والديّ أو أقرأ المكونات لأتأكد أنها حلال وصحية",
                "آخذها لأن لونها جميل فقط"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "ذكي وواعٍ! التحقق من الحلال يحفظ صحتنا وديننا.",
            feedbackWrong = "المسلم يتأكد دائماً أن طعامه حلال وطيب قبل تناوله."
        ),
        ValueLesson(
            id = "l_no_waste",
            world = BehaviorWorld.HALAL_FOOD,
            title = "عدم الإسراف وحفظ النعمة",
            ruling = RulingType.HARAM,
            shortSummary = "نأخذ قدر حاجتنا فقط؛ فالإسراف ورمي الطعام سلوك محرم.",
            detailedGuidance = "الطعام نعمة عظيمة من الله، وهناك أطفال كثيرون يتمنون لقمة. نضع في طبقنا ما نستطيع أكله فقط ولا نرمي الخبز أو الطعام في القمامة.",
            wisdomNote = "قال الله تعالى: ﴿وَكُلُوا وَاشْرَبُوا وَلَا تُسْرِفُوا﴾",
            scenarioQuestion = "تريد أن تضع طعاماً في طبقك وأنت لست جائعاً جداً، ماذا تفعل؟",
            options = listOf(
                "أملأ الطبق كثيراً ثم أرمي الباقي",
                "أضع كمية صغيرة تكفيني وإذا احتجت أزيد",
                "آخذ كل الحلويات وحدي"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "أحسنت! الاعتدال وحفظ النعمة شكر عملي لله.",
            feedbackWrong = "رمي الطعام إسراف نهانا الله عنه؛ نأخذ قدر حاجتنا فقط."
        ),
        ValueLesson(
            id = "l_clean_hands",
            world = BehaviorWorld.HALAL_FOOD,
            title = "النظافة قبل الطعام وبعده",
            ruling = RulingType.ADAB,
            shortSummary = "النظافة من الإيمان وتحمي أجسامنا التي هي أمانة.",
            detailedGuidance = "جسمنا أمانة من الله، لذلك نغسل أيدينا قبل الأكل وبعده، وننظف أسناننا، ونبقي مكان جلوسنا نظيفاً ومرتباً.",
            wisdomNote = "الطهور شطر الإيمان",
            scenarioQuestion = "عدت من اللعب بالرمل في الحديقة وتريد أكل تفاحة، ماذا تفعل أولاً؟",
            options = listOf(
                "أمسح يدي في ملابسي وآكل",
                "أغسل يدي والتفاحة بالماء جيداً",
                "آكل مباشرة لأنني جائع"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "نظيف وصحي! الاهتمام بالنظافة طاعة لله وحفاظ على الصحة.",
            feedbackWrong = "غسل اليدين والفاكهة يحميك من الجراثيم وهو من آداب المسلم."
        ),

        // 3. Good Speech & Friendship
        ValueLesson(
            id = "l_kind_word",
            world = BehaviorWorld.GOOD_SPEECH,
            title = "الكلمة الطيبة صدقة",
            ruling = RulingType.HALAL,
            shortSummary = "نختار الكلمات الجميلة ونجتنب السباب والألفاظ القبيحة.",
            detailedGuidance = "الكلام الطيب يسعد القلوب ويدخل السرور على أصدقائنا، أما الشتم والسخرية وإطلاق الألقاب السيئة فهي محرمة وتؤذي المشاعر.",
            wisdomNote = "قال رسول الله ﷺ: «والكلمة الطيبة صدقة»",
            scenarioQuestion = "أخطأ زميلك في قراءة كلمة في الفصل، كيف تتصرف؟",
            options = listOf(
                "أضحك عليه بصوت عالٍ",
                "أشجعه وأقول له: لا بأس، المحاولة القادمة أفضل",
                "أطلق عليه لقباً مضحكاً"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "ما أرقى أخلاقك! تشجيع الأصدقاء صدقة عظيمة.",
            feedbackWrong = "السخرية من الآخرين حرام وتجرح القلوب؛ الكلمة الطيبة أجمل."
        ),
        ValueLesson(
            id = "l_no_gossip",
            world = BehaviorWorld.GOOD_SPEECH,
            title = "تجنب الغيبة والنميمة",
            ruling = RulingType.HARAM,
            shortSummary = "لا نتكلم عن صديقنا بسوء وهو غير موجود ولا ننقل كلاماً يفرق بين الناس.",
            detailedGuidance = "الغيبة أن تذكر صديقك بما يكره في غيابه، وهي حرام شبهها القرآن بأمر قبيح جداً. نحفظ لساننا ونذكر أصدقاءنا بالخير أو نصمت.",
            wisdomNote = "قال الله تعالى: ﴿وَلَا يَغْتَب بَّعْضُكُم بَعْضًا﴾",
            scenarioQuestion = "بدأ بعض الأولاد يتحدثون بالسوء عن زميل غائب، ماذا تفعل؟",
            options = listOf(
                "أشاركهم الحديث لأضحك",
                "أذكر صفة جميلة فيه أو أنصحهم بتغيير الموضوع",
                "أذهب لأخبره بما قالوه لأشعل مشكلة"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "بطل شجاع! الدفاع عن الغائب يحفظ المحبة ويرضي الله.",
            feedbackWrong = "الغيبة والنميمة محرمتان؛ المسلم يحفظ لسانه ويصلح بين أصدقائه."
        ),
        ValueLesson(
            id = "l_permission",
            world = BehaviorWorld.GOOD_SPEECH,
            title = "أدب الاستئذان",
            ruling = RulingType.ADAB,
            shortSummary = "نطرق الباب ونستأذن قبل الدخول أو استخدام أغراض الآخرين.",
            detailedGuidance = "سواء كنت في البيت أمام غرفة والديك أو أردت استخدام ألوان صديقك، الاستئذان أدب مهم يحفظ الخصوصية ويجعل الجميع يحترمونك.",
            wisdomNote = "الاستئذان ثلاث مرات قبل الدخول من هدي النبي ﷺ",
            scenarioQuestion = "تريد استعارة ممحاة زميلك أثناء الحصة وهو يكتب، ماذا تفعل؟",
            options = listOf(
                "آخذها من مقلمته دون أن أخبره",
                "أستأذنه بلطف: هل تسمح لي باستعارة الممحاة؟",
                "أسحبها من يده"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "مهذب جداً! الاستئذان دليل احترام وأمانة.",
            feedbackWrong = "أخذ أغراض الغير دون إذن خطأ، استأذن دائماً بلطف."
        ),
        ValueLesson(
            id = "l_sharing",
            world = BehaviorWorld.GOOD_SPEECH,
            title = "المشاركة والإيثار",
            ruling = RulingType.HALAL,
            shortSummary = "مشاركة الألعاب والحلوى مع الإخوة والأقران تبعد الأنانية.",
            detailedGuidance = "عندما تشارك لعبتك أو طعامك مع صديقك، تزيد السعادة بينكما ويبارك الله لك فيما تملك، ويحبك أصدقاؤك.",
            wisdomNote = "قال رسول الله ﷺ: «لا يؤمن أحدكم حتى يحب لأخيه ما يحب لنفسه»",
            scenarioQuestion = "لديك لعبتان جميلتان وجاء صديقك ليلعب معك، ماذا تفعل؟",
            options = listOf(
                "أخفي اللعبة الثانية وأقول إنها مكسورة",
                "أعطيه لعبة ليلعب معي ونستمتع سوياً",
                "أطلب منه أن يجلس ويشاهدني فقط"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "صديق رائع! اللعب المشترك أمتع وأجمل.",
            feedbackWrong = "المشاركة تزرع الفرح وتجعل الصداقة أقوى."
        ),

        // 4. Daily Halal & Haram
        ValueLesson(
            id = "l_parents",
            world = BehaviorWorld.DAILY_HALAL_HARAM,
            title = "بر الوالدين وطاعتهما",
            ruling = RulingType.HALAL,
            shortSummary = "طاعة الأم والأب في المعروف وقول كلام لطيف لهما، وتجنب العقوق.",
            detailedGuidance = "الله أمرنا أن نكون لطفاء مع والدينا، نجيب نداءهما بسرعة وابتسامة، ولا نقول لهما «أف» أو نرفع صوتنا عليهما أبداً لأن عقوقهما من أكبر المحرمات.",
            wisdomNote = "قال الله تعالى: ﴿وَبِالْوَالِدَيْنِ إِحْسَانًا﴾",
            scenarioQuestion = "نادتك أمك لتساعدها في ترتيب المائدة وأنت تلعب، ماذا تفعل؟",
            options = listOf(
                "أتأفف وأتظاهر أنني لم أسمع",
                "أقول: حاضر يا أمي، وأترك اللعب لأساعدها بابتسامة",
                "أصرخ وأرفض المساعدة"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "بار بوالديك! رضا الله في رضا الوالدين.",
            feedbackWrong = "التأفف ورفع الصوت على الوالدين حرام؛ المبادرة بالطاعة ترضي الله."
        ),
        ValueLesson(
            id = "l_fair_play",
            world = BehaviorWorld.DAILY_HALAL_HARAM,
            title = "اللعب النظيف وترك الغش",
            ruling = RulingType.HARAM,
            shortSummary = "نلعب بأمانة ونلتزم بقوانين اللعبة لأن الغش حرام.",
            detailedGuidance = "الفوز الحقيقي يكون بالعدل والأمانة. إذا غششنا في العدّ أو غيّرنا القوانين لنفوز، فهذا غش محرم لا يرضاه الله ويفسد متعة اللعب.",
            wisdomNote = "قال رسول الله ﷺ: «من غش فليس مني»",
            scenarioQuestion = "في لعبة جماعية لم يلاحظ أصدقاؤك أنك لمست الخط الخارجي، ماذا تفعل؟",
            options = listOf(
                "أصمت لأفوز بالخداع",
                "أعترف بصدق وألتزم بقوانين اللعبة",
                "ألوم صديقي بدلاً من نفسي"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "بطل حقيقي! اللعب النظيف والأمانة أجمل من أي فوز زائف.",
            feedbackWrong = "الغش في اللعب أو الدراسة حرام؛ الصدق يجعلك محترماً دائماً."
        ),
        ValueLesson(
            id = "l_charity",
            world = BehaviorWorld.DAILY_HALAL_HARAM,
            title = "الصدقة ومساعدة المحتاج",
            ruling = RulingType.HALAL,
            shortSummary = "إعطاء جزء بسيط من مصروفنا أو ملابسنا الجيدة للمحتاجين.",
            detailedGuidance = "الصدقة تزيد المال بركة وتدخل السعادة على الفقراء. حتى الابتسامة وإزالة حجر عن طريق الناس صدقة يحبها الله.",
            wisdomNote = "قال رسول الله ﷺ: «ما نقصت صدقة من مال»",
            scenarioQuestion = "ادخرت بعض النقود ورأيت صندوق تبرع لإطعام الأسر المحتاجة، ماذا تفعل؟",
            options = listOf(
                "أتصدق بمبلغ بسيط بنية طيبة لوجه الله",
                "أقول إنني صغير ولا أحتاج للصدقة",
                "أنفق كل نقودي في أشياء لا تلزمني"
            ),
            correctOptionIndex = 0,
            feedbackCorrect = "كريم وسخي! الصدقة تبارك لك في مالك وعمرك.",
            feedbackWrong = "حتى القليل من الصدقة عظيم عند الله."
        ),
        ValueLesson(
            id = "l_prayer_time",
            world = BehaviorWorld.DAILY_HALAL_HARAM,
            title = "المحافظة على الصلاة",
            ruling = RulingType.HALAL,
            shortSummary = "الاستجابة للأذان والوضوء وأداء الصلاة في وقتها بهدوء.",
            detailedGuidance = "الصلاة صلة جميلة بيننا وبين الله، تشعرنا بالطمأنينة والشكر. عندما نسمع الأذان نتوضأ بهدوء ونصلي بانتظام.",
            wisdomNote = "الصلاة عماد الدين ونور القلب",
            scenarioQuestion = "سمعت أذان العصر وأنت تشاهد برنامجك المفضل، ما التصرف الأفضل؟",
            options = listOf(
                "أؤجل الصلاة حتى أنسى",
                "أتوضأ وأصلي بهدوء ثم أعود للاستمتاع بوقتي",
                "أصلي بسرعة دون وضوء"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "موفق بإذن الله! الصلاة في وقتها تنير يومك كله.",
            feedbackWrong = "الصلاة بالوضوء في وقتها هي أحب الأعمال إلى الله."
        )
    )

    val sorterChallenges: List<SorterChallenge> = listOf(
        SorterChallenge("s1", "قول «بسم الله» والأكل باليد اليمنى", true, "التسمية والأكل باليمين سنة نبوية جميلة تجلب البركة.", BehaviorWorld.HALAL_FOOD),
        SorterChallenge("s2", "أخذ قلم زميلي من حقيبته دون استئذان", false, "أخذ أغراض الآخرين دون إذن حرام وتعدٍ على ممتلكاتهم.", BehaviorWorld.MANNERS_HONESTY),
        SorterChallenge("s3", "إخبار أمي بالحقيقة عندما أخطئ", true, "الصدق منجاة وصفة يحبها الله ورسوله.", BehaviorWorld.MANNERS_HONESTY),
        SorterChallenge("s4", "رمي الخبز والطعام الصالح في سلة القمامة", false, "الإسراف ورمي النعمة حرام، يجب أن نأخذ قدر حاجتنا فقط.", BehaviorWorld.HALAL_FOOD),
        SorterChallenge("s5", "إطعام قطة عطشانة في الحديقة", true, "الرفق بالحيوان صدقة عظيمة يأجرنا الله عليها.", BehaviorWorld.MANNERS_HONESTY),
        SorterChallenge("s6", "السخرية من صديق أو مناداته بلقب قبيح", false, "السخرية وإيذاء مشاعر الناس محرمان في الإسلام.", BehaviorWorld.GOOD_SPEECH),
        SorterChallenge("s7", "إماطة الأذى وإبعاد الزجاج عن طريق المارة", true, "إزالة الأذى عن الطريق صدقة تحمي الناس.", BehaviorWorld.DAILY_HALAL_HARAM),
        SorterChallenge("s8", "الغش في الامتحان أو أثناء اللعب مع الأصدقاء", false, "الغش حرام؛ المسلم يلعب ويجتهد بأمانة.", BehaviorWorld.DAILY_HALAL_HARAM),
        SorterChallenge("s9", "التأكد من أن الحلوى واللحم حلال وطيب", true, "تحري الحلال الطيب أمر إلهي يحفظ ديننا وصحتنا.", BehaviorWorld.HALAL_FOOD),
        SorterChallenge("s10", "الكلام بسوء عن زميل غائب (الغيبة)", false, "الغيبة حرام؛ نحفظ ألسنتنا ولا نذكر غيرنا إلا بالخير.", BehaviorWorld.GOOD_SPEECH),
        SorterChallenge("s11", "مساعدة جدي أو جدتي وحمل الأكياس عنهما", true, "توقير الكبار ومساعدتهم أدب رفيع وأجر كبير.", BehaviorWorld.MANNERS_HONESTY),
        SorterChallenge("s12", "رفع الصوت والتأفف في وجه الوالدين", false, "عقوق الوالدين والتأفف لهما حرام؛ برهما واجب جميل.", BehaviorWorld.DAILY_HALAL_HARAM),
        SorterChallenge("s13", "رد الأمانة التي وجدتها في ساحة المدرسة", true, "رد اللقطة والأمانة دليل إيمان وأخلاق نبيلة.", BehaviorWorld.MANNERS_HONESTY),
        SorterChallenge("s14", "طرق الباب والاستئذان قبل دخول الغرفة", true, "الاستئذان أدب إسلامي يحفظ الخصوصية والاحترام.", BehaviorWorld.GOOD_SPEECH),
        SorterChallenge("s15", "إهداء صديقي كلمة طيبة وتشجيعه", true, "الكلمة الطيبة صدقة تنشر المحبة والفرح.", BehaviorWorld.GOOD_SPEECH),
        SorterChallenge("s16", "إيذاء الطيور أو تخريب الحدائق العامة", false, "إيذاء المخلوقات وإفساد الممتلكات العامة سلوك محرم.", BehaviorWorld.DAILY_HALAL_HARAM),
        SorterChallenge("s17", "التصدق بجزء من مصروفي لمساعدة محتاج", true, "الصدقة تزيد البركة وتسعد المحتاجين.", BehaviorWorld.DAILY_HALAL_HARAM),
        SorterChallenge("s18", "الشرب والأكل واقفاً بسرعة دون غسل اليدين", false, "السنة أن نغسل أيدينا ونجلس ونشرب بهدوء على دفعات.", BehaviorWorld.HALAL_FOOD),
        SorterChallenge("s19", "مشاركة الألعاب مع إخوتي وأصدقائي", true, "المشاركة تبعد الأنانية وتزيد الألفة بين الأقران.", BehaviorWorld.GOOD_SPEECH),
        SorterChallenge("s20", "الكذب لتجنب العقاب أو لإضحاك الآخرين", false, "الكذب حرام دائماً حتى لو كان على سبيل المزاح.", BehaviorWorld.MANNERS_HONESTY)
    )

    val matchPairs: List<MatchPair> = listOf(
        MatchPair("m1", "الصدق", "قول الحقيقة دائماً"),
        MatchPair("m2", "الأمانة", "رد الأغراض لأصحابها"),
        MatchPair("m3", "الرفق", "إطعام القطة برحمة"),
        MatchPair("m4", "التسمية", "قول بسم الله قبل الأكل"),
        MatchPair("m5", "الاستئذان", "طرق الباب قبل الدخول"),
        MatchPair("m6", "الكلمة الطيبة", "تشجيع صديقي بابتسامة"),
        MatchPair("m7", "حفظ النعمة", "عدم رمي الطعام الزائد"),
        MatchPair("m8", "بر الوالدين", "طاعة أمي وأبي بلطف"),
        MatchPair("m9", "الصدقة", "مساعدة المحتاج من مصروفي"),
        MatchPair("m10", "النظافة", "غسل اليدين قبل الطعام")
    )

    fun lessonToStation(lesson: ValueLesson): PathStation = PathStation(
        id = "st_${lesson.id}",
        kind = StationKind.LESSON_REF,
        refId = lesson.id,
        title = lesson.title,
        prompt = lesson.scenarioQuestion,
        options = lesson.options,
        correctIndex = lesson.correctOptionIndex,
        explanation = "${lesson.shortSummary} — ${lesson.feedbackCorrect}",
        isHalalTag = lesson.ruling != RulingType.HARAM
    )

    fun sorterToStation(challenge: SorterChallenge): PathStation = PathStation(
        id = "st_${challenge.id}",
        kind = StationKind.SORTER_REF,
        refId = challenge.id,
        title = "تحدي حلال أم حرام",
        prompt = "ما حكم هذا السلوك؟\n«${challenge.statement}»",
        options = listOf(
            "حلال ومستحب ✅",
            "حرام / سلوك خاطئ ❌"
        ),
        correctIndex = if (challenge.isHalalOrGood) 0 else 1,
        explanation = challenge.explanation,
        isHalalTag = challenge.isHalalOrGood
    )

    fun createStarterPeerPaths(): List<CustomPath> {
        val saraStations = listOf(
            lessonToStation(lessons[0]),
            sorterToStation(sorterChallenges[1]),
            lessonToStation(lessons[5]),
            sorterToStation(sorterChallenges[6])
        )
        val omarStations = listOf(
            lessonToStation(lessons[9]),
            sorterToStation(sorterChallenges[5]),
            lessonToStation(lessons[13]),
            sorterToStation(sorterChallenges[16])
        )
        return listOf(
            CustomPath(
                title = "مسار أبطال الصدق والنظافة",
                creatorName = "سارة",
                themeIndex = 0,
                stations = saraStations,
                isPeerImported = true,
                shareCode = PathShareCodec.encode("مسار أبطال الصدق والنظافة", "سارة", 0, saraStations)
            ),
            CustomPath(
                title = "رحلة اللسان الطيب والأمانة",
                creatorName = "عمر",
                themeIndex = 2,
                stations = omarStations,
                isPeerImported = true,
                shareCode = PathShareCodec.encode("رحلة اللسان الطيب والأمانة", "عمر", 2, omarStations)
            )
        )
    }
}
