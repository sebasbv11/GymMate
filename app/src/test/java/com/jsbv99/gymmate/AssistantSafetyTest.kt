package com.jsbv99.gymmate

import com.jsbv99.gymmate.ui.screens.routines.mentionsHealth
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantSafetyTest {
    @Test fun detectsCommonHealthTerms() {
        assertTrue(mentionsHealth("Tengo dolor en la rodilla"))
        assertTrue(mentionsHealth("tuve una lesión"))
        assertFalse(mentionsHealth("Quiero entrenar piernas con mancuernas"))
    }
}
