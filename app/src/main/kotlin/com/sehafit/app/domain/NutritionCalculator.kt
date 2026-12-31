package com.sehafit.app.domain

import com.sehafit.app.model.ActivityOption
import com.sehafit.app.model.DayMealPlan
import com.sehafit.app.model.Gender
import com.sehafit.app.model.MealItem
import com.sehafit.app.model.MealSlot
import com.sehafit.app.model.NutritionTargets
import com.sehafit.app.model.UserProfile
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

object NutritionCalculator {

    private val weekDays = listOf(
        "السبت",
        "الأحد",
        "الاثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة"
    )

    fun calculateTargets(profile: UserProfile): NutritionTargets {
        val safeAge = profile.age.coerceIn(14, 95)
        val safeHeight = profile.heightCm.coerceIn(120, 230)
        val safeWeight = profile.weightKg.coerceIn(30.0, 250.0)

        val genderOffset = if (profile.gender == Gender.MALE) 5.0 else -161.0
        val bmr = (10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge + genderOffset).roundToInt()
        val tdee = (bmr * profile.activityLevel.multiplier).roundToInt()
        val dailyCalories = max(1200, tdee + profile.goal.calorieDelta)

        // Balanced macro ratio: 30% protein, 40% carbs, 30% healthy fats
        val proteinGrams = ((dailyCalories * 0.30) / 4.0).roundToInt()
        val carbsGrams = ((dailyCalories * 0.40) / 4.0).roundToInt()
        val fatGrams = ((dailyCalories * 0.30) / 9.0).roundToInt()

        val heightMeters = safeHeight / 100.0
        val bmi = ((safeWeight / heightMeters.pow(2)) * 10.0).roundToInt() / 10.0
        val bmiCategory = when {
            bmi < 18.5 -> "نحافة"
            bmi < 25.0 -> "وزن مثالي"
            bmi < 30.0 -> "زيادة وزن"
            else -> "سمنة"
        }

        return NutritionTargets(
            bmr = bmr,
            tdee = tdee,
            dailyCalories = dailyCalories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            bmi = bmi,
            bmiCategory = bmiCategory
        )
    }

    fun calculateBurnedCalories(met: Double, weightKg: Double, durationMinutes: Int): Int {
        if (met <= 0.0 || weightKg <= 0.0 || durationMinutes <= 0) return 0
        return (met * weightKg * (durationMinutes / 60.0)).roundToInt()
    }

    fun estimateStepsCalories(steps: Int, weightKg: Double): Int {
        if (steps <= 0 || weightKg <= 0.0) return 0
        return (steps * 0.04 * (weightKg / 70.0)).roundToInt()
    }

    fun defaultActivityOptions(): List<ActivityOption> = listOf(
        ActivityOption(
            id = "brisk_walk",
            name = "المشي السريع",
            met = 3.8,
            guideTip = "مناسب يومياً لحرق الدهون دون إجهاد المفاصل — استهدف 30–45 دقيقة."
        ),
        ActivityOption(
            id = "jogging",
            name = "الجري المتوسط",
            met = 8.5,
            guideTip = "يرفع اللياقة القلبية ويحرق سعرات عالية بسرعة — ابدأ بإحماء 5 دقائق."
        ),
        ActivityOption(
            id = "cycling",
            name = "ركوب الدراجة",
            met = 6.8,
            guideTip = "ممتاز لتقوية الساقين وحرق السعرات بضغط منخفض على الركبتين."
        ),
        ActivityOption(
            id = "strength",
            name = "تمارين المقاومة والحديد",
            met = 5.0,
            guideTip = "يحافظ على الكتلة العضلية ويرفع معدل الحرق الأساسي طوال اليوم."
        ),
        ActivityOption(
            id = "hiit",
            name = "تمارين HIIT عالية الشدة",
            met = 9.0,
            guideTip = "فترات قصيرة مكثفة (30 ثانية عمل / 30 راحة) لأعلى حرق في 20 دقيقة."
        ),
        ActivityOption(
            id = "jump_rope",
            name = "نط الحبل",
            met = 10.0,
            guideTip = "10 دقائق من نط الحبل تعادل قرابة 25 دقيقة من المشي السريع."
        ),
        ActivityOption(
            id = "swimming",
            name = "السباحة",
            met = 7.0,
            guideTip = "تمرين شامل لكامل عضلات الجسم ويحسن التنفس والمرونة."
        ),
        ActivityOption(
            id = "yoga",
            name = "اليوغا والتمدد",
            met = 2.8,
            guideTip = "مثالي لأيام الاستشفاء وتقليل التوتر وتحسين جودة النوم."
        )
    )

