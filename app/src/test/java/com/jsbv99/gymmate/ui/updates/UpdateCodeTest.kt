package com.jsbv99.gymmate.ui.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateCodeTest {
    @Test fun acceptsOnlyNumberedReleaseTags() {
        assertEquals(3L, updateCode("gymmate-v3"))
        assertNull(updateCode("prueba-1.0"))
        assertNull(updateCode("gymmate-v0"))
        assertNull(updateCode("gymmate-v3-extra"))
        assertNull(updateCode("gymmate-v999999999999999999999"))
    }
}
