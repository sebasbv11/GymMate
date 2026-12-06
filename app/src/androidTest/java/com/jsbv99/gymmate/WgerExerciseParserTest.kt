package com.jsbv99.gymmate

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jsbv99.gymmate.data.exercises.parseWgerExercise
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WgerExerciseParserTest {
    @Test fun selectsSpanishAndIncludesCredits() {
        val item = JSONObject("""{"id":42,"category":{"name":"Legs"},"translations":[{"language":2,"name":"Squat"},{"language":4,"name":"Sentadilla","description":"<p>Movimiento controlado.</p>","license":2,"license_author":"Autor"}],"images":[{"image":"https://wger.de/media/example.png","license":4,"license_author":"Fotógrafo"}]}""")
        val exercise = requireNotNull(parseWgerExercise(item))
        assertEquals("wger-42", exercise.id)
        assertEquals("Sentadilla", exercise.name)
        assertEquals("Piernas", exercise.muscle)
        assertTrue(exercise.attribution.orEmpty().contains("Autor"))
        assertTrue(exercise.attribution.orEmpty().contains("Fotógrafo"))
        assertEquals("https://wger.de/media/example.png", exercise.imageUrl)
    }

    @Test fun ignoresExercisesWithoutSpanishTranslation() {
        val item = JSONObject("""{"id":7,"translations":[{"language":2,"name":"Squat"}]}""")
        assertNull(parseWgerExercise(item))
    }
}
