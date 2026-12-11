package com.jsbv99.gymmate.ui.screens.routines

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jsbv99.gymmate.data.exercises.isCatalogExercise
import com.jsbv99.gymmate.data.exercises.canonicalExerciseId
import com.jsbv99.gymmate.model.Exercise
import com.jsbv99.gymmate.ui.screens.exercises.ExercisesViewModel
import kotlinx.coroutines.launch

@Composable
fun RoutinesRoute(model: RoutinesViewModel, onBack: () -> Unit, onCreate: () -> Unit, onSelect: (String) -> Unit, onAssistant: () -> Unit) {
    val routines by model.routines.collectAsStateWithLifecycle()
    RoutinesScreen(onBack, onCreate, onSelect, routines, onAssistant = onAssistant)
}

@Composable
fun RoutineDetailRoute(model: RoutinesViewModel, id: String, onBack: () -> Unit, onEdit: (String) -> Unit, onStart: (String) -> Unit, onExerciseClick: (String) -> Unit) {
    val routines by model.routines.collectAsStateWithLifecycle()
    val exercisesModel: ExercisesViewModel = hiltViewModel()
    val exercises by exercisesModel.exercises.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var deleteFailed by remember { mutableStateOf(false) }
    var deleted by remember { mutableStateOf(false) }
    val routine = routines.find { it.id == id }
    RoutineDetailScreen(routine, onBack, onEdit, onStart,
        onDeleteRoutine = if (routine != null) ({ confirmDelete = true }) else null,
        images = exercises.associate { it.id to it.imageUrl },
        onExerciseClick = { exerciseId ->
            onExerciseClick(if (exercises.any { it.id == exerciseId }) exerciseId else canonicalExerciseId(exerciseId))
        })
    if (confirmDelete) AlertDialog(
        onDismissRequest = { if (!deleting) confirmDelete = false },
        title = { Text("¿Eliminar rutina?") },
        text = { Text(if (deleting) "Esperando la confirmación del servidor. Esto puede tardar si no hay conexión." else "Se eliminará de tu cuenta. Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(enabled = !deleting, onClick = {
            deleting = true
            scope.launch {
                try {
                    if (model.delete(id)) deleted = true else deleteFailed = true
                    confirmDelete = false
                } finally { deleting = false }
            }
        }) { Text(if (deleting) "Eliminando…" else "Eliminar") } },
        dismissButton = { TextButton(enabled = !deleting, onClick = { confirmDelete = false }) { Text("Cancelar") } }
    )
    if (deleteFailed) AlertDialog(onDismissRequest = { deleteFailed = false },
        title = { Text("No se pudo eliminar") }, text = { Text(error ?: "Inténtalo nuevamente.") },
        confirmButton = { TextButton(onClick = { deleteFailed = false }) { Text("Entendido") } })
    if (deleted) AlertDialog(onDismissRequest = { deleted = false; onBack() },
        title = { Text("Rutina eliminada") },
        confirmButton = { TextButton(onClick = { deleted = false; onBack() }) { Text("Entendido") } })
}

@Composable
fun RoutineEditorRoute(model: RoutinesViewModel, exercisesModel: ExercisesViewModel, editId: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val routines by model.routines.collectAsStateWithLifecycle()
    val exercises by exercisesModel.exercises.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    // No convertir un ID de edición inexistente en una rutina nueva.
    val routine = routines.find { it.id == editId }
    if (editId != null && routine == null) {
        RoutineDetailScreen(null, onBack, {}, {})
    } else {
        RoutineEditorScreen(onBack, { value ->
            if (!saving) {
                saving = true
                scope.launch {
                    try { if (model.save(value)) saved = true }
                    finally { saving = false }
                }
            }
        }, routine, exercises.filter { isCatalogExercise(it) && routine?.exercises.orEmpty().none { saved -> saved.exercise.id != it.id && canonicalExerciseId(saved.exercise.id) == it.id } }.map { Exercise(it.id, it.name, it.muscle) }, errorMessage = error, saving = saving, images = exercises.associate { it.id to it.imageUrl })
        if (saved) AlertDialog(
            onDismissRequest = { saved = false; onSaved() },
            title = { Text("Rutina guardada") },
            text = { Text("Tu rutina está disponible en tu cuenta.") },
            confirmButton = { TextButton(onClick = { saved = false; onSaved() }) { Text("Entendido") } }
        )
    }
}
