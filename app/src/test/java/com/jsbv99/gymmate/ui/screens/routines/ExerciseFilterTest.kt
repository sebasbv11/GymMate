package com.jsbv99.gymmate.ui.screens.routines

import com.jsbv99.gymmate.model.Exercise
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseFilterTest {
    private val exercise = Exercise("sentadilla", "Sentadilla", "Piernas")

    @Test fun filtersByNameAndMuscleTogether() {
        assertTrue(matchesExerciseFilter(exercise, " SENTA ", "Piernas"))
        assertTrue(matchesExerciseFilter(exercise, "piernas", "Todos"))
        assertFalse(matchesExerciseFilter(exercise, "sentadilla", "Pecho"))
        assertFalse(matchesExerciseFilter(exercise, "remo", "Todos"))
    }
}
