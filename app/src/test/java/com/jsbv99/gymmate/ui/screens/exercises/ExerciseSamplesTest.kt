package com.jsbv99.gymmate.ui.screens.exercises

import org.junit.Assert.*
import org.junit.Test

class ExerciseSamplesTest {
    @Test fun filtersCombineQueryAndMuscle() {
        val results = filterExercises(" REMO ", "Espalda")
        assertTrue(results.any { it.id == "remo" })
        assertTrue(results.any { it.id == "remo-polea-sentado" })
        assertTrue(results.all { it.muscle == "Espalda" && it.name.contains("remo", ignoreCase = true) })
        assertTrue(filterExercises("remo", "Piernas").isEmpty())
        assertTrue(filterExercises("inexistente", "Todos").isEmpty())
        assertEquals(exerciseSamples.size, filterExercises("", "Todos").size)
    }
    @Test fun catalogHasUniqueIdsAndInstructions() {
        assertEquals(exerciseSamples.size, exerciseSamples.map { it.id }.distinct().size)
        assertTrue(exerciseSamples.all { it.description.isNotBlank() && it.steps.size >= 3 })
    }
}
