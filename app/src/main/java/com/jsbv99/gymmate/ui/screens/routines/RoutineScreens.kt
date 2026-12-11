package com.jsbv99.gymmate.ui.screens.routines

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jsbv99.gymmate.data.RoutineSamples
import com.jsbv99.gymmate.data.routines.MAX_ROUTINE_EXERCISES
import com.jsbv99.gymmate.data.routines.MAX_EXERCISE_SETS
import com.jsbv99.gymmate.data.exercises.canonicalExerciseId
import com.jsbv99.gymmate.ui.components.ExerciseThumbnail
import com.jsbv99.gymmate.model.*
import com.jsbv99.gymmate.ui.theme.GymMateTheme
import java.util.UUID

internal fun matchesExerciseFilter(exercise: Exercise, query: String, muscle: String): Boolean =
    (muscle == "Todos" || exercise.muscle == muscle) &&
        (exercise.name.contains(query.trim(), ignoreCase = true) || exercise.muscle.contains(query.trim(), ignoreCase = true))

@Composable
private fun RoutinePage(title: String, onBack: () -> Unit, modifier: Modifier, bottom: @Composable ColumnScope.() -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().imePadding().widthIn(max = 640.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                TextButton(onClick = onBack) { Text("← Volver") }
                Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                content()
            }
            bottom()
        }
    }
}

