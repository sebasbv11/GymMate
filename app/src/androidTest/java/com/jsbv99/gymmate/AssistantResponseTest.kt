package com.jsbv99.gymmate

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jsbv99.gymmate.data.exercises.exerciseSamples
import com.jsbv99.gymmate.ui.screens.routines.parseAssistantResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AssistantResponseTest {
    @Test fun acceptsCatalogAndRejectsInventedAndExcessiveExercises() {
        val valid = """{"mensaje":"Lista","nombre":"Sesión","ejercicios":[{"id":"sentadilla","series":3,"repeticiones":12}]}"""
        assertEquals("sentadilla", parseAssistantResponse(valid, exerciseSamples).second!!.exercises.single().exercise.id)
        assertThrows(Exception::class.java) { parseAssistantResponse(valid.replace("sentadilla", "inventado"), exerciseSamples) }
        assertThrows(Exception::class.java) { parseAssistantResponse(valid.replace("\"series\":3", "\"series\":7"), exerciseSamples) }
    }
}
