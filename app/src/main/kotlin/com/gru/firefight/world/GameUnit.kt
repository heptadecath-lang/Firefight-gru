package com.gru.firefight.world

import com.gru.firefight.render.sprites.Direction
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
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

    /** Direction of travel in radians, 0 is east. Vehicle armour is measured from it. */
    var heading = 0f
        private set

    var hp = type.hp
        private set

    /** 0 is calm, 1 is pinned down. Grows with incoming fire and decays over time. */
    var suppression = 0f
        private set

    var ammo = Weapons.of(type).ammo
        private set

    /** Seconds until the next shot is allowed. */
    var cooldown = 0f
        private set

    /** True while the unit stands next to solid cover; refreshed by [World] every frame. */
    var inCover = false
        internal set

    /** Enemy the unit was ordered to shoot; cleared by any other order. */
    var assignedTargetId: Int? = null
        internal set

    /** True when the fire order was "suppress": shots add double suppression. */
    var suppressing = false
        internal set

    /** True after a retreat order: the unit moves to the rally point and does not fire. */
    var retreating = false
        internal set

    val alive: Boolean get() = hp > 0f

    /** Share of incoming damage that reaches the unit, from cover alone. */
    val damageMultiplier: Float get() = if (inCover) Visibility.COVER_DAMAGE_FACTOR else 1f

    private val path = ArrayDeque<Point>()

    val isMoving: Boolean get() = path.isNotEmpty()

    fun setPath(points: List<Point>) {
        path.clear()
        path.addAll(points)
    }

    fun stop() = path.clear()

    /** Forgets fire, suppression and retreat orders. Called before every new order. */
    fun clearOrders() {
        assignedTargetId = null
        suppressing = false
        retreating = false
    }

    /** Moves along the current path at the unit's speed and turns it towards the movement. */
    fun update(dt: Float) {
        if (!alive) return
        var budget = type.speed * dt
        while (budget > 0f) {
            val next = path.firstOrNull() ?: return
            val dx = next.x - x
            val dy = next.y - y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist > 1e-4f) {
                facing = Direction.fromVector(dx, dy)
                heading = atan2(dy, dx)
            }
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

    /** Records a shot fired with [w]: uses one round and starts the reload, longer when suppressed. */
    fun spend(w: Weapon) {
        ammo--
        cooldown = w.interval * (1f + suppression)
    }

    fun tickCooldown(dt: Float) {
        cooldown = max(0f, cooldown - dt)
    }

    fun decaySuppression(dt: Float) {
        suppression = max(0f, suppression - SUPPRESSION_DECAY * dt)
    }

    fun addSuppression(amount: Float) {
        suppression = min(1f, suppression + amount)
    }

    /** Applies a hit from a shot fired from (fx, fy). Cover and vehicle armour reduce the damage. */
    fun takeHit(damage: Float, fx: Float, fy: Float) {
        var k = damageMultiplier
        if (type.isVehicle) k *= armorFactor(fx, fy)
        hp -= damage * k
        addSuppression(SUPPRESSION_ON_HIT)
        if (!alive) {
            stop()
            clearOrders()
        }
    }

    /** Front armour takes the least damage, rear the most. The shot comes from the direction of (fx, fy). */
    private fun armorFactor(fx: Float, fy: Float): Float {
        var d = atan2(fy - y, fx - x) - heading
        while (d > PI_F) d -= TWO_PI
        while (d < -PI_F) d += TWO_PI
        val a = abs(d)
        return when {
            a < FRONT_LIMIT -> 0.5f
            a < SIDE_LIMIT -> 0.8f
            else -> 1f
        }
    }

    private companion object {
        const val PI_F = 3.1415927f
        const val TWO_PI = 6.2831855f
        const val FRONT_LIMIT = 1.0471976f
        const val SIDE_LIMIT = 2.0943952f
        const val SUPPRESSION_ON_HIT = 0.35f
        const val SUPPRESSION_DECAY = 0.3f
    }
}
