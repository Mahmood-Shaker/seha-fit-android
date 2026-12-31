package com.sehafit.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class Gender(val arabicLabel: String) {
    MALE("ذكر"),
    FEMALE("أنثى")
}

@Serializable
enum class ActivityLevel(val arabicLabel: String, val multiplier: Double) {
    SEDENTARY("خامل (عمل مكتبي)", 1.2),
    LIGHT("نشاط خفيف (1–3 أيام)", 1.375),
    MODERATE("نشاط متوسط (3–5 أيام)", 1.55),
    ACTIVE("نشاط عالٍ (6–7 أيام)", 1.725)
}

@Serializable
enum class FitnessGoal(val arabicLabel: String, val calorieDelta: Int) {
    LOSE_STEADY("خسارة وزن (-500 سعرة)", -500),
    LOSE_MILD("خسارة تدريجية (-300 سعرة)", -300),
    MAINTAIN("تثبيت الوزن والرشاقة", 0),
    GAIN_MUSCLE("بناء عضلات (+300 سعرة)", 300)
}

@Serializable
data class UserProfile(
    val name: String = "المستخدم",
    val gender: Gender = Gender.MALE,
    val age: Int = 28,
    val heightCm: Int = 175,
    val weightKg: Double = 78.0,
    val targetWeightKg: Double = 72.0,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val goal: FitnessGoal = FitnessGoal.LOSE_STEADY,
    val dailyWaterGoalMl: Int = 2500,
    val dailyStepsGoal: Int = 10000
)

@Serializable
enum class MealSlot(val arabicLabel: String, val defaultTime: String) {
    BREAKFAST("الإفطار", "08:00 ص"),
    LUNCH("الغداء", "02:00 م"),
    SNACK("وجبة خفيفة", "05:30 م"),
    DINNER("العشاء", "08:30 م")
}

@Serializable
data class MealItem(
    val id: String,
    val slot: MealSlot,
    val name: String,
    val alternativeName: String,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val isCompleted: Boolean = false
)

@Serializable
data class DayMealPlan(
    val dayIndex: Int,
    val dayName: String,
    val meals: List<MealItem>
)

@Serializable
data class ActivityOption(
    val id: String,
    val name: String,
    val met: Double,
    val guideTip: String
)

@Serializable
data class WorkoutLog(
    val id: String,
    val activityName: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val met: Double
)

@Serializable
data class WeightEntry(
    val id: String,
    val label: String,
    val weightKg: Double
)

@Serializable
data class SehaFitState(
    val profile: UserProfile = UserProfile(),
    val weeklyPlan: List<DayMealPlan> = emptyList(),
    val selectedDayIndex: Int = 0,
    val waterMl: Int = 1250,
    val steps: Int = 5400,
    val workouts: List<WorkoutLog> = emptyList(),
    val weightHistory: List<WeightEntry> = emptyList()
)

data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val dailyCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val bmi: Double,
    val bmiCategory: String
)
