package com.sehafit.app.domain

import com.sehafit.app.model.ActivityLevel
import com.sehafit.app.model.FitnessGoal
import com.sehafit.app.model.Gender
import com.sehafit.app.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun calculateTargets_maleModerateLoseWeight_returnsExpectedValues() {
        val profile = UserProfile(
            gender = Gender.MALE,
            age = 28,
            heightCm = 175,
            weightKg = 78.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.LOSE_STEADY
        )

        val targets = NutritionCalculator.calculateTargets(profile)

        // BMR = 10*78 + 6.25*175 - 5*28 + 5 = 780 + 1093.75 - 140 + 5 = 1738.75 -> 1739
        assertEquals(1739, targets.bmr)
        // TDEE = 1739 * 1.55 = 2695.45 -> 2695
        assertEquals(2695, targets.tdee)
        assertEquals(2195, targets.dailyCalories)
        assertEquals(25.5, targets.bmi, 0.1)
        assertEquals("زيادة وزن", targets.bmiCategory)
    }

    @Test
    fun calculateTargets_enforcesMinimumSafeCalorieFloor() {
        val profile = UserProfile(
            gender = Gender.FEMALE,
            age = 45,
            heightCm = 155,
            weightKg = 48.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.LOSE_STEADY
        )

        val targets = NutritionCalculator.calculateTargets(profile)

        assertTrue(targets.dailyCalories >= 1200)
    }

    @Test
    fun calculateBurnedCalories_matchesMetFormula() {
        val burned = NutritionCalculator.calculateBurnedCalories(
            met = 8.5,
            weightKg = 80.0,
            durationMinutes = 30
        )
        // 8.5 * 80 * 0.5 = 340
        assertEquals(340, burned)
    }

    @Test
    fun generateWeeklyPlan_producesSevenDaysWithFourMealsEach() {
        val plan = NutritionCalculator.generateWeeklyPlan(2000)

        assertEquals(7, plan.size)
        plan.forEach { day ->
            assertEquals(4, day.meals.size)
            val totalDayCalories = day.meals.sumOf { it.calories }
            assertTrue("Expected scaled calories near 2000, got $totalDayCalories", totalDayCalories in 1850..2150)
        }
    }
}
