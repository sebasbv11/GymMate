package com.jsbv99.gymmate.ui.screens.exercises

import com.jsbv99.gymmate.data.exercises.ExerciseVideoState

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import android.webkit.WebChromeClient
import android.widget.VideoView
import android.widget.MediaController
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jsbv99.gymmate.ui.components.ScreenHeading
import com.jsbv99.gymmate.data.exercises.ExerciseSample
import com.jsbv99.gymmate.ui.theme.GymMateTheme

@Composable
fun ExerciseDetailScreen(exerciseId: String, onBack: () -> Unit, modifier: Modifier = Modifier, catalog: List<ExerciseSample> = exerciseSamples, video: ExerciseVideoState = ExerciseVideoState(), onRetryVideo: () -> Unit = {}) {
    val exercise = catalog.find { it.id == exerciseId }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TextButton(onClick = onBack) { Text("← Volver") }
            if (exercise == null) {
                ScreenHeading("Ejercicio no encontrado", "Vuelve al catálogo y selecciona un ejercicio disponible.")
            } else {
                ScreenHeading(exercise.name, exercise.muscle)
                if (exercise.imageUrl != null) AsyncImage(model = exercise.imageUrl, contentDescription = "Imagen de ${exercise.name}", modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp))
                if (exercise.equipment != "Consulta la fuente") Text("Equipo: ${exercise.equipment}", style = MaterialTheme.typography.labelLarge)
                Text("Descripción", style = MaterialTheme.typography.titleLarge)
                Text(exercise.description, style = MaterialTheme.typography.bodyLarge)
                if (exercise.steps.isNotEmpty()) Text("Cómo realizarlo", style = MaterialTheme.typography.titleLarge)
                exercise.steps.forEachIndexed { index, step -> Text("${index + 1}. $step", style = MaterialTheme.typography.bodyLarge) }
                when {
                    video.loading -> Text("Cargando video…", style = MaterialTheme.typography.bodyMedium)
                    video.url != null -> ExerciseVideo(video.url, exercise.imageUrl)
                    else -> {
                        Text(video.message ?: "Video no disponible para este ejercicio.", style = MaterialTheme.typography.bodyMedium)
                        if (video.canRetry) TextButton(onClick = onRetryVideo) { Text("Reintentar") }
                    }
                }

            }
        }
    }
}

@Composable
private fun ExerciseVideo(url: String, imageUrl: String?) {
    var playing by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf(false) }
    var loading by remember(url) { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Demostración", style = MaterialTheme.typography.titleLarge)
        if (!playing) {
            OutlinedCard(onClick = { error = false; loading = true; playing = true }, modifier = Modifier.fillMaxWidth()) {
                Column {
                    if (imageUrl != null) AsyncImage(model = imageUrl, contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(200.dp))
                    Text("▶ Reproducir video", Modifier.padding(16.dp), style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            val view = remember(url) {
                VideoView(context).apply {
                    setMediaController(MediaController(context).also { it.setAnchorView(this) })
                    setOnErrorListener { _, _, _ -> error = true; loading = false; true }
                    setVideoURI(Uri.parse(url))
                    setOnPreparedListener { loading = false; start() }
                }
            }
            DisposableEffect(view) { onDispose { view.stopPlayback() } }
            Box(Modifier.fillMaxWidth().height(240.dp)) {
                AndroidView(factory = { view }, modifier = Modifier.fillMaxSize())
                if (loading || error) {
                    if (imageUrl != null) AsyncImage(model = imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize())
                    if (loading) CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
            TextButton(onClick = { playing = false }) { Text("Cerrar video") }
        }
        if (error) {
            Text("No se pudo reproducir el video. Comprueba tu conexión y vuelve a intentarlo.")
            TextButton(onClick = { playing = false; error = false }) { Text("Reintentar") }
            TextButton(onClick = { uriHandler.openUri(url) }) { Text("Abrir video") }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Preview(showBackground = true, widthDp = 320, heightDp = 480, fontScale = 1.3f)
@Composable
private fun ExerciseDetailScreenPreview() { GymMateTheme { ExerciseDetailScreen("sentadilla", {}) } }
