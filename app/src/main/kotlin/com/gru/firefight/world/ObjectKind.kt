package com.gru.firefight.world

/**
 * Kinds of static map objects. [height] is the wall or roof height in metres; r, g, b is the base
 * colour; [maxHp] is how much damage an object takes before it is destroyed.
 */
enum class ObjectKind(val height: Float, val r: Float, val g: Float, val b: Float, val maxHp: Float) {
    HOUSE(5f, 0.80f, 0.74f, 0.60f, 400f),
    FENCE(1.6f, 0.48f, 0.36f, 0.22f, 60f),
    CAR(1.4f, 0.30f, 0.34f, 0.38f, 150f),
    BARRIER(1.2f, 0.52f, 0.50f, 0.46f, 150f),
}
