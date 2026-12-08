package com.jsbv99.gymmate

import com.jsbv99.gymmate.data.exercises.FakeExerciseRepository
import com.jsbv99.gymmate.data.routines.FakeRoutineRepository
import com.jsbv99.gymmate.data.firebase.visibleExampleRoutines
import com.jsbv99.gymmate.model.Exercise
import com.jsbv99.gymmate.model.Routine
import com.jsbv99.gymmate.model.RoutineExercise
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RoutineRepositoryTest {
    @Test fun savesAndUpdatesSameRoutineWithoutLosingOthers() = runBlocking {
        val repository = FakeRoutineRepository(emptyList())
        val first = Routine("uno", "Primera", listOf(RoutineExercise(Exercise("a", "A", "Piernas"))))
        val second = first.copy(id = "dos", name = "Segunda")
        repository.save(first)
        repository.save(second)
        repository.save(first.copy(name = "Editada"))
        assertEquals(listOf("Editada", "Segunda"), repository.routines.value.map { it.name })
    }
    @Test fun routineCatalogIncludesEveryDetailedExercise() {
        val ids = FakeExerciseRepository().exercises.value.map { it.id }.toSet()
        val routineIds = com.jsbv99.gymmate.data.RoutineSamples.exercises.map { it.id }.toSet()
        assertEquals(ids, routineIds)
        assertTrue(ids.containsAll(listOf("sentadilla", "flexiones", "remo", "plancha", "press", "curl")))
    }
    @Test fun deletesPersonalAndExampleRoutines() = runBlocking {
        val repository = FakeRoutineRepository()
        val personal = Routine("personal", "Personal", listOf(RoutineExercise(Exercise("a", "A", "Piernas"))))
        repository.save(personal)
        repository.delete(personal.id)
        assertFalse(repository.routines.value.any { it.id == personal.id })
        val example = com.jsbv99.gymmate.data.RoutineSamples.routines.first()
        repository.delete(example.id)
        assertFalse(repository.routines.value.any { it.id == example.id })
        assertFalse(visibleExampleRoutines(emptySet(), setOf(example.id)).any { it.id == example.id })
        assertFalse(visibleExampleRoutines(setOf(example.id), emptySet()).any { it.id == example.id })
    }
    @Test fun enforcesExerciseAndSetLimitsOnSaveWithoutChangingOldData() = runBlocking {
        val legacy = Routine("old", "Anterior", (1..11).map { RoutineExercise(Exercise("e$it", "Ejercicio $it", "Piernas"), sets = 7) })
        val repository = FakeRoutineRepository(listOf(legacy))
        val tenExercises = legacy.copy(id = "new", exercises = legacy.exercises.take(10).map { it.copy(sets = 6) })
        repository.save(tenExercises)
        assertEquals(2, repository.routines.value.size)
        for (invalid in listOf(tenExercises.copy(exercises = legacy.exercises), tenExercises.copy(exercises = tenExercises.exercises.mapIndexed { i, e -> if (i == 0) e.copy(sets = 7) else e }))) {
            try { repository.save(invalid); fail("Debe rechazar rutinas fuera de los límites") }
            catch (_: IllegalArgumentException) { }
        }
        assertEquals(legacy, repository.routines.value.first())
        assertEquals(tenExercises, repository.routines.value.last())
    }
}
