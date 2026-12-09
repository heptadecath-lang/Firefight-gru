package com.gru.firefight.world

import com.gru.firefight.render.sprites.Direction
import kotlin.math.sqrt

/** One soldier or vehicle on the map. Positions are in metres on the ground plane. */
class GameUnit(
    val id: Int,
    val type: UnitType,
    startX: Float,
    startY: Float,
    val side: Side = Side.FRIENDLY,
) {
    var x = startX
        private set
    var y = startY
        private set
    var facing = Direction.N
        private set

    /** True while the unit stands next to solid cover; refreshed by [World] every frame. */
    var inCover = false
        internal set

    /** Share of incoming damage that reaches the unit. */
    val damageMultiplier: Float get() = if (inCover) Visibility.COVER_DAMAGE_FACTOR else 1f

    private val path = ArrayDeque<Point>()

    val isMoving: Boolean get() = path.isNotEmpty()

    fun setPath(points: List<Point>) {
        path.clear()
        path.addAll(points)
    }

    fun stop() = path.clear()

    /** Moves along the current path at the unit's speed and turns it towards the movement. */
    fun update(dt: Float) {
        var budget = type.speed * dt
        while (budget > 0f) {
            val next = path.firstOrNull() ?: return
            val dx = next.x - x
            val dy = next.y - y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist > 1e-4f) facing = Direction.fromVector(dx, dy)
            if (dist <= budget) {
                x = next.x
                y = next.y
                budget -= dist
                path.removeFirst()
            } else {
                val k = budget / dist
                x += dx * k
                y += dy * k
                return
            }
        }
    }
}
