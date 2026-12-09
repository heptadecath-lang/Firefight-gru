package com.gru.firefight.world

/** Axis-aligned footprint of a static object on the ground plane, in metres. */
data class MapObject(
    val id: Int,
    val kind: ObjectKind,
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float,
) {
    init {
        require(x1 > x0 && y1 > y0) { "Object $id has an empty footprint" }
    }

    fun overlaps(other: MapObject): Boolean =
        x0 < other.x1 && other.x0 < x1 && y0 < other.y1 && other.y0 < y1
}
