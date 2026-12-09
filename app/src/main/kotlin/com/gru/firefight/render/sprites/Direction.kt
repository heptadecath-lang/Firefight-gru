package com.gru.firefight.render.sprites

import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * Compass direction of a unit on the map. Angles are measured clockwise from north.
 * Map axes: x = east, y = north.
 */
enum class Direction(val degrees: Float) {
    N(0f), NE(45f), E(90f), SE(135f), S(180f), SW(225f), W(270f), NW(315f);

    /**
     * Sprite files are drawn from the camera side (see docs/SPRITES.md):
     * a unit facing [this] is drawn with the file of the opposite direction.
     */
    fun opposite(): Direction = values()[(ordinal + 4) % 8]

    companion object {
        fun fromAngle(degrees: Float): Direction {
            val normalized = ((degrees % 360f) + 360f) % 360f
            return values()[(normalized / 45f).roundToInt() % 8]
        }

        /** dx = east component, dy = north component. Zero vector is rejected. */
        fun fromVector(dx: Float, dy: Float): Direction {
            require(dx != 0f || dy != 0f) { "Zero vector has no direction" }
            val angle = Math.toDegrees(atan2(dx.toDouble(), dy.toDouble())).toFloat()
            return fromAngle(angle)
        }
    }
}
