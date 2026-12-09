package com.gru.firefight.world

/** Kinds of static map objects. [height] is the wall or roof height in metres; r, g, b is the base colour. */
enum class ObjectKind(val height: Float, val r: Float, val g: Float, val b: Float) {
    HOUSE(5f, 0.80f, 0.74f, 0.60f),
    FENCE(1.6f, 0.48f, 0.36f, 0.22f),
    CAR(1.4f, 0.30f, 0.34f, 0.38f),
    BARRIER(1.2f, 0.52f, 0.50f, 0.46f),
}
