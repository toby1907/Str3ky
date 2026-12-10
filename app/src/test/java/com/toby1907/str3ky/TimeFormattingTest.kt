package com.toby1907.str3ky

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormattingTest {
    @Test
    fun `formats sub-hour countdown as mm colon ss`() {
        assertEquals("30:45", formatMillisecondsToTimeString(1_845_000L))
    }

    @Test
    fun `formats over-hour countdown as h colon mm colon ss`() {
        assertEquals("1:20:45", formatMillisecondsToTimeString(4_845_000L))
    }
}
