package com.poswal.noor.core.model

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CityTest {
    @Test
    fun entriesAreValid() {
        assertEquals(Cities.all.size, Cities.all.map { it.id }.toSet().size)
        Cities.all.forEach {
            assertTrue(it.id, it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0)
            ZoneId.of(it.zoneId)
        }
    }

    @Test
    fun searchWorksInBothLanguages() {
        assertEquals("delhi", Cities.search(" delh ").single().id)
        assertEquals("delhi", Cities.search("दिल्ली").single().id)
        assertEquals(Cities.all.size, Cities.search("").size)
        assertTrue(Cities.search("zzzz").isEmpty())
    }

    @Test
    fun nearestHasADistanceLimit() {
        assertEquals("delhi", Cities.nearest(28.70, 77.10)?.id)
        assertNull(Cities.nearest(-40.0, -140.0))
    }
}
