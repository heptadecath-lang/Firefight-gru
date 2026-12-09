package com.gru.firefight.world

/**
 * Static layout of one map. Validated on creation: every object lies inside the map,
 * ids are unique and no two footprints overlap.
 */
class VillageMap(val width: Float, val height: Float, source: List<MapObject>) {

    /** Sorted back to front (smallest x + y first) for the painter's algorithm. */
    val objects: List<MapObject> = source.sortedBy { it.x1 + it.y1 }

    init {
        val ids = HashSet<Int>()
        for (o in source) {
            require(ids.add(o.id)) { "Duplicate object id ${o.id}" }
            require(o.x0 >= 0f && o.y0 >= 0f && o.x1 <= width && o.y1 <= height) {
                "Object ${o.id} is outside the map"
            }
        }
        for (i in source.indices) {
            for (j in i + 1 until source.size) {
                require(!source[i].overlaps(source[j])) {
                    "Objects ${source[i].id} and ${source[j].id} overlap"
                }
            }
        }
    }
}
