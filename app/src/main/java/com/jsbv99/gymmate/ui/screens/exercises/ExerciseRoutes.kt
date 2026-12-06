package com.jsbv99.gymmate.ui.screens.exercises

import com.jsbv99.gymmate.data.exercises.ExerciseVideoState

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ExercisesRoute(model: ExercisesViewModel, onBack: () -> Unit, onExerciseClick: (String) -> Unit) {
    val catalog by model.exercises.collectAsStateWithLifecycle()
    val status by model.status.collectAsStateWithLifecycle()
    ExercisesScreen(onBack, onExerciseClick, catalog = catalog, status = status, onRetry = model::refresh)
}

@Composable
fun ExerciseDetailRoute(model: ExercisesViewModel, exerciseId: String, onBack: () -> Unit) {
    val catalog by model.exercises.collectAsStateWithLifecycle()
    val video by model.video.collectAsStateWithLifecycle()
    LaunchedEffect(exerciseId) { model.loadVideo(exerciseId) }
    ExerciseDetailScreen(exerciseId, onBack, catalog = catalog,
        video = if (video.id == exerciseId) video else ExerciseVideoState(exerciseId, loading = true),
        onRetryVideo = { model.loadVideo(exerciseId) })
}
