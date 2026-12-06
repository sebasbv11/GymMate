package com.jsbv99.gymmate

import com.jsbv99.gymmate.data.exercises.ExerciseSample
import com.jsbv99.gymmate.data.exercises.canonicalExerciseId
import com.jsbv99.gymmate.data.exercises.isCatalogExercise
import org.junit.Assert.*
import org.junit.Test

class ExerciseCatalogTest {
    @Test fun duplicateAliasesRemainResolvableButDoNotAppearInTheNewCatalog() {
        val duplicate = ExerciseSample("wger-92", "Curl de bíceps con mancuerna", "Brazos", "Mancuernas", "", emptyList(), "file:///android_asset/exercises/wger-92.webp")
        val canonical = duplicate.copy(id = "curl")
        assertEquals("curl", canonicalExerciseId(duplicate.id))
        assertFalse(isCatalogExercise(duplicate))
        assertTrue(isCatalogExercise(canonical))
        assertEquals("wger-265", canonicalExerciseId("wger-292"))
        val pectoral = duplicate.copy(id = "wger-137", name = "Pectoral en máquina")
        assertFalse(isCatalogExercise(pectoral))
        assertEquals("wger-135", canonicalExerciseId(pectoral.id))
        assertTrue(isCatalogExercise(pectoral.copy(id = "wger-135")))
        assertEquals("wger-81", canonicalExerciseId("wger-81"))
    }
}
