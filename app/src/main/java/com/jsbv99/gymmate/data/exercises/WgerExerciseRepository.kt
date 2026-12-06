package com.jsbv99.gymmate.data.exercises

import android.text.Html
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class WgerExerciseRepository(private val context: Context) : ExerciseRepository {
    private val data = MutableStateFlow(exerciseSamples)
    override val exercises = data.asStateFlow()
    private val statusState = MutableStateFlow<String?>(null)
    override val status = statusState.asStateFlow()
    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                val json = context.assets.open("exercises/wger_snapshot.json").bufferedReader().use { it.readText() }
                val array = JSONArray(json)
                (0 until array.length()).mapNotNull { parseWgerExercise(array.getJSONObject(it)) }
            }.onSuccess { data.value = exerciseSamples + it }
                .onFailure { statusState.value = "No se pudo cargar el catálogo completo." }
        }
    }
    override fun refresh() = Unit

}

internal fun parseWgerExercise(item: JSONObject): ExerciseSample? {
        val translations = item.optJSONArray("translations") ?: JSONArray()
        val translation = (0 until translations.length()).map { translations.getJSONObject(it) }
            .firstOrNull { it.optInt("language") == 4 && it.optString("name").isNotBlank() } ?: return null
        val id = item.getInt("id")
        val name = translation.getString("name")
        val category = when (item.optJSONObject("category")?.optString("name")) {
            "Abs" -> "Abdomen"; "Arms" -> "Brazos"; "Back" -> "Espalda"; "Chest" -> "Pecho"
            "Legs" -> "Piernas"; "Shoulders" -> "Hombros"; "Calves" -> "Pantorrillas"
            else -> "Otros"
        }
        val description = Html.fromHtml(translation.optString("description"), Html.FROM_HTML_MODE_LEGACY).toString().trim()
        val images = item.optJSONArray("images") ?: JSONArray()
        val image = (0 until images.length()).map { images.getJSONObject(it) }.firstOrNull {
            it.optString("image").startsWith("https://wger.de/") && it.optInt("license") in 1..4 && it.optString("license_author").isNotBlank()
        }
        val licenseNames = mapOf(1 to "CC BY-SA 3.0", 2 to "CC BY-SA 4.0", 3 to "CC0", 4 to "CC BY 4.0", 5 to "ODbL")
        val textLicense = licenseNames[translation.optInt("license")] ?: "licencia indicada en wger"
        val textAuthor = translation.optString("license_author").ifBlank { "autor no indicado" }
        val generatedImage = if (id in generatedExerciseImageIds) "file:///android_asset/exercises/wger-$id.webp" else null
        val imageCredit = if (generatedImage != null) "" else image?.let { " Imagen: ${it.optString("license_author").ifBlank { "autor no indicado" }}, ${licenseNames[it.optInt("license")]}." }.orEmpty()
        return ExerciseSample("wger-$id", name, category, "Consulta la fuente",
            description.ifBlank { "Consulta la fuente para conocer las indicaciones de este ejercicio." }, emptyList(),
            generatedImage ?: image?.optString("image"), "Texto: $textAuthor, $textLicense.$imageCredit Fuente: wger.",
            "https://wger.de/exercise/$id/view-base")
}
