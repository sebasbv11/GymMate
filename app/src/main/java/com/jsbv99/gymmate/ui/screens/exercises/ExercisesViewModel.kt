package com.jsbv99.gymmate.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.jsbv99.gymmate.data.exercises.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class ExerciseVideoState(val id: String = "", val url: String? = null, val message: String? = null, val loading: Boolean = false, val canRetry: Boolean = false)

@HiltViewModel
class ExercisesViewModel @Inject constructor(private val repository: ExerciseRepository, private val auth: FirebaseAuth) : ViewModel() {
    val exercises = repository.exercises
    val status = repository.status
    private val videoState = MutableStateFlow(ExerciseVideoState())
    val video = videoState.asStateFlow()
    private val reviewedVideos = setOf("sentadilla", "flexiones", "plancha", "press", "remo", "wger-75", "wger-91", "wger-348", "wger-205", "wger-294", "wger-132", "wger-272", "wger-20", "wger-43", "wger-73", "wger-76", "wger-83", "wger-94", "wger-172", "wger-173", "wger-177", "wger-178", "wger-186", "wger-202", "wger-204", "wger-211", "wger-222", "wger-257", "wger-265", "wger-283", "wger-320", "wger-331", "wger-246", "wger-184", "wger-185", "wger-308")

    fun loadVideo(id: String) {
        if (id !in reviewedVideos) { videoState.value = ExerciseVideoState(id, message = "Video no disponible para este ejercicio."); return }
        videoState.value = ExerciseVideoState(id, loading = true)
        viewModelScope.launch {
            val state = try {
                val token = auth.currentUser?.getIdToken(false)?.await()?.token
                if (token == null) {
                    videoState.value = ExerciseVideoState(id, message = "Inicia sesión para ver el video.")
                    return@launch
                }
                withContext(Dispatchers.IO) {
                    val connection = URL("https://gymmate-exercise-videos.ym-ate--irebase.workers.dev/$id").openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 10000
                        connection.readTimeout = 10000
                        connection.setRequestProperty("Authorization", "Bearer $token")
                        when (connection.responseCode) {
                            200 -> {
                                val url = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getString("url")
                                val parsed = android.net.Uri.parse(url)
                                check(parsed.scheme == "https" && parsed.host == "cdn.exerciseapi.dev")
                                ExerciseVideoState(id, url = url)
                            }
                            401 -> ExerciseVideoState(id, message = "Tu sesión venció. Inicia sesión de nuevo para ver el video.")
                            429 -> ExerciseVideoState(id, message = "Se alcanzó el límite de videos por hoy. Inténtalo más tarde.", canRetry = true)
                            404 -> ExerciseVideoState(id, message = "Video no disponible para este ejercicio.")
                            else -> ExerciseVideoState(id, message = "El servicio de videos no está disponible. Inténtalo de nuevo.", canRetry = true)
                        }
                    } finally { connection.disconnect() }
                }
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: java.io.IOException) { ExerciseVideoState(id, message = "No se pudo conectar. Revisa tu conexión e inténtalo de nuevo.", canRetry = true)
            } catch (_: Exception) { ExerciseVideoState(id, message = "No se pudo cargar el video. Inténtalo de nuevo.", canRetry = true) }
            if (videoState.value.id == id) videoState.value = state
        }
    }
    fun refresh() = repository.refresh()
}