@Composable
fun RoutinesScreen(
    onBack: () -> Unit,
    onCreateRoutine: () -> Unit,
    onRoutineClick: (String) -> Unit,
    routines: List<Routine> = RoutineSamples.routines,
    modifier: Modifier = Modifier,
    onAssistant: (() -> Unit)? = null
) {
    RoutinePage("Mis rutinas", onBack, modifier) {
        Text("Organiza tu próximo entrenamiento")
        Button(onClick = onCreateRoutine, modifier = Modifier.fillMaxWidth()) { Text("Crear rutina") }
        if (onAssistant != null) OutlinedButton(onClick = onAssistant, modifier = Modifier.fillMaxWidth()) { Text("Asistente de entrenamiento") }
        if (routines.isEmpty()) Text("Todavía no tienes rutinas. Crea la primera.")
        routines.forEach { routine ->
            Card(onClick = { onRoutineClick(routine.id) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(routine.name, style = MaterialTheme.typography.titleLarge)
                    val count = routine.exercises.size
                    Text("$count ${if (count == 1) "ejercicio" else "ejercicios"} · ${routine.exercises.sumOf { it.sets }} series")
                    Text("Ver rutina →", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun RoutineDetailScreen(
    routine: Routine?,
    onBack: () -> Unit,
    onEditRoutine: (String) -> Unit,
    onStartWorkout: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDeleteRoutine: (() -> Unit)? = null,
    images: Map<String, String?> = emptyMap(),
    onExerciseClick: ((String) -> Unit)? = null
) {
    RoutinePage(routine?.name ?: "Rutina no encontrada", onBack, modifier) {
        if (routine == null) {
            Text("Vuelve a la lista y selecciona una rutina disponible.")
        } else {
            Text("${routine.exercises.size} ejercicios para tu sesión")
            routine.exercises.forEachIndexed { index, item ->
                Card(Modifier.fillMaxWidth().then(if (onExerciseClick != null) Modifier.clickable(onClickLabel = "Ver detalle de ${item.exercise.name}") { onExerciseClick(item.exercise.id) } else Modifier)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ExerciseThumbnail(images[item.exercise.id] ?: images[canonicalExerciseId(item.exercise.id)])
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${index + 1}. ${item.exercise.name}", style = MaterialTheme.typography.titleMedium)
                            Text(item.exercise.muscle)
                            Text("${item.sets} series × ${item.repetitions} repeticiones")
                            if (onExerciseClick != null) Text("Ver ejercicio →", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            OutlinedButton(onClick = { onEditRoutine(routine.id) }, modifier = Modifier.fillMaxWidth()) { Text("Editar rutina") }
            Button(onClick = { onStartWorkout(routine.id) }, modifier = Modifier.fillMaxWidth()) { Text("Iniciar entrenamiento") }
            if (onDeleteRoutine != null) OutlinedButton(onClick = onDeleteRoutine, modifier = Modifier.fillMaxWidth()) { Text("Eliminar rutina") }
        }
    }
}

@Composable
fun RoutineEditorScreen(
    onBack: () -> Unit,
    onSaveRoutine: (Routine) -> Unit,
    routine: Routine? = null,
    exercises: List<Exercise> = RoutineSamples.exercises,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    saving: Boolean = false,
    images: Map<String, String?> = emptyMap()
) {
    val key = routine?.id ?: "new"
    val catalog = remember(routine?.id) {
        (exercises + routine?.exercises.orEmpty().map { it.exercise }).distinctBy { it.id }
    }
    var id by rememberSaveable(key) { mutableStateOf(routine?.id ?: UUID.randomUUID().toString()) }
    var name by rememberSaveable(key) { mutableStateOf(routine?.name.orEmpty()) }
    var selected by rememberSaveable(key) { mutableStateOf(ArrayList(routine?.exercises.orEmpty().map { it.exercise.id })) }
    var sets by rememberSaveable(key) { mutableStateOf(ArrayList(catalog.map { ex -> routine?.exercises?.find { it.exercise.id == ex.id }?.sets?.toString() ?: "3" })) }
    var reps by rememberSaveable(key) { mutableStateOf(ArrayList(catalog.map { ex -> routine?.exercises?.find { it.exercise.id == ex.id }?.repetitions?.toString() ?: "12" })) }
    var attempted by rememberSaveable(key) { mutableStateOf(false) }
    var showDiscard by rememberSaveable(key) { mutableStateOf(false) }
    var query by rememberSaveable(key) { mutableStateOf("") }
    var muscle by rememberSaveable(key) { mutableStateOf("Todos") }
    val visibleExercises = catalog.withIndex().filter { matchesExerciseFilter(it.value, query, muscle) }
    val changed = name != routine?.name.orEmpty() || selected != routine?.exercises.orEmpty().map { it.exercise.id } ||
        catalog.indices.any { i ->
            val original = routine?.exercises?.find { it.exercise.id == catalog[i].id }
            catalog[i].id in selected && (sets[i] != (original?.sets ?: 3).toString() || reps[i] != (original?.repetitions ?: 12).toString())
        }
    fun requestBack() { if (!saving) { if (changed) showDiscard = true else onBack() } }
    BackHandler(enabled = !showDiscard) { requestBack() }
    if (showDiscard) AlertDialog(
        onDismissRequest = { showDiscard = false },
        title = { Text("¿Descartar cambios?") },
        text = { Text("Los cambios de esta rutina todavía no se han guardado.") },
        confirmButton = { TextButton(onClick = { showDiscard = false; onBack() }) { Text("Descartar") } },
        dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Seguir editando") } }
    )
    val valid = name.isNotBlank() && selected.size in 1..MAX_ROUTINE_EXERCISES && catalog.indices.all { i ->
        catalog[i].id !in selected || (sets[i].toIntOrNull() in 1..MAX_EXERCISE_SETS && reps[i].toIntOrNull() in 1..100)
    }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      Column(Modifier.safeDrawingPadding().imePadding().widthIn(max = 640.dp)) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = ::requestBack) { Text("← Volver") }
        Text(if (routine == null) "Crear rutina" else "Editar rutina", modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, label = { Text("Nombre de la rutina") },
            isError = attempted && name.isBlank(), singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Selecciona ejercicios", style = MaterialTheme.typography.titleLarge)
        Text("Selecciona hasta 10 ejercicios y define de 1 a 6 series y de 1 a 100 repeticiones por ejercicio.")
        Text("${selected.size} de 10 ejercicios seleccionados")
        OutlinedTextField(query, { query = it }, label = { Text("Buscar por nombre o músculo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("Todos") + catalog.map { it.muscle }.distinct()).forEach { group ->
                FilterChip(selected = muscle == group, onClick = { muscle = group }, label = { Text(group) })
            }
        }
        if (selected.size > MAX_ROUTINE_EXERCISES) Text("Reduce la selección a 10 ejercicios para guardar.", color = MaterialTheme.colorScheme.error)
        if (catalog.isEmpty()) Text("No hay ejercicios disponibles.")
        if (catalog.isNotEmpty() && visibleExercises.isEmpty()) {
            Text("No encontramos ejercicios con esos filtros.")
            TextButton(onClick = { query = ""; muscle = "Todos" }) { Text("Limpiar filtros") }
        }
            }
          }
        items(visibleExercises, key = { it.value.id }) { (index, exercise) ->
            val checked = exercise.id in selected
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Checkbox(checked, { enabled -> selected = ArrayList(selected).apply {
                            if (enabled) add(exercise.id) else remove(exercise.id)
                        } }, enabled = checked || selected.size < MAX_ROUTINE_EXERCISES)
                        ExerciseThumbnail(images[exercise.id] ?: images[canonicalExerciseId(exercise.id)])
                        Column(Modifier.weight(1f)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text(exercise.muscle)
                        }
                    }
                    if (checked) {
                        OutlinedTextField(sets[index], { value -> sets = ArrayList(sets).apply { set(index, value) } },
                            label = { Text("Series de ${exercise.name}") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = sets[index].toIntOrNull() !in 1..MAX_EXERCISE_SETS, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(reps[index], { value -> reps = ArrayList(reps).apply { set(index, value) } },
                            label = { Text("Repeticiones de ${exercise.name}") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = reps[index].toIntOrNull() !in 1..100, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        item { Text("Los cambios se guardan en tu cuenta.") }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (attempted && !valid) Text("Escribe un nombre y selecciona hasta 10 ejercicios con entre 1 y 6 series y de 1 a 100 repeticiones.", color = MaterialTheme.colorScheme.error)
            if (errorMessage != null) Text(errorMessage, color = MaterialTheme.colorScheme.error)
            if (saving) Text("Esperando la confirmación del servidor. Esto puede tardar si no hay conexión.")
            Button(enabled = !saving, onClick = {
                attempted = true
                if (valid) onSaveRoutine(Routine(id, name.trim(), selected.map { exerciseId ->
                    val index = catalog.indexOfFirst { it.id == exerciseId }
                    RoutineExercise(catalog[index], sets[index].toInt(), reps[index].toInt())
                }))
            }, modifier = Modifier.fillMaxWidth()) { Text(if (saving) "Guardando…" else "Guardar rutina") }
        }
      }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Preview(showBackground = true, widthDp = 600, heightDp = 900)
@Composable
private fun RoutinesPreview() { GymMateTheme { RoutinesScreen({}, {}, {}) } }

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Preview(showBackground = true, widthDp = 600, heightDp = 900)
@Composable
private fun RoutineEditorPreview() { GymMateTheme { RoutineEditorScreen({}, {}) } }

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Preview(showBackground = true, widthDp = 600, heightDp = 900)
@Composable
private fun RoutineDetailPreview() { GymMateTheme { RoutineDetailScreen(RoutineSamples.routines.first(), {}, {}, {}) } }
