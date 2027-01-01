package com.sehafit.app.domain

enum class HomeEquipment(val arabicLabel: String) {
    PILATES_BOARD("جهاز البيلاتس المنزلي"),
    DUMBBELLS("أثقال متعددة الأوزان"),
    TREADMILL("جهاز المشي"),
    BIKE("الدراجة الهوائية")
}

data class PilatesExercise(
    val id: String,
    val title: String,
    val equipment: HomeEquipment,
    val setsAndReps: String,
    val timerSeconds: Int,
    val estimatedMinutes: Int,
    val met: Double,
    val breathingCue: String,
    val instructions: List<String>,
    val diastasisSafetyNote: String
)

data class PilatesCourse(
    val id: String,
    val levelNumber: Int,
    val title: String,
    val weeksRange: String,
    val subtitle: String,
    val focusGoal: String,
    val exercises: List<PilatesExercise>
)

object PilatesCoursesCatalog {

    val forbiddenMovements: List<String> = listOf(
        "تمارين الطحن التقليدية للبطن (Crunches / Sit-ups) لأنها تزيد الضغط الداخلي وتوسّع الانفصال.",
        "رفع الساقين المزدوج المستقيم من الاستلقاء (Double Leg Raises) قبل بناء ثبات الكور العميق.",
        "البلانك الكامل على الأرض في المراحل الأولى إذا لاحظتِ أو لاحظتَ بروزاً/تقبّباً طولياً في منتصف البطن (Coning).",
        "تمارين الالتواء السريع مع أوزان ثقيلة أو كتم النفس أثناء رفع الأثقال."
    )

    val selfCheckSteps: List<String> = listOf(
        "استلقِ على الظهر مع ثني الركبتين وتثبيت القدمين على الأرض.",
        "ضع إصبعين برفق فوق السرة بمسافة 2 سم تقريباً.",
        "خذ شهيقاً، ومع الزفير ارفع الرأس والكتفين قليلاً للأعلى ولاحظ الفراغ بين عضلتي البطن.",
        "فجوة أقل من إصبعين تُعد طبيعية؛ أكثر من إصبعين أو وجود عمق طري يعني حاجتك لبدء المستوى الأول والتركيز على التنفس العميق."
    )

