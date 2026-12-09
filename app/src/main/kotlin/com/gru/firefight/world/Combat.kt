package com.gru.firefight.world

import kotlin.math.hypot
import kotlin.random.Random

/**
 * Fire, suppression and the enemy AI. A unit shoots at its assigned target when it can see it, or
 * else at the nearest enemy it can see, preferring one with a clear line. When the target is hidden
 * behind a wall, a unit with a structure weapon (RPG-7, T-72) fires at that wall. Enemies take cover
 * when pinned, shoot from cover and advance when nothing is in clear view. Retreating units do not fire.
 */
class Combat(private val world: World, private val random: Random = Random.Default) {
    private var decisionTimer = 0f

    fun tick(dt: Float) {
        for (u in world.units) {
            if (!u.alive) continue
            u.tickCooldown(dt)
            u.decaySuppression(dt)
        }
        decisionTimer += dt
        if (decisionTimer >= DECISION_INTERVAL) {
            decisionTimer = 0f
            for (u in world.units) if (u.alive && u.side == Side.ENEMY) decide(u)
        }
        for (u in world.units) if (u.alive) shoot(u)
    }

    private fun eye(u: GameUnit): Float = world.visibility.eyeHeight(u.type)

    private fun shoot(s: GameUnit) {
        if (s.cooldown > 0f || s.ammo <= 0 || s.retreating) return
        val w = Weapons.of(s.type)
        val target = assignedTarget(s, w.range) ?: nearestVisibleEnemy(s, w.range) ?: return
        val vis = world.visibility
        if (vis.clear(s.x, s.y, eye(s), target.x, target.y, eye(target))) {
            fireAtUnit(s, target, w)
        } else if (w.structureDamage > 0f) {
            val blocker = vis.firstBlocker(s.x, s.y, eye(s), target.x, target.y, eye(target)) ?: return
            s.spend(w)
            world.damageObject(blocker.id, w.structureDamage)
        }
    }

    /** The unit's ordered target, if it is still alive, visible and within [range]. */
    private fun assignedTarget(s: GameUnit, range: Float): GameUnit? {
        val id = s.assignedTargetId ?: return null
        val t = world.unitById(id) ?: return null
        if (!t.alive || t.side == s.side || !world.isVisibleTo(s.side, t)) return null
        return if (hypot(t.x - s.x, t.y - s.y) <= range) t else null
    }

    private fun fireAtUnit(s: GameUnit, t: GameUnit, w: Weapon) {
        s.spend(w)
        val d = hypot(t.x - s.x, t.y - s.y)
        val cover = if (t.inCover) COVER_HIT_FACTOR else 1f
        val p = w.accuracy * (1f - 0.5f * d / w.range) * (1f - 0.7f * s.suppression) * cover
        val sup = w.suppression * if (s.suppressing) 2f else 1f
        if (random.nextFloat() < p) {
            t.takeHit(w.damage, s.x, s.y)
            t.addSuppression(sup)
        } else {
            t.addSuppression(sup * 0.5f)
        }
    }

    /** The enemy the unit can see within [range], preferring one with a clear line of fire. */
    private fun nearestVisibleEnemy(s: GameUnit, range: Float): GameUnit? {
        val vis = world.visibility
        var best: GameUnit? = null
        var bestScore = Float.MAX_VALUE
        for (t in world.units) {
            if (!t.alive || t.side == s.side) continue
            val d = hypot(t.x - s.x, t.y - s.y)
            if (d > range) continue
            if (!world.isVisibleTo(s.side, t)) continue
            val clear = vis.clear(s.x, s.y, eye(s), t.x, t.y, eye(t))
            val score = d + if (clear) 0f else HIDDEN_PENALTY
            if (score < bestScore) {
                bestScore = score
                best = t
            }
        }
        return best
    }

    private fun hasClearTarget(e: GameUnit, range: Float): Boolean {
        val t = nearestVisibleEnemy(e, range) ?: return false
        return world.visibility.clear(e.x, e.y, eye(e), t.x, t.y, eye(t))
    }

    private fun decide(e: GameUnit) {
        if (e.isMoving && e.suppression < PINNED) return
        if (e.suppression >= PINNED && !e.inCover) {
            seekCover(e)
            return
        }
        if (e.isMoving) return
        if (!hasClearTarget(e, Weapons.of(e.type).range)) advance(e)
    }

    /** Moves to the nearest free cell that stands in cover within [COVER_SEARCH] metres. */
    private fun seekCover(e: GameUnit) {
        val veh = e.type.isVehicle
        val pf = world.pathfinder
        val ci = kotlin.math.floor(e.x).toInt()
        val cj = kotlin.math.floor(e.y).toInt()
        var best: Point? = null
        var bestD = Float.MAX_VALUE
        for (dj in -COVER_SEARCH..COVER_SEARCH) {
            for (di in -COVER_SEARCH..COVER_SEARCH) {
                val cx = ci + di + 0.5f
                val cy = cj + dj + 0.5f
                if (!pf.isFree(cx, cy, veh) || !world.visibility.inCover(cx, cy)) continue
                val d = hypot(cx - e.x, cy - e.y)
                if (d < bestD) {
                    bestD = d
                    best = Point(cx, cy)
                }
            }
        }
        val b = best ?: return
        val path = pf.findPath(e.x, e.y, b.x, b.y, veh) ?: return
        e.setPath(path)
    }

    /** Advances towards the nearest friendly unit, stopping [STANDOFF] metres short of it. */
    private fun advance(e: GameUnit) {
        var target: GameUnit? = null
        var bestD = Float.MAX_VALUE
        for (f in world.units) {
            if (!f.alive || f.side != Side.FRIENDLY) continue
            val d = hypot(f.x - e.x, f.y - e.y)
            if (d < bestD) {
                bestD = d
                target = f
            }
        }
        val t = target ?: return
        if (bestD <= STANDOFF) return
        val k = (bestD - STANDOFF) / bestD
        val gx = e.x + (t.x - e.x) * k
        val gy = e.y + (t.y - e.y) * k
        val path = world.pathfinder.findPath(e.x, e.y, gx, gy, e.type.isVehicle) ?: return
        e.setPath(path)
    }

    private companion object {
        const val DECISION_INTERVAL = 0.5f
        const val PINNED = 0.5f
        const val COVER_SEARCH = 10
        const val STANDOFF = 12f
        const val COVER_HIT_FACTOR = 0.6f
        const val HIDDEN_PENALTY = 1000f
    }
}
