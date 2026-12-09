package com.gru.firefight.world

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Line of sight and cover against the static map. A solid object blocks a sight line only when it
 * is taller than the sight ray at the place where the ray crosses it: a standing soldier sees over
 * a fence or a car, but not over a house.
 */
class Visibility(map: VillageMap) {
    private val solids: List<MapObject> = map.objects

    /** The solid object nearest to (ax, ay) on the segment towards (bx, by), or null when the line is clear. */
    fun firstBlocker(ax: Float, ay: Float, ah: Float, bx: Float, by: Float, bh: Float): MapObject? {
        val dx = bx - ax
        val dy = by - ay
        var best: MapObject? = null
        var bestT = Float.MAX_VALUE
        for (o in solids) {
            var t0 = 0f
            var t1 = 1f
            if (abs(dx) < EPS) {
                if (ax < o.x0 || ax > o.x1) continue
            } else {
                var tA = (o.x0 - ax) / dx
                var tB = (o.x1 - ax) / dx
                if (tA > tB) {
                    val s = tA
                    tA = tB
                    tB = s
                }
                t0 = max(t0, tA)
                t1 = min(t1, tB)
            }
            if (abs(dy) < EPS) {
                if (ay < o.y0 || ay > o.y1) continue
            } else {
                var tA = (o.y0 - ay) / dy
                var tB = (o.y1 - ay) / dy
                if (tA > tB) {
                    val s = tA
                    tA = tB
                    tB = s
                }
                t0 = max(t0, tA)
                t1 = min(t1, tB)
            }
            if (t0 > t1) continue
            val hA = ah + (bh - ah) * t0
            val hB = ah + (bh - ah) * t1
            if (min(hA, hB) < o.kind.height && t0 < bestT) {
                bestT = t0
                best = o
            }
        }
        return best
    }

    /** True when the segment from (ax, ay) at height ah to (bx, by) at height bh crosses no solid object. */
    fun clear(ax: Float, ay: Float, ah: Float, bx: Float, by: Float, bh: Float): Boolean =
        firstBlocker(ax, ay, ah, bx, by, bh) == null

    /** Eye height of a unit on the ground plane, in metres. */
    fun eyeHeight(type: UnitType): Float = if (type.isVehicle) VEHICLE_EYE else INFANTRY_EYE

    /** True when [observer] is within [SIGHT_RADIUS] of [target] and no solid object stands between them. */
    fun canSee(observer: GameUnit, target: GameUnit): Boolean {
        val dx = target.x - observer.x
        val dy = target.y - observer.y
        if (dx * dx + dy * dy > SIGHT_RADIUS * SIGHT_RADIUS) return false
        return clear(
            observer.x, observer.y, eyeHeight(observer.type),
            target.x, target.y, eyeHeight(target.type),
        )
    }

    /** True when a solid object of at least [COVER_MIN_HEIGHT] stands within [COVER_RANGE] of the point. */
    fun inCover(x: Float, y: Float): Boolean {
        for (o in solids) {
            if (o.kind.height < COVER_MIN_HEIGHT) continue
            val dx = max(o.x0 - x, max(0f, x - o.x1))
            val dy = max(o.y0 - y, max(0f, y - o.y1))
            if (hypot(dx, dy) <= COVER_RANGE) return true
        }
        return false
    }

    companion object {
        const val SIGHT_RADIUS = 30f
        const val COVER_RANGE = 1.0f
        const val COVER_MIN_HEIGHT = 1.0f
        /** Share of incoming damage that reaches a unit standing in cover. */
        const val COVER_DAMAGE_FACTOR = 0.5f
        const val INFANTRY_EYE = 1.6f
        const val VEHICLE_EYE = 2.2f
        private const val EPS = 1e-6f
    }
}
