package com.sehafit.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sehafit.app.data.FileSehaFitStorage
import com.sehafit.app.data.SehaFitRepository
import com.sehafit.app.domain.NutritionCalculator
import com.sehafit.app.model.ActivityOption
import com.sehafit.app.model.DayMealPlan
import com.sehafit.app.model.MealSlot
import com.sehafit.app.model.NutritionTargets
import com.sehafit.app.model.SehaFitState
import com.sehafit.app.model.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File

data class SehaFitUiState(
    val state: SehaFitState,
    val targets: NutritionTargets,
    val activeDayPlan: DayMealPlan?,
    val eatenCalories: Int,
    val eatenProtein: Int,
    val eatenCarbs: Int,
    val eatenFat: Int,
    val workoutCaloriesBurned: Int,
    val stepsCaloriesBurned: Int,
    val totalBurnedCalories: Int,
    val netCalories: Int,
    val remainingCalories: Int,
    val activityOptions: List<ActivityOption>
)

class SehaFitViewModel(
    private val repository: SehaFitRepository
) : ViewModel() {

    private val activityOptions = NutritionCalculator.defaultActivityOptions()

    val uiState: StateFlow<SehaFitUiState> = repository.state
        .map { current -> buildUiState(current) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = buildUiState(repository.state.value)
        )

    private fun buildUiState(current: SehaFitState): SehaFitUiState {
        val targets = NutritionCalculator.calculateTargets(current.profile)
        val activeDay = current.weeklyPlan.getOrNull(current.selectedDayIndex)
            ?: current.weeklyPlan.firstOrNull()
        val completedMeals = activeDay?.meals?.filter { it.isCompleted }.orEmpty()

        val eatenCalories = completedMeals.sumOf { it.calories }
        val eatenProtein = completedMeals.sumOf { it.proteinGrams }
        val eatenCarbs = completedMeals.sumOf { it.carbsGrams }
        val eatenFat = completedMeals.sumOf { it.fatGrams }

        val workoutBurned = current.workouts.sumOf { it.caloriesBurned }
        val stepsBurned = NutritionCalculator.estimateStepsCalories(current.steps, current.profile.weightKg)
        val totalBurned = workoutBurned + stepsBurned
        val net = (eatenCalories - totalBurned).coerceAtLeast(0)
        val remaining = (targets.dailyCalories - net).coerceAtLeast(0)

        return SehaFitUiState(
            state = current,
            targets = targets,
            activeDayPlan = activeDay,
            eatenCalories = eatenCalories,
            eatenProtein = eatenProtein,
            eatenCarbs = eatenCarbs,
            eatenFat = eatenFat,
            workoutCaloriesBurned = workoutBurned,
            stepsCaloriesBurned = stepsBurned,
            totalBurnedCalories = totalBurned,
            netCalories = net,
            remainingCalories = remaining,
            activityOptions = activityOptions
        )
    }

    fun selectDay(dayIndex: Int) = repository.selectDay(dayIndex)
    fun toggleMealCompleted(dayIndex: Int, mealId: String) = repository.toggleMealCompleted(dayIndex, mealId)
    fun swapMealAlternative(dayIndex: Int, mealId: String) = repository.swapMealAlternative(dayIndex, mealId)
    fun addCustomMeal(
        dayIndex: Int,
        slot: MealSlot,
        name: String,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int
    ) = repository.addCustomMeal(dayIndex, slot, name, calories, protein, carbs, fat)

    fun deleteMeal(dayIndex: Int, mealId: String) = repository.deleteMeal(dayIndex, mealId)
    fun addWater(amountMl: Int = 250) = repository.addWater(amountMl)
    fun addSteps(deltaSteps: Int = 1000) = repository.addSteps(deltaSteps)
    fun logWorkout(activity: ActivityOption, durationMinutes: Int) = repository.logWorkout(activity, durationMinutes)
    fun deleteWorkout(workoutId: String) = repository.deleteWorkout(workoutId)
    fun updateProfile(profile: UserProfile, regenerateMeals: Boolean) = repository.updateProfile(profile, regenerateMeals)
    fun logWeight(weightKg: Double, label: String = "اليوم") = repository.logWeight(weightKg, label)
    fun resetTodayCounters() = repository.resetTodayCounters()

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val storage = FileSehaFitStorage(File(context.applicationContext.filesDir, "sehafit_state_v1.json"))
                val repo = SehaFitRepository(storage)
                return SehaFitViewModel(repo) as T
            }
        }
    }
}
