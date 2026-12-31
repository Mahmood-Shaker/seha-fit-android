package com.sehafit.app.data

import com.sehafit.app.domain.NutritionCalculator
import com.sehafit.app.model.FitnessGoal
import com.sehafit.app.model.MealSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SehaFitRepositoryTest {

    @Test
    fun toggleAndSwapMeal_persistsStateInStorage() {
        val storage = InMemorySehaFitStorage()
        val repo = SehaFitRepository(storage)

        val firstDay = repo.state.value.weeklyPlan.first()
        val firstMeal = firstDay.meals.first()
        val originalName = firstMeal.name

        repo.toggleMealCompleted(firstDay.dayIndex, firstMeal.id)
        repo.swapMealAlternative(firstDay.dayIndex, firstMeal.id)

        val updatedMeal = repo.state.value.weeklyPlan.first().meals.first()
        assertTrue(updatedMeal.isCompleted)
        assertNotEquals(originalName, updatedMeal.name)

        // Reloading from storage restores updated state
        val reloaded = SehaFitRepository(storage)
        assertEquals(updatedMeal.name, reloaded.state.value.weeklyPlan.first().meals.first().name)
    }

    @Test
    fun logWorkoutAndWater_updatesDailyTrackers() {
        val repo = SehaFitRepository(InMemorySehaFitStorage())
        val initialWater = repo.state.value.waterMl
        val initialWorkouts = repo.state.value.workouts.size

        repo.addWater(250)
        repo.logWorkout(NutritionCalculator.defaultActivityOptions().first(), 45)

        assertEquals(initialWater + 250, repo.state.value.waterMl)
        assertEquals(initialWorkouts + 1, repo.state.value.workouts.size)
    }

    @Test
    fun addCustomMealAndUpdateProfile_regeneratesPlanWhenRequested() {
        val repo = SehaFitRepository(InMemorySehaFitStorage())
        repo.addCustomMeal(0, MealSlot.SNACK, "تمر وقهوة", 120, 2, 28, 0)
        assertEquals(5, repo.state.value.weeklyPlan.first().meals.size)

        val updatedProfile = repo.state.value.profile.copy(goal = FitnessGoal.GAIN_MUSCLE)
        repo.updateProfile(updatedProfile, regenerateMeals = true)

        assertEquals(FitnessGoal.GAIN_MUSCLE, repo.state.value.profile.goal)
        assertEquals(4, repo.state.value.weeklyPlan.first().meals.size)
    }

    @Test
    fun updateThemeAndAppearance_persistsAcrossReload() {
        val storage = InMemorySehaFitStorage()
        val repo = SehaFitRepository(storage)

        repo.updateThemePreset(com.sehafit.app.model.AppThemePreset.ROYAL)
        repo.updateAppearanceMode(com.sehafit.app.model.ThemeAppearanceMode.DARK)

        val reloaded = SehaFitRepository(storage)
        assertEquals(com.sehafit.app.model.AppThemePreset.ROYAL, reloaded.state.value.themePreset)
        assertEquals(com.sehafit.app.model.ThemeAppearanceMode.DARK, reloaded.state.value.appearanceMode)
    }
}