    fun allCourses(): List<PilatesCourse> = listOf(
        PilatesCourse(
            id = "course_1_rehab",
            levelNumber = 1,
            title = "ترميم الانفصال العضلي والتنفس العميق",
            weeksRange = "الأسبوع 1 – 2",
            subtitle = "تفعيل العضلة المستعرضة البطنية (TVA) وإغلاق الفجوة بلطف دون أي ضغط",
            focusGoal = "إعادة ربط الكور العميق + تنشيط خفيف على جهاز المشي",
            exercises = listOf(
                PilatesExercise(
                    id = "c1_e1",
                    title = "التنفس الحجابي وتفعيل الكور العميق (TVA)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 أنفاس عميقة",
                    timerSeconds = 60,
                    estimatedMinutes = 5,
                    met = 2.2,
                    breathingCue = "شهيق يوسّع الأضلاع جانبياً، وزفير بطيء يسحب السرة برفق للداخل والأعلى.",
                    instructions = listOf(
                        "استلقِ على سطح جهاز البيلاتس المنزلي مع ثني الركبتين وإرخاء الكتفين.",
                        "ضع يديك على جانبي القفص الصدري وخذ شهيقاً هادئاً من الأنف لـ 4 ثوانٍ.",
                        "أخرج الزفير ببطء من الفم كأنك تطفئ شمعة، واشعر بشد لطيف يضم جدار البطن للداخل كالحزام."
                    ),
                    diastasisSafetyNote = "البطن ينسحب للداخل بسلاسة دون تقوّس أسفل الظهر أو بروز منتصف البطن."
                ),
                PilatesExercise(
                    id = "c1_e2",
                    title = "إمالة الحوض اللطيفة (Pelvic Tilts)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 12 تكرار",
                    timerSeconds = 45,
                    estimatedMinutes = 5,
                    met = 2.5,
                    breathingCue = "زفير أثناء إمالة الحوض للخلف وشد البطن، وشهيق عند العودة.",
                    instructions = listOf(
                        "استلقِ على الظهر مع ثني الركبتين والقدمين بمستوى الحوض.",
                        "مع الزفير، اضغط أسفل الظهر بلطف نحو السطح مع تفعيل عضلات البطن العميقة.",
                        "ثبّت الوضعية لـ 3 ثوانٍ ثم عُد لوضع الحياد بهدوء."
                    ),
                    diastasisSafetyNote = "حركة صغيرة ومتحكم بها؛ لا ترفع المؤخرة بالكامل في هذه المرحلة."
                ),
                PilatesExercise(
                    id = "c1_e3",
                    title = "انزلاق الكعب المتبادل (Heel Slides)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 تكرارات لكل ساق",
                    timerSeconds = 60,
                    estimatedMinutes = 6,
                    met = 2.8,
                    breathingCue = "زفير أثناء مدّ الساق ببطء، وشهيق عند إرجاعها.",
                    instructions = listOf(
                        "استلقِ على جهاز البيلاتس المنزلي وثبّت الحوض تماماً.",
                        "مع الزفير وتفعيل الكور، ازلق كعب القدم اليمنى للأمام حتى شبه استقامة.",
                        "أعد القدم ببطء وبدّل للساق اليسرى مع الحفاظ على ثبات أسفل الظهر."
                    ),
                    diastasisSafetyNote = "إذا تقوّس أسفل الظهر، قلّل مدى فرد الساق حتى يكتسب الكور قوة أكبر."
                ),
                PilatesExercise(
                    id = "c1_e4",
                    title = "سقوط الركبة الجانبي المتحكم به (Knee Fallouts)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 تكرارات لكل جانب",
                    timerSeconds = 50,
                    estimatedMinutes = 5,
                    met = 2.6,
                    breathingCue = "زفير عند فتح الركبة للجانب ببطء وسحبها مجدداً للمركز.",
                    instructions = listOf(
                        "من وضعية الاستلقاء والركبتين مثنيتين، ثبّت الجانب الأيسر من الحوض تماماً.",
                        "افتح الركبة اليمنى للجانب ببطء بمقدار 30–40 درجة فقط دون أن يميل الحوض.",
                        "أعدها للمنتصف بتحكم كامل ثم بدّل للركبة الأخرى."
                    ),
                    diastasisSafetyNote = "يقوّي العضلات المائلة العميقة ويُغلق الفجوة البطنية بأمان تام."
                ),
                PilatesExercise(
                    id = "c1_e5",
                    title = "مشي تنشيطي بوضعية مستقيمة على جهاز المشي",
                    equipment = HomeEquipment.TREADMILL,
                    setsAndReps = "جلسة واحدة × 15 دقيقة (سرعة 4–5 كم/س)",
                    timerSeconds = 60,
                    estimatedMinutes = 15,
                    met = 3.5,
                    breathingCue = "تنفس منتظم مع إبقاء الصدر مفتوحاً وسحب البطن بلطف 20% طوال المشي.",
                    instructions = listOf(
                        "اضبط جهاز المشي على سرعة مريحة بدون ميل مرتفع (0–1%).",
                        "امشِ بخطوات متزنة مع إرخاء الكتفين وعدم الإمساك بالمقابض إلا للتوازن.",
                        "حافظ على استقامة الرقبة والحوض لتنشيط الدورة الدموية وحرق السعرات بأمان."
                    ),
                    diastasisSafetyNote = "تجنّب الجري السريع في الأسبوعين الأولين حتى يستقر قاع الحوض والكور."
                )
            )
        ),
        PilatesCourse(
            id = "course_2_stability",
            levelNumber = 2,
            title = "تقوية الكور العميق وثبات الحوض",
            weeksRange = "الأسبوع 3 – 4",
            subtitle = "بناء تحمّل العضلات العميقة باستخدام جهاز البيلاتس المنزلي والدراجة الهوائية",
            focusGoal = "ثبات الجذع ضد الحركة + رفع حرق السعرات دون ضغط على البطن",
            exercises = listOf(
                PilatesExercise(
                    id = "c2_e1",
                    title = "تمرين الجسر الألوي مع شد الكور (Glute Bridge)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 12 تكرار",
                    timerSeconds = 50,
                    estimatedMinutes = 6,
                    met = 3.5,
                    breathingCue = "زفير وشد الكور قبل رفع الحوض، وشهيق عند النزول الفقرة تلو الأخرى.",
                    instructions = listOf(
                        "استلقِ على جهاز البيلاتس مع ثني الركبتين والقدمين قريبتين من المؤخرة.",
                        "فعّل الكور العميق ثم ارفع الحوض تدريجياً حتى يشكل الجسم خطاً مستقيماً من الكتف للركبة.",
                        "اثبت ثانيتين في الأعلى مع شد الأرداف ثم انزل ببطء شديد."
                    ),
                    diastasisSafetyNote = "ممتاز لدعم أسفل الظهر وتخفيف الحمل عن جدار البطن الأمامي."
                ),
                PilatesExercise(
                    id = "c2_e2",
                    title = "الحشرة الميتة المعدّلة (Modified Dead Bug)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 8 تكرارات لكل جانب",
                    timerSeconds = 60,
                    estimatedMinutes = 6,
                    met = 3.8,
                    breathingCue = "زفير طويل عند إنزال الكعب للأرض مع إبقاء البطن مسطحاً.",
                    instructions = listOf(
                        "ارفع ساقاً واحدة فقط بزاوية 90 درجة (أو الساقين بالتناوب) والذراعان للأعلى.",
                        "مع الزفير، المس الأرض بكعب قدم واحدة ببطء مع مدّ الذراع المعاكسة للخلف.",
                        "أعدهما للمنتصف وبدّل الجانب دون السماح لأسفل الظهر بالارتفاع عن السطح."
                    ),
                    diastasisSafetyNote = "راقب بطنك بعينيك؛ عند أي بروز توقف وعدّل التمرين بقدم واحدة على الأرض."
                ),
                PilatesExercise(
                    id = "c2_e3",
                    title = "تمرين الطائر والكلب (Bird-Dog)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 تكرارات لكل جانب",
                    timerSeconds = 60,
                    estimatedMinutes = 6,
                    met = 3.5,
                    breathingCue = "زفير عند مدّ الذراع والساق المعاكسة مع سحب السرة للأعلى.",
                    instructions = listOf(
                        "ارتكز على اليدين والركبتين بظهر مستقيم تماماً.",
                        "مدّ الذراع اليمنى للأمام والساق اليسرى للخلف ببطء مع إبقاء الحوض موازياً للأرض.",
                        "اثبت ثانيتين ثم عُد بهدوء وبدّل الجانب."
                    ),
                    diastasisSafetyNote = "يبني قوة محيط الخصر والظهر دون أي ضغط هابط على الانفصال."
                ),
                PilatesExercise(
                    id = "c2_e4",
                    title = "سحب الحبال / الانزلاق المتحكم على جهاز البيلاتس المنزلي",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 12 تكرار",
                    timerSeconds = 50,
                    estimatedMinutes = 7,
                    met = 4.0,
                    breathingCue = "زفير عند السحب للخلف مع ضم لوحي الكتف وشد البطن.",
                    instructions = listOf(
                        "اجلس بظهر مستقيم على جهاز البيلاتس المنزلي وأمسك أحزمة أو مقابض المقاومة.",
                        "اسحب المقابض ببطء نحو جانبي الخصر مع إبقاء القفص الصدري فوق الحوض.",
                        "عُد ببطء ومقاومة للوضع الابتدائي دون انحناء الظهر."
                    ),
                    diastasisSafetyNote = "يربط عضلات الظهر العليا بالكور لتحسين القوام وتقليل بروز البطن."
                ),
                PilatesExercise(
                    id = "c2_e5",
                    title = "تمرين الدراجة الهوائية الثابتة بثبات الجذع",
                    equipment = HomeEquipment.BIKE,
                    setsAndReps = "جلسة واحدة × 20 دقيقة (مقاومة خفيفة–متوسطة)",
                    timerSeconds = 60,
                    estimatedMinutes = 20,
                    met = 5.5,
                    breathingCue = "تجنّب التحدّب للأمام؛ اجلس باستقامة وتنفس بسلاسة عبر الأضلاع.",
                    instructions = listOf(
                        "اضبط ارتفاع مقعد الدراجة بحيث تكون الركبة مثنية قليلاً في أسفل الدورة.",
                        "ابدأ بـ 3 دقائق إحماء، ثم 14 دقيقة بوتيرة متوسطة ثابتة، و3 دقائق تهدئة.",
                        "حافظ على شد لطيف في الكور دون الشد الزائد على المقود."
                    ),
                    diastasisSafetyNote = "الدراجة الهوائية مثالية لحرق السعرات بدون أي صدمات على قاع الحوض."
                )
            )
        ),
        PilatesCourse(
            id = "course_3_weights",
            levelNumber = 3,
            title = "دمج الأثقال وجهاز البيلاتس لشد البطن",
            weeksRange = "الأسبوع 5 – 6",
            subtitle = "إضافة مقاومة الأثقال المتدرجة لبناء عضل صافي وتسريع إغلاق الانفصال",
            focusGoal = "مقاومة ضد الدوران + نحت الخصر + مشي متقطع لحرق الدهون",
            exercises = listOf(
                PilatesExercise(
                    id = "c3_e1",
                    title = "ضغط الصدر بالأثقال مع تنفس البيلاتس (Dumbbell Floor Press)",
                    equipment = HomeEquipment.DUMBBELLS,
                    setsAndReps = "3 جولات × 12 تكرار (وزن خفيف–متوسط)",
                    timerSeconds = 50,
                    estimatedMinutes = 7,
                    met = 4.5,
                    breathingCue = "زفير مع شد الكور العميق عند دفع الأثقال للأعلى، وشهيق عند النزول.",
                    instructions = listOf(
                        "استلقِ على جهاز البيلاتس مع ثني الركبتين وإمساك دمبل مناسب بكل يد.",
                        "فعّل عضلة البطن المستعرضة أولاً، ثم ادفع الأثقال للأعلى بثبات.",
                        "أنزل المرفقين ببطء حتى يلامسا السطح دون تقوّس أسفل الظهر."
                    ),
                    diastasisSafetyNote = "لا تكتم النفس أبداً أثناء دفع الأثقال؛ الزفير يحمي خط المنتصف."
                ),
                PilatesExercise(
                    id = "c3_e2",
                    title = "تمرين بالوف ضد الدوران (Pallof Anti-Rotation Press)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 تكرارات لكل جانب",
                    timerSeconds = 45,
                    estimatedMinutes = 6,
                    met = 4.2,
                    breathingCue = "زفير عند دفع المقبض أو الوزن للأمام ومقاومة التفاف الجذع.",
                    instructions = listOf(
                        "قف أو اجثُ جانبياً بجانب حبل المقاومة في جهاز البيلاتس (أو أمسك دمبل أمام الصدر).",
                        "ادفع يديك للأمام باستقامة كاملة واثبت 3 ثوانٍ مع منع جذعك من الدوران.",
                        "أعد اليدين للصدر وكرّر للجانبين."
                    ),
                    diastasisSafetyNote = "أحد أقوى التمارين العلمية الآمنة لعلاج الانفصال العضلي وشد الخصر."
                ),
                PilatesExercise(
                    id = "c3_e3",
                    title = "السكوات المتحكم به مع دمبل وتفعيل الكور (Goblet Squat)",
                    equipment = HomeEquipment.DUMBBELLS,
                    setsAndReps = "3 جولات × 12 تكرار",
                    timerSeconds = 60,
                    estimatedMinutes = 7,
                    met = 5.2,
                    breathingCue = "شهيق أثناء النزول، وزفير قوي مع شد البطن وقاع الحوض أثناء الصعود.",
                    instructions = listOf(
                        "أمسك دمبل واحداً عمودياً أمام صدرك والقدمان أوسع قليلاً من الكتفين.",
                        "انزل بالحوض للخلف وكأنك تجلس على كرسي مع إبقاء الصدر مرفوعاً.",
                        "ادفع الأرض بالكعبين واصعد مع زفير منتظم وشد الكور."
                    ),
                    diastasisSafetyNote = "ابدأ بوزن خفيف وتأكّد من عدم وجود أي ضغط لأسفل الحوض."
                ),
                PilatesExercise(
                    id = "c3_e4",
                    title = "البلانك المائل الآمن على مسند مرتفع (Incline Plank)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 25–30 ثانية",
                    timerSeconds = 30,
                    estimatedMinutes = 5,
                    met = 4.0,
                    breathingCue = "تنفس بطيء مستمر مع شد السرة للداخل طوال مدة الثبات.",
                    instructions = listOf(
                        "ضع يديك على سطح مرتفع وثابت (مسند جهاز البيلاتس أو كرسي ثابت).",
                        "ارجع بالقدمين للخلف حتى يصبح جسمك مائلاً بخط مستقيم واحد.",
                        "اثبت مع توزيع الجهد على كامل الكور دون هبوط أسفل الظهر."
                    ),
                    diastasisSafetyNote = "الزاوية المائلة تقلّل الضغط على الانفصال بنسبة كبيرة مقارنة بالبلانك الأرضي."
                ),
                PilatesExercise(
                    id = "c3_e5",
                    title = "مشي متقطع لحرق الدهون على جهاز المشي",
                    equipment = HomeEquipment.TREADMILL,
                    setsAndReps = "20 دقيقة (2 دقيقة متوسط + 1 دقيقة سريع × 6)",
                    timerSeconds = 60,
                    estimatedMinutes = 20,
                    met = 5.2,
                    breathingCue = "استخدم الزفير العميق للحفاظ على استقامة الجذع في الدقائق السريعة.",
                    instructions = listOf(
                        "ابدأ بـ 2 دقيقة إحماء على سرعة 4.5 كم/س.",
                        "ناوِب بين دقيقتين مشي متوسط ودقيقة مشي سريع (5.8–6.5 كم/س) بميل 2–3%.",
                        "اختم بدقيقتين تهدئة وتنفس عميق."
                    ),
                    diastasisSafetyNote = "يرفع حرق السعرات لتقليل الدهون المحيطة بالبطن وإبراز نتائج البيلاتس."
                )
            )
        ),
        PilatesCourse(
            id = "course_4_sculpt",
            levelNumber = 4,
            title = "الكور المتقدم والنحت وحرق السعرات الشامل",
            weeksRange = "الأسبوع 7 – 8+",
            subtitle = "تحدّي متكامل يجمع البيلاتس والأثقال وجهاز المشي والدراجة لكور مشدود بالكامل",
            focusGoal = "قوة كور متقدمة + حرق عالٍ + الحفاظ الدائم على إغلاق الانفصال",
            exercises = listOf(
                PilatesExercise(
                    id = "c4_e1",
                    title = "تمرين المئة المعدّل (Modified Pilates Hundred)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "5 مجموعات × 20 نبضة ذراع (المجموع 100)",
                    timerSeconds = 60,
                    estimatedMinutes = 6,
                    met = 4.5,
                    breathingCue = "شهيق لـ 5 نبضات ذراع وزفير لـ 5 نبضات مع بقاء البطن مسطحاً تماماً.",
                    instructions = listOf(
                        "استلقِ على جهاز البيلاتس مع إبقاء الرأس على السطح (أو مرفوعاً برفق إن لم يظهر أي تقبّب).",
                        "ارفع الساقين بزاوية 90 درجة (Tabletop) ومدّ الذراعين بجانب الجسم.",
                        "حرّك الذراعين صعوداً وهبوطاً بنبضات صغيرة سريعة مع تنفس إيقاعي ثابت."
                    ),
                    diastasisSafetyNote = "إن شعرتَ بجهد في الرقبة أو بروز بالبطن، أبقِ الرأس والكتفين على السطح."
                ),
                PilatesExercise(
                    id = "c4_e2",
                    title = "البلانك الجانبي المعدّل على الركبة مع دمبل خفيف",
                    equipment = HomeEquipment.DUMBBELLS,
                    setsAndReps = "3 جولات × 30 ثانية لكل جانب",
                    timerSeconds = 30,
                    estimatedMinutes = 6,
                    met = 4.6,
                    breathingCue = "تنفس منتظم مع رفع الخصر للأعلى بعيداً عن الأرض.",
                    instructions = listOf(
                        "ارتكز على الساعد والركبة السفلية مع استقامة الساق العلوية.",
                        "ارفع الحوض عن السطح وأمسك دمبل خفيفاً باليد العلوية ممدودة للأعلى.",
                        "اثبت 30 ثانية لكل جانب لنحت العضلات المائلة الجانبية."
                    ),
                    diastasisSafetyNote = "البلانك الجانبي من أكثر التمارين أماناً وفعالية لشد محيط الخصر."
                ),
                PilatesExercise(
                    id = "c4_e3",
                    title = "تجديف الظهر بالدمبل مع تثبيت الكور (Dumbbell Row)",
                    equipment = HomeEquipment.DUMBBELLS,
                    setsAndReps = "3 جولات × 12 تكرار (وزن متوسط)",
                    timerSeconds = 50,
                    estimatedMinutes = 7,
                    met = 5.0,
                    breathingCue = "زفير وشد السرة للداخل مع كل سحبة للدمبل نحو الخصر.",
                    instructions = listOf(
                        "اثنِ الركبتين قليلاً وأمل الجذع للأمام بظهر مستقيم تماماً وأمسك الدمبلز.",
                        "اسحب المرفقين للخلف بجانب الجسم واضغط عضلات الظهر لثانية.",
                        "أنزل الأوزان ببطء مع إبقاء البطن مشدوداً لحماية الفقرات القطنية."
                    ),
                    diastasisSafetyNote = "تقوية الظهر تحسّن استقامة الجسم وتخفف الضغط الأمامي على جدار البطن."
                ),
                PilatesExercise(
                    id = "c4_e4",
                    title = "تمديد الساق الواحدة على جهاز البيلاتس (Single-Leg Stretch)",
                    equipment = HomeEquipment.PILATES_BOARD,
                    setsAndReps = "3 جولات × 10 تكرارات لكل ساق",
                    timerSeconds = 50,
                    estimatedMinutes = 6,
                    met = 4.4,
                    breathingCue = "زفير عند مدّ الساق بزاوية عالية (60 درجة) للأمان الأقصى.",
                    instructions = listOf(
                        "استلقِ على جهاز البيلاتس وارفع الساقين بزاوية 90 درجة مع بقاء الرأس مستريحاً.",
                        "مدّ ساقاً واحدة للأعلى بزاوية 60 درجة مع سحب الركبة الأخرى برفق نحو الصدر.",
                        "بدّل بين الساقين بسلاسة وتحكم دون أي اهتزاز في الحوض."
                    ),
                    diastasisSafetyNote = "كلما كانت زاوية مدّ الساق أعلى كان التمرين أكثر أماناً للانفصال العضلي."
                ),
                PilatesExercise(
                    id = "c4_e5",
                    title = "حرق مزدوج: الدراجة الهوائية + جهاز المشي",
                    equipment = HomeEquipment.BIKE,
                    setsAndReps = "15 دقيقة دراجة هوائية + 15 دقيقة مشي سريع",
                    timerSeconds = 60,
                    estimatedMinutes = 30,
                    met = 6.2,
                    breathingCue = "تنفس منتظم ومستمر؛ لا تكتم النفس عند رفع المقاومة.",
                    instructions = listOf(
                        "ابدأ بـ 15 دقيقة على الدراجة الهوائية بمقاومة متوسطة مع دقيقة سريعة كل 4 دقائق.",
                        "انتقل مباشرة إلى 15 دقيقة مشي سريع على جهاز المشي بميل خفيف 2–4%.",
                        "اختم بـ 3 دقائق إطالة هادئة وتنفس حجابي عميق."
                    ),
                    diastasisSafetyNote = "جلسة حرق عالية الكفاءة تحافظ على سلامة الكور والمفاصل وتسرّع نزول الوزن."
                )
            )
        )
    )
}
