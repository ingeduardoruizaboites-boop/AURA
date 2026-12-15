package com.aura.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatModeTest {

    @Test
    fun has_three_values() {
        assertEquals(3, RepeatMode.values().size)
    }

    @Test
    fun values_are_off_all_one_in_order() {
        assertEquals(RepeatMode.OFF, RepeatMode.values()[0])
        assertEquals(RepeatMode.ALL, RepeatMode.values()[1])
        assertEquals(RepeatMode.ONE, RepeatMode.values()[2])
    }

    @Test
    fun valueOf_roundtrip() {
        assertEquals(RepeatMode.OFF, RepeatMode.valueOf("OFF"))
        assertEquals(RepeatMode.ALL, RepeatMode.valueOf("ALL"))
        assertEquals(RepeatMode.ONE, RepeatMode.valueOf("ONE"))
    }
}
