package com.sehafit.app.domain

import com.sehafit.app.data.InMemorySehaFitStorage
import com.sehafit.app.data.SehaFitRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PilatesCoursesTest {

    @Test
    fun catalog_hasFourProgressiveLevelsCoveringAllUserHomeEquipment() {
        val courses = PilatesCoursesCatalog.allCourses()
        assertEquals(4, courses.size)
        assertEquals(20, courses.sumOf { it.exercises.size })

        val equipmentUsed = courses.flatMap { it.exercises }.map { it.equipment }.toSet()
        assertEquals(HomeEquipment.entries.toSet(), equipmentUsed)
        assertTrue(PilatesCoursesCatalog.forbiddenMovements.isNotEmpty())
        assertTrue(PilatesCoursesCatalog.selfCheckSteps.size >= 4)
    }

    @Test
    fun togglePilatesExerciseAndLogFullCourse_persistsProgressAndAddsBurnedCalories() {
        val storage = InMemorySehaFitStorage()
        val repo = SehaFitRepository(storage)
        val initialWorkouts = repo.state.value.workouts.size

        val firstCourse = PilatesCoursesCatalog.allCourses().first()
        val firstExercise = firstCourse.exercises.first()

        repo.togglePilatesExercise(firstExercise)
        assertTrue(firstExercise.id in repo.state.value.completedPilatesExerciseIds)
        assertEquals(initialWorkouts + 1, repo.state.value.workouts.size)

        repo.logPilatesCourseSession(firstCourse)
        firstCourse.exercises.forEach { ex ->
            assertTrue(ex.id in repo.state.value.completedPilatesExerciseIds)
        }
        assertEquals(initialWorkouts + 2, repo.state.value.workouts.size)

        // Reloading restores Pilates progress
        val reloaded = SehaFitRepository(storage)
        assertEquals(firstCourse.exercises.size, reloaded.state.value.completedPilatesExerciseIds.size)

        // Reset clears course progress
        reloaded.resetPilatesCourseProgress(firstCourse)
        assertTrue(reloaded.state.value.completedPilatesExerciseIds.isEmpty())
    }
}
