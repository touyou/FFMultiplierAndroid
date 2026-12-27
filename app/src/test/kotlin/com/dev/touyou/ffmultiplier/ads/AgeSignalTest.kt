package com.dev.touyou.ffmultiplier.ads

import org.junit.Assert.assertEquals
import org.junit.Test

class AgeSignalTest {
    @Test
    fun `18 歳未満と分かった人だけ広告を止める`() {
        val expected = mapOf(0 to true, 13 to true, 16 to true, 18 to false, null to false)
        assertEquals(expected, expected.mapValues { (ageLower, _) -> isMinor(ageLower) })
    }
}
