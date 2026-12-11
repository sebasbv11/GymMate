package com.jsbv99.gymmate.ui.screens.routines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsbv99.gymmate.ui.components.ExerciseThumbnail

@Composable
fun AssistantRoute(onBack: () -> Unit, onExerciseClick: (String) -> Unit, model: AssistantViewModel = hiltViewModel()) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val catalog by model.catalog.collectAsStateWithLifecycle()
    var message by rememberSaveable { mutableStateOf("") }
    val scroll = rememberScrollState()
    LaunchedEffect(state.messages.size, state.proposal, state.error) { scroll.animateScrollTo(scroll.maxValue) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().imePadding().widthIn(max = 640.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Text("Asistente de entrenamiento", style = MaterialTheme.typography.headlineSmall)
            Column(Modifier.weight(1f).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.messages.isEmpty()) {
                    Text("¿Necesitas ayuda para crear una rutina, conocer ejercicios o mejorar tu entrenamiento? Cuéntame y te ayudaré mediante este chat con IA.")
                    Text("Tienes hasta 10 consultas al día por cuenta.", style = MaterialTheme.typography.bodyMedium)
                    Text("Tus mensajes pasan por Cloudflare y se envían a Google Gemini; Google puede usarlos para mejorar sus productos. Evita compartir datos de salud o información sensible.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                    state.messages.forEach { (user, content) ->
                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                            Text(if (user) "Tú" else "Asistente", style = MaterialTheme.typography.labelLarge)
                            Text(content)
                        } }
                    }
                    state.proposal?.let { routine ->
                        Text("Propuesta: ${routine.name}", style = MaterialTheme.typography.titleLarge)
                        routine.exercises.forEach { item ->
                            OutlinedCard(onClick = { onExerciseClick(item.exercise.id) }, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                ExerciseThumbnail(catalog.find { it.id == item.exercise.id }?.imageUrl)
                                Column(Modifier.weight(1f)) {
                                    Text(item.exercise.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${item.sets} series × ${item.repetitions} repeticiones")
                                    Text("Ver ejercicio →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            }
                        }
                        Text("Revisa la propuesta. Puedes pedir cambios antes de guardarla.")
                        Button(onClick = model::save, enabled = !state.busy) { Text("Guardar rutina") }
                    }
                    if (state.saved) Text("Rutina guardada en tu cuenta.")
                    state.remaining?.let { Text("Consultas disponibles hoy: $it de 10", style = MaterialTheme.typography.bodySmall) }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); if (state.messages.lastOrNull()?.first == true) TextButton(onClick = model::retry, enabled = !state.busy) { Text("Reintentar") } }
                    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
                OutlinedTextField(value = message, onValueChange = { if (it.length <= 1000) message = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Tu mensaje") }, enabled = !state.busy, maxLines = 4)
                Button(onClick = { model.send(message); message = "" }, enabled = message.isNotBlank() && !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Enviar") }
        }
    }
}