    fun generateWeeklyPlan(targetCalories: Int): List<DayMealPlan> {
        val baseTotal = 1800.0
        val scale = (targetCalories / baseTotal).coerceIn(0.68, 1.8)

        fun scaledMeal(
            id: String,
            slot: MealSlot,
            name: String,
            alt: String,
            baseCal: Int,
            baseP: Int,
            baseC: Int,
            baseF: Int
        ): MealItem = MealItem(
            id = id,
            slot = slot,
            name = name,
            alternativeName = alt,
            calories = (baseCal * scale).roundToInt(),
            proteinGrams = (baseP * scale).roundToInt(),
            carbsGrams = (baseC * scale).roundToInt(),
            fatGrams = (baseF * scale).roundToInt(),
            isCompleted = false
        )

        val templates = listOf(
            listOf(
                Triple("شوفان بالحليب مع تمر وبذور شيا", "3 بيضات مسلوقة مع خبز شوفان وطماطم", intArrayOf(450, 26, 56, 13)),
                Triple("صدر دجاج مشوي مع أرز بني وسلطة خضراء", "فيليه سمك مشوي مع بطاطا حلوة وسلطة", intArrayOf(630, 54, 58, 18)),
                Triple("زبادي يوناني مع حفنة لوز نيء", "تفاحة خضراء مع ملعقة زبدة فول سوداني", intArrayOf(270, 18, 22, 12)),
                Triple("سلطة تونة بالخضار وملعقة زيت زيتون", "جبن قريش مع خيار وطماطم وزعتر", intArrayOf(450, 40, 24, 20))
            ),
            listOf(
                Triple("عجة بيض بالسبانخ مع توست أسمر", "شوفان بالتمر وبذور الشيا", intArrayOf(440, 28, 42, 16)),
                Triple("سمك سلمون مشوي مع كينوا وخضار سوتيه", "صدر دجاج مشوي مع برغل وسلطة", intArrayOf(640, 50, 54, 22)),
                Triple("سموذي توت وزبادي قليل الدسم", "حفنة جوز مع ثمرة برتقال", intArrayOf(260, 16, 30, 8)),
                Triple("شوربة عدس خفيفة مع سلطة جرجير", "دجاج مقطع مع سلطة فتوش بدون خبز مقلي", intArrayOf(460, 30, 56, 12))
            ),
            listOf(
                Triple("لبنة قليلة الدسم مع زعتر وخضار وخبز نخالة", "بيضتان مسلوقتان مع أفوكادو وتوست", intArrayOf(430, 24, 46, 16)),
                Triple("كفتة لحم قليلة الدهن مشوية مع تبولة وبرغل", "دجاج بالكاري الخفيف مع أرز بسمتي", intArrayOf(640, 50, 56, 20)),
                Triple("حفنة مكسرات نيئة مع ثمرة كيوي", "كوب ترمس مسلوق بالكمون والليمون", intArrayOf(270, 12, 26, 14)),
                Triple("شرائح دجاج مشوي مع سلطة خضراء", "سلطة تونة بالليمون والذرة", intArrayOf(460, 42, 26, 18))
            )
        )

        val slots = listOf(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.SNACK, MealSlot.DINNER)

        return weekDays.mapIndexed { dayIndex, dayName ->
            val template = templates[dayIndex % templates.size]
            val meals = template.mapIndexed { mealIdx, (name, alt, macros) ->
                scaledMeal(
                    id = "d${dayIndex}_m$mealIdx",
                    slot = slots[mealIdx],
                    name = name,
                    alt = alt,
                    baseCal = macros[0],
                    baseP = macros[1],
                    baseC = macros[2],
                    baseF = macros[3]
                )
            }
            DayMealPlan(dayIndex = dayIndex, dayName = dayName, meals = meals)
        }
    }
}
