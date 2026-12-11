package com.jsbv99.gymmate.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import com.jsbv99.gymmate.data.exercises.ExerciseRepository
import com.jsbv99.gymmate.data.exercises.ExerciseSample
import com.jsbv99.gymmate.data.exercises.isCatalogExercise
import com.jsbv99.gymmate.data.routines.RoutineRepository
import com.jsbv99.gymmate.data.routines.validateRoutineLimits
import com.jsbv99.gymmate.model.Exercise
import com.jsbv99.gymmate.model.Routine
import com.jsbv99.gymmate.model.RoutineExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class AssistantState(val messages: List<Pair<Boolean, String>> = emptyList(), val proposal: Routine? = null,
    val busy: Boolean = false, val error: String? = null, val saved: Boolean = false, val remaining: Int? = null)

@HiltViewModel
class AssistantViewModel @Inject constructor(private val auth: FirebaseAuth, private val exercises: ExerciseRepository,
    private val routines: RoutineRepository) : ViewModel() {
    private val state = MutableStateFlow(AssistantState())
    private var healthConcern = false
    val uiState = state.asStateFlow()
    val catalog = exercises.exercises

    fun send(message: String) {
        val text = message.trim()
        if (text.isEmpty() || state.value.busy) return
        if (auth.currentUser == null || auth.currentUser?.isAnonymous == true) {
            state.update { it.copy(error = "Inicia sesión con una cuenta registrada para usar el asistente.") }; return
        }
        if (healthConcern || mentionsHealth(text)) {
            healthConcern = true
            state.update { it.copy(messages = it.messages + (false to "Si tienes dolor, una lesión o una condición de salud, consulta a un profesional antes de entrenar. No puedo indicar tratamientos ni adaptar ejercicios a una condición médica."), proposal = null, error = null) }
            return
        }
        val messages = state.value.messages + (true to text)
        state.update { it.copy(messages = messages, proposal = null, error = null, saved = false) }
        request(messages)
    }

    fun retry() {
        val messages = state.value.messages
        if (!state.value.busy && messages.lastOrNull()?.first == true && auth.currentUser != null) request(messages)
    }

    private fun request(messages: List<Pair<Boolean, String>>) {
        val uid = auth.currentUser?.uid ?: return
        state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                val catalog = exercises.exercises.value.filter(::isCatalogExercise)
                require(catalog.isNotEmpty())
                val catalogText = catalog.joinToString("\n") { "${it.id}|${it.name}|${it.muscle}|${it.equipment}|${it.description}|${it.steps.joinToString("; ")}" }
                val conversation = messages.takeLast(16).joinToString("\n") { (user, content) -> "${if (user) "Usuario" else "Asistente"}: $content" }
                val target = requestedMuscle(messages.filter { it.first }.map { it.second })
                val prompt = """
                    Eres un asistente de entrenamiento en español. Responde dudas usando exclusivamente el catálogo, reconoce información faltante.
                    Cuando el usuario pida una rutina, interpreta toda la conversación y crea una propuesta útil sin exigir que complete un formulario.
                    Usa lo que indique sobre objetivo, experiencia, tiempo y equipo. Si faltan datos, haz supuestos prudentes y explícitos; usa ejercicios de peso corporal cuando desconozcas el equipo y un volumen moderado cuando desconozcas la experiencia o el tiempo.
                    Si la petición es demasiado ambigua para elegir ejercicios apropiados, formula solo la pregunta necesaria. Permite cambios en mensajes posteriores.
                    Cuando se pida un grupo muscular específico, elige ejercicios cuyo grupo principal en el catálogo corresponda a ese grupo; no incluyas ejercicios de otro grupo solo porque participen como músculos secundarios.
                    Si hay suficientes opciones apropiadas, procura entre 3 y 5 ejercicios distintos, sin ignorar el tiempo, la experiencia o el equipo indicado. Si no hay suficientes, explica la limitación y pregunta si cuenta con otro equipo en lugar de inventarlo.
                    No afirmes que el usuario tiene equipo que no mencionó; describe cualquier supuesto como tal. Si se indica un equipo, respétalo; si falta información en el catálogo, no la inventes.
                    No inventes datos del usuario ni hagas diagnóstico o consejo médico. No muestres identificadores internos de los ejercicios en tus mensajes.
                    Ante dolor, lesiones o condiciones de salud pide consultar a un profesional y no generes rutina.
                    No inventes ejercicios ni equipamiento; usa solo IDs del catálogo. Devuelve JSON sin markdown con las claves
                    mensaje (texto), nombre (texto, vacío si no hay rutina), ejercicios (lista vacía si no hay rutina, o lista de objetos
                    con id, series y repeticiones enteras). Máximo 10 ejercicios distintos, máximo 6 series y 100 repeticiones.
                    Catálogo:\n$catalogText\nConversación:\n$conversation
                """.trimIndent()
                val allowedIds = target?.let { group -> catalog.filter { it.muscle.equals(group, ignoreCase = true) }.map { it.id } }
                val response = queryAssistant(prompt, allowedIds)
                val result = parseAssistantResponse(response.first, catalog)
                require(target == null || result.second == null || matchesTargetMuscle(result.second!!, target)) { "La propuesta no coincide con el grupo solicitado." }
                if (auth.currentUser?.uid != uid) { state.value = AssistantState(error = "La sesión cambió. Vuelve a iniciar sesión."); return@launch }
                state.update { it.copy(messages = it.messages + (false to result.first), proposal = result.second, busy = false, remaining = response.second) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) {
                val code = Regex("\\b(400|401|403|404|429|500|503)\\b").find(failure.message.orEmpty())?.value ?: "sin código"
                android.util.Log.w("GymMateAssistant", "Fallo: ${failure.javaClass.simpleName}, HTTP $code")
                val error = if (failure is AssistantServiceException) failure.message.orEmpty()
                else if (failure.message == "La propuesta no coincide con el grupo solicitado.")
                    "No pude preparar una rutina que coincida con el grupo solicitado. Inténtalo de nuevo o indícame el equipo disponible."
                else "No se pudo obtener una respuesta válida. Comprueba la conexión, la configuración de Firebase o la cuota y vuelve a intentarlo."
                state.update { it.copy(busy = false, error = error) }
            }
        }
    }

    fun save() {
        val proposal = state.value.proposal ?: return
        val uid = auth.currentUser?.takeUnless { it.isAnonymous }?.uid ?: run {
            state.update { it.copy(error = "Inicia sesión con una cuenta registrada.") }; return
        }
        if (state.value.busy) return
        state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                validateRoutineLimits(proposal)
                check(auth.currentUser?.uid == uid)
                routines.save(proposal)
                if (auth.currentUser?.uid != uid) { state.value = AssistantState(error = "La sesión cambió durante el guardado."); return@launch }
                state.update { it.copy(busy = false, proposal = null, saved = true) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { state.update { it.copy(busy = false, error = "No se pudo guardar la rutina. Revisa tu conexión e inténtalo de nuevo.") } }
        }
    }

    private suspend fun queryAssistant(prompt: String, allowedIds: List<String>?): Pair<String, Int> {
        val userToken = auth.currentUser?.getIdToken(false)?.await()?.token ?: error("Sesión no disponible")
        val appToken = FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token
        return withContext(Dispatchers.IO) {
            val connection = URL("https://gymmate-assistant.ym-ate--irebase.workers.dev/assistant").openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Authorization", "Bearer $userToken")
                connection.setRequestProperty("X-Firebase-AppCheck", appToken)
                val requestBody = JSONObject().put("prompt", prompt)
                if (allowedIds != null) requestBody.put("allowedIds", org.json.JSONArray(allowedIds))
                connection.outputStream.use { it.write(requestBody.toString().toByteArray(Charsets.UTF_8)) }
                val status = connection.responseCode
                val body = (if (status in 200..299) connection.inputStream else connection.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val json = JSONObject(body)
                if (status !in 200..299) throw AssistantServiceException(json.optString("error", "El servicio no está disponible."))
                json.getString("text") to json.getInt("remaining")
            } finally { connection.disconnect() }
        }
    }
}

