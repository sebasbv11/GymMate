package com.jsbv99.gymmate

import com.jsbv99.gymmate.model.Exercise
import com.jsbv99.gymmate.model.Routine
import com.jsbv99.gymmate.model.RoutineExercise
import com.jsbv99.gymmate.ui.screens.routines.matchesTargetMuscle
import com.jsbv99.gymmate.ui.screens.routines.requestedMuscle
import org.junit.Assert.*
import org.junit.Test

class AssistantMuscleTest {
    @Test fun checksTargetAndAvoidsApplyingPreviousTargetToNewRequests() {
        assertEquals("Pecho", requestedMuscle(listOf("Crea una rutina para pecho", "cambia el primero")))
        assertEquals("Espalda", requestedMuscle(listOf("rutina de pecho", "ahora una de espalda")))
        assertNull(requestedMuscle(listOf("rutina de pecho", "ahora de tríceps")))
        assertNull(requestedMuscle(listOf("rutina de pecho y espalda")))
        assertNull(requestedMuscle(listOf("rutina de pecho", "una de cuerpo completo")))
        val chest = RoutineExercise(Exercise("flexiones", "Flexiones", "Pecho"))
        val shoulder = RoutineExercise(Exercise("press", "Press de hombros", "Hombros"))
        assertTrue(matchesTargetMuscle(Routine("1", "Pecho", listOf(chest)), "Pecho"))
        assertFalse(matchesTargetMuscle(Routine("2", "Pecho", listOf(chest, shoulder)), "Pecho"))
    }
}
