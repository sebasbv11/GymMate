package com.jsbv99.gymmate.data.routines

import com.jsbv99.gymmate.model.Routine

const val MAX_ROUTINE_EXERCISES = 10
const val MAX_EXERCISE_SETS = 6

fun validateRoutineLimits(routine: Routine) {
    require(routine.exercises.size <= MAX_ROUTINE_EXERCISES) { "Una rutina puede tener hasta 10 ejercicios." }
    require(routine.exercises.all { it.sets <= MAX_EXERCISE_SETS }) { "Cada ejercicio puede tener hasta 6 series." }
}
