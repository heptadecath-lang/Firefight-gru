package com.gru.firefight.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class VillageLayoutTest {

    @Test
    fun buildProducesValidMapWithoutOverlaps() {
        val map = VillageLayout.build()

        assertEquals(map.objects.size, map.objects.map { it.id }.toSet().size)
        for (i in map.objects.indices) {
            for (j in i + 1 until map.objects.size) {
                assertFalse(
                    "Objects ${map.objects[i].id} and ${map.objects[j].id} overlap",
                    map.objects[i].overlaps(map.objects[j]),
                )
            }
        }
    }
}
