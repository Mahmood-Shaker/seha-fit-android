package com.sehafit.app.data

import com.sehafit.app.domain.NutritionCalculator
import com.sehafit.app.model.ActivityOption
import com.sehafit.app.model.MealItem
import com.sehafit.app.model.MealSlot
import com.sehafit.app.model.SehaFitState
import com.sehafit.app.model.UserProfile
import com.sehafit.app.model.WeightEntry
import com.sehafit.app.model.WorkoutLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class SehaFitRepository(
    private val storage: SehaFitStorage
) {
    private val _state = MutableStateFlow(loadOrCreateDefaultState())
    val state: StateFlow<SehaFitState> = _state.asStateFlow()

    private fun loadOrCreateDefaultState(): SehaFitState {
        val saved = storage.load()
        if (saved != null && saved.weeklyPlan.isNotEmpty()) {
            return saved
        }
        val defaultProfile = UserProfile()
        val targets = NutritionCalculator.calculateTargets(defaultProfile)
        val initialPlan = NutritionCalculator.generateWeeklyPlan(targets.dailyCalories)
        val defaultState = SehaFitState(
            profile = defaultProfile,
            weeklyPlan = initialPlan,
            selectedDayIndex = 0,
            waterMl = 1250,
            steps = 5400,
            workouts = listOf(
                WorkoutLog(
                    id = "w_init_1",
                    activityName = "المشي السريع",
                    durationMinutes = 30,
                    caloriesBurned = NutritionCalculator.calculateBurnedCalories(3.8, defaultProfile.weightKg, 30),
                    met = 3.8
                )
            ),
            weightHistory = listOf(
                WeightEntry("wt_1", "قبل 3 أسابيع", 79.8),
                WeightEntry("wt_2", "قبل أسبوعين", 79.2),
                WeightEntry("wt_3", "الأسبوع الماضي", 78.6),
                WeightEntry("wt_4", "اليوم", defaultProfile.weightKg)
            )
        )
        storage.save(defaultState)
        return defaultState
    }

    private fun mutate(transform: (SehaFitState) -> SehaFitState) {
        _state.update { current ->
            val updated = transform(current)
            storage.save(updated)
            updated
        }
    }

    fun selectDay(dayIndex: Int) {
        mutate { current ->
            val safeIndex = dayIndex.coerceIn(0, (current.weeklyPlan.size - 1).coerceAtLeast(0))
            current.copy(selectedDayIndex = safeIndex)
        }
    }

    fun toggleMealCompleted(dayIndex: Int, mealId: String) {
        mutate { current ->
            val updatedPlan = current.weeklyPlan.map { day ->
                if (day.dayIndex != dayIndex) day
                else day.copy(
                    meals = day.meals.map { meal ->
                        if (meal.id == mealId) meal.copy(isCompleted = !meal.isCompleted) else meal
                    }
                )
            }
            current.copy(weeklyPlan = updatedPlan)
        }
    }

    fun swapMealAlternative(dayIndex: Int, mealId: String) {
        mutate { current ->
            val updatedPlan = current.weeklyPlan.map { day ->
                if (day.dayIndex != dayIndex) day
                else day.copy(
                    meals = day.meals.map { meal ->
                        if (meal.id == mealId && meal.alternativeName.isNotBlank()) {
                            meal.copy(
                                name = meal.alternativeName,
                                alternativeName = meal.name
                            )
                        } else meal
                    }
                )
            }
            current.copy(weeklyPlan = updatedPlan)
        }
    }

    fun addCustomMeal(
        dayIndex: Int,
        slot: MealSlot,
        name: String,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || calories <= 0) return
        mutate { current ->
            val newMeal = MealItem(
                id = "custom_${UUID.randomUUID()}",
                slot = slot,
                name = cleanName,
                alternativeName = "",
                calories = calories.coerceAtLeast(1),
                proteinGrams = protein.coerceAtLeast(0),
                carbsGrams = carbs.coerceAtLeast(0),
                fatGrams = fat.coerceAtLeast(0),
                isCompleted = true
            )
            val updatedPlan = current.weeklyPlan.map { day ->
                if (day.dayIndex != dayIndex) day
                else day.copy(meals = day.meals + newMeal)
            }
            current.copy(weeklyPlan = updatedPlan)
        }
    }

    fun deleteMeal(dayIndex: Int, mealId: String) {
        mutate { current ->
            val updatedPlan = current.weeklyPlan.map { day ->
                if (day.dayIndex != dayIndex) day
                else day.copy(meals = day.meals.filterNot { it.id == mealId })
            }
            current.copy(weeklyPlan = updatedPlan)
        }
    }

    fun addWater(amountMl: Int) {
        mutate { current ->
            current.copy(waterMl = (current.waterMl + amountMl).coerceIn(0, 6000))
        }
    }

    fun addSteps(deltaSteps: Int) {
        mutate { current ->
            current.copy(steps = (current.steps + deltaSteps).coerceIn(0, 100000))
        }
    }

    fun logWorkout(activity: ActivityOption, durationMinutes: Int) {
        val safeMins = durationMinutes.coerceIn(5, 300)
        mutate { current ->
            val burned = NutritionCalculator.calculateBurnedCalories(
                met = activity.met,
                weightKg = current.profile.weightKg,
                durationMinutes = safeMins
            )
            val log = WorkoutLog(
                id = "w_${UUID.randomUUID()}",
                activityName = activity.name,
                durationMinutes = safeMins,
                caloriesBurned = burned,
                met = activity.met
            )
            current.copy(workouts = listOf(log) + current.workouts)
        }
    }

    fun deleteWorkout(workoutId: String) {
        mutate { current ->
            current.copy(workouts = current.workouts.filterNot { it.id == workoutId })
        }
    }

    fun updateProfile(profile: UserProfile, regenerateMeals: Boolean) {
        mutate { current ->
            val targets = NutritionCalculator.calculateTargets(profile)
            val newPlan = if (regenerateMeals) {
                NutritionCalculator.generateWeeklyPlan(targets.dailyCalories)
            } else {
                current.weeklyPlan
            }
            val updatedHistory = if (current.weightHistory.lastOrNull()?.weightKg != profile.weightKg) {
                (current.weightHistory + WeightEntry("wt_${UUID.randomUUID()}", "تحديث", profile.weightKg)).takeLast(8)
            } else {
                current.weightHistory
            }
            current.copy(
                profile = profile,
                weeklyPlan = newPlan,
                weightHistory = updatedHistory
            )
        }
    }

    fun logWeight(weightKg: Double, label: String = "اليوم") {
        val safeWeight = weightKg.coerceIn(30.0, 250.0)
        mutate { current ->
            val entry = WeightEntry(
                id = "wt_${UUID.randomUUID()}",
                label = label,
                weightKg = safeWeight
            )
            current.copy(
                profile = current.profile.copy(weightKg = safeWeight),
                weightHistory = (current.weightHistory + entry).takeLast(8)
            )
        }
    }

    fun updateGeminiApiKey(apiKey: String) {
        mutate { current ->
            current.copy(geminiApiKey = apiKey.trim())
        }
    }

    fun updateThemePreset(preset: com.sehafit.app.model.AppThemePreset) {
        mutate { current ->
            current.copy(themePreset = preset)
        }
    }

    fun updateAppearanceMode(mode: com.sehafit.app.model.ThemeAppearanceMode) {
        mutate { current ->
            current.copy(appearanceMode = mode)
        }
    }

    fun resetTodayCounters() {
        mutate { current ->
            val resetPlan = current.weeklyPlan.map { day ->
                if (day.dayIndex != current.selectedDayIndex) day
                else day.copy(meals = day.meals.map { it.copy(isCompleted = false) })
            }
            current.copy(
                weeklyPlan = resetPlan,
                waterMl = 0,
                steps = 0,
                workouts = emptyList()
            )
        }
    }
}
