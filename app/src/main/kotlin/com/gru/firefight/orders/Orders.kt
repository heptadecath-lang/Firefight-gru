package com.gru.firefight.orders

import com.gru.firefight.world.GameUnit
import com.gru.firefight.world.Point
import com.gru.firefight.world.Side
import com.gru.firefight.world.World
import kotlin.math.floor
import kotlin.math.hypot

/**
 * Turns taps and the order mode into unit orders. A tap on a friendly unit selects it. A tap on a
 * visible enemy orders fire at it. Any other tap carries out the current [mode] for the selected
 * unit or, when nothing is selected, for the whole squad. Used only on the GL thread.
 */
class Orders(private val world: World) {
    var mode: OrderType = OrderType.MOVE
        private set

    /** The unit the player tapped last, or null. Cleared when the unit dies. */
    var selected: GameUnit? = null
        private set

    fun setMode(m: OrderType) {
        mode = m
    }

    fun onTap(wx: Float, wy: Float) {
        if (selected?.alive == false) selected = null
        val friend = nearest(friends(), wx, wy, SELECT_RADIUS)
        if (friend != null) {
            selected = friend
            return
        }
        val fireMode = mode == OrderType.FIRE || mode == OrderType.SUPPRESS
        val enemy = nearest(visibleEnemies(), wx, wy, if (fireMode) FIRE_RADIUS else TARGET_RADIUS)
        if (enemy != null) {
            fire(enemy, mode == OrderType.SUPPRESS)
            return
        }
        when (mode) {
            OrderType.MOVE -> move(wx, wy)
            OrderType.OCCUPY -> occupy(wx, wy)
            OrderType.FIRE, OrderType.SUPPRESS -> {}
            OrderType.RETREAT -> retreat()
        }
    }

    private fun friends(): List<GameUnit> =
        world.units.filter { it.alive && it.side == Side.FRIENDLY }

    private fun visibleEnemies(): List<GameUnit> =
        world.units.filter { it.alive && it.side == Side.ENEMY && world.isVisibleTo(Side.FRIENDLY, it) }

    /** The units an order applies to: the selected one, or the whole squad. */
    private fun subjects(): List<GameUnit> = selected?.takeIf { it.alive }?.let { listOf(it) } ?: friends()

    private fun nearest(list: List<GameUnit>, x: Float, y: Float, radius: Float): GameUnit? =
        list.filter { hypot(it.x - x, it.y - y) <= radius }
            .minByOrNull { hypot(it.x - x, it.y - y) }

    private fun fire(target: GameUnit, suppress: Boolean) {
        for (u in subjects()) {
            u.clearOrders()
            u.assignedTargetId = target.id
            u.suppressing = suppress
        }
    }

    private fun move(wx: Float, wy: Float) {
        val s = selected?.takeIf { it.alive }
        if (s == null) {
            for (u in friends()) u.clearOrders()
            world.orderMove(wx, wy)
        } else {
            s.clearOrders()
            walk(s, wx, wy)
        }
    }

    /** Each unit goes to a different cover cell near the point; units without one walk to the point. */
    private fun occupy(wx: Float, wy: Float) {
        val taken = ArrayList<Point>()
        for (u in subjects()) {
            u.clearOrders()
            val cell = coverNear(u.type.isVehicle, wx, wy, taken)
            if (cell != null) {
                taken.add(cell)
                walk(u, cell.x, cell.y)
            } else {
                walk(u, wx, wy)
            }
        }
    }

    private fun retreat() {
        val s = selected?.takeIf { it.alive }
        if (s == null) {
            for (u in friends()) {
                u.clearOrders()
                u.retreating = true
            }
            world.orderMove(RALLY_X, RALLY_Y)
        } else {
            s.clearOrders()
            s.retreating = true
            walk(s, RALLY_X, RALLY_Y)
        }
    }

    private fun coverNear(vehicle: Boolean, x: Float, y: Float, taken: List<Point>): Point? {
        val pf = world.pathfinder
        val vis = world.visibility
        val ci = floor(x).toInt()
        val cj = floor(y).toInt()
        var best: Point? = null
        var bestD = Float.MAX_VALUE
        for (dj in -OCCUPY_RADIUS..OCCUPY_RADIUS) {
            for (di in -OCCUPY_RADIUS..OCCUPY_RADIUS) {
                val cx = ci + di + 0.5f
                val cy = cj + dj + 0.5f
                if (!pf.isFree(cx, cy, vehicle) || !vis.inCover(cx, cy)) continue
                if (taken.any { hypot(it.x - cx, it.y - cy) < CELL_SPACING }) continue
                val d = hypot(cx - x, cy - y)
                if (d < bestD) {
                    bestD = d
                    best = Point(cx, cy)
                }
            }
        }
        return best
    }

    private fun walk(u: GameUnit, x: Float, y: Float) {
        val gx = x.coerceIn(0.5f, world.map.width - 0.5f)
        val gy = y.coerceIn(0.5f, world.map.height - 0.5f)
        val path = world.pathfinder.findPath(u.x, u.y, gx, gy, u.type.isVehicle)
        if (path != null) u.setPath(path) else u.stop()
    }

    private companion object {
        const val SELECT_RADIUS = 1.2f
        const val TARGET_RADIUS = 1.5f
        const val FIRE_RADIUS = 6f
        const val OCCUPY_RADIUS = 4
        const val CELL_SPACING = 1.5f
        /** Rally point for retreat, on the open ground where the squad starts. */
        const val RALLY_X = 22f
        const val RALLY_Y = 5f
    }
}