private class AssistantServiceException(message: String) : Exception(message)

internal fun requestedMuscle(messages: List<String>): String? {
    val groups = mapOf("Pecho" to "pecho|pectoral(?:es)?", "Espalda" to "espalda|dorsal(?:es)?", "Hombros" to "hombros?|deltoides", "Piernas" to "piernas?", "Abdomen" to "abdomen|abdominal(?:es)?")
    for (message in messages.asReversed()) {
        val text = message.lowercase()
        if (Regex("\\b(cuerpo completo|todo el cuerpo|full body|rutina general)\\b").containsMatchIn(text)) return null
        if (Regex("\\b(tr[ií]ceps|b[ií]ceps|brazos?|gl[uú]teos?|pantorrillas?)\\b").containsMatchIn(text)) return null
        val matches = groups.filterValues { Regex("\\b(?:$it)\\b").containsMatchIn(text) }.keys
        if (matches.isNotEmpty()) return matches.singleOrNull()
    }
    return null
}

internal fun matchesTargetMuscle(routine: Routine, target: String): Boolean =
    routine.exercises.all { it.exercise.muscle.equals(target, ignoreCase = true) }

internal fun mentionsHealth(text: String): Boolean = Regex("(?i)\\b(dolor|duele|lesi[oó]n|lesionado|lesionada|enfermedad|embarazad[ao]|operaci[oó]n|cirug[ií]a|diagn[oó]stico|hernia|card[ií]ac[oa]|m[eé]dic[oa])\\b").containsMatchIn(text)

internal fun parseAssistantResponse(raw: String, catalog: List<ExerciseSample>): Pair<String, Routine?> {
    val json = JSONObject(raw)
    val message = json.getString("mensaje").trim().also { require(it.isNotEmpty()) }
    val items = json.getJSONArray("ejercicios")
    if (items.length() == 0) return message to null
    require(items.length() <= 10)
    val exercises = (0 until items.length()).map { index ->
        val item = items.getJSONObject(index)
        val source = catalog.single { it.id == item.getString("id") }
        RoutineExercise(Exercise(source.id, source.name, source.muscle), item.getInt("series"), item.getInt("repeticiones"))
    }
    val routine = Routine(UUID.randomUUID().toString(), json.getString("nombre").trim(), exercises)
    validateRoutineLimits(routine)
    return message to routine
}
