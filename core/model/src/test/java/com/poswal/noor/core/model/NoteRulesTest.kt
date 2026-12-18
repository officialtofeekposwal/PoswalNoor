package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class NoteRulesTest {
    @Test
    fun cleanTrimsAndReturnsNullForBlank() {
        assertEquals("hi", NoteRules.clean("  hi  "))
        assertNull(NoteRules.clean(""))
        assertNull(NoteRules.clean("   \n\t  "))
    }

    @Test
    fun cleanAccepts2000CharsAndRejects2001Chars() {
        val exact = "a".repeat(2000)
        assertEquals(exact, NoteRules.clean(exact))
        assertThrows(IllegalArgumentException::class.java) {
            NoteRules.clean("a".repeat(2001))
        }
    }
}
