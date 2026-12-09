package com.gru.firefight.world

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * A* on a grid of 1 m cells. Infantry use the cells covered by map objects as walls.
 * Vehicles use the same walls grown by one cell, so they keep clear of fences and houses.
 */
class Pathfinder(map: VillageMap) {
    private val cols = ceil(map.width).toInt()
    private val rows = ceil(map.height).toInt()
    private val infantryBlocked = BooleanArray(cols * rows)
    private val vehicleBlocked = BooleanArray(cols * rows)

    init {
        for (o in map.objects) markRect(infantryBlocked, o)
        for (j in 0 until rows) {
            for (i in 0 until cols) {
                if (!infantryBlocked[j * cols + i]) continue
                for (dj in -1..1) {
                    for (di in -1..1) {
                        val ni = i + di
                        val nj = j + dj
                        if (ni in 0 until cols && nj in 0 until rows) vehicleBlocked[nj * cols + ni] = true
                    }
                }
            }
        }
    }

    fun isFree(x: Float, y: Float, vehicle: Boolean): Boolean {
        val i = floor(x).toInt()
        val j = floor(y).toInt()
        if (i !in 0 until cols || j !in 0 until rows) return false
        return !grid(vehicle)[j * cols + i]
    }

    /** Returns cell-centre waypoints from (sx, sy) to (tx, ty), or null when no route exists. */
    fun findPath(sx: Float, sy: Float, tx: Float, ty: Float, vehicle: Boolean): List<Point>? {
        val blocked = grid(vehicle)
        val start = cellIndex(sx, sy)
        val goal = nearestFree(cellIndex(tx, ty), blocked) ?: return null
        if (start == goal) return emptyList()

        val n = cols * rows
        val g = FloatArray(n) { Float.MAX_VALUE }
        val parent = IntArray(n) { -1 }
        val closed = BooleanArray(n)
        val open = PriorityQueue<Node>(compareBy<Node> { it.f })
        g[start] = 0f
        open.add(Node(start, heuristic(start, goal)))

        while (open.isNotEmpty()) {
            val cur = open.poll().index
            if (cur == goal) break
            if (closed[cur]) continue
            closed[cur] = true
            val ci = cur % cols
            val cj = cur / cols
            for (dj in -1..1) {
                for (di in -1..1) {
                    if (di == 0 && dj == 0) continue
                    val ni = ci + di
                    val nj = cj + dj
                    if (ni !in 0 until cols || nj !in 0 until rows) continue
                    val next = nj * cols + ni
                    if (blocked[next] || closed[next]) continue
                    val diagonal = di != 0 && dj != 0
                    if (diagonal && (blocked[cj * cols + ni] || blocked[nj * cols + ci])) continue
                    val ng = g[cur] + if (diagonal) SQRT2 else 1f
                    if (ng < g[next]) {
                        g[next] = ng
                        parent[next] = cur
                        open.add(Node(next, ng + heuristic(next, goal)))
                    }
                }
            }
        }
        if (parent[goal] == -1) return null

        val cells = ArrayList<Int>()
        var c = goal
        while (c != start) {
            cells.add(c)
            c = parent[c]
        }
        cells.reverse()
        return cells.map { Point(it % cols + 0.5f, it / cols + 0.5f) }
    }

    private fun grid(vehicle: Boolean) = if (vehicle) vehicleBlocked else infantryBlocked

    private fun cellIndex(x: Float, y: Float): Int {
        val i = floor(x).toInt().coerceIn(0, cols - 1)
        val j = floor(y).toInt().coerceIn(0, rows - 1)
        return j * cols + i
    }

    private fun nearestFree(center: Int, blocked: BooleanArray): Int? {
        val ci = center % cols
        val cj = center / cols
        for (r in 0..MAX_SEARCH) {
            for (dj in -r..r) {
                for (di in -r..r) {
                    if (max(abs(di), abs(dj)) != r) continue
                    val ni = ci + di
                    val nj = cj + dj
                    if (ni !in 0 until cols || nj !in 0 until rows) continue
                    val idx = nj * cols + ni
                    if (!blocked[idx]) return idx
                }
            }
        }
        return null
    }

    private fun heuristic(a: Int, b: Int): Float {
        val dx = abs(a % cols - b % cols).toFloat()
        val dy = abs(a / cols - b / cols).toFloat()
        return max(dx, dy) + (SQRT2 - 1f) * min(dx, dy)
    }

    private fun markRect(grid: BooleanArray, o: MapObject) {
        val i0 = max(0, floor(o.x0).toInt())
        val i1 = min(cols - 1, ceil(o.x1).toInt() - 1)
        val j0 = max(0, floor(o.y0).toInt())
        val j1 = min(rows - 1, ceil(o.y1).toInt() - 1)
        for (j in j0..j1) {
            for (i in i0..i1) grid[j * cols + i] = true
        }
    }

    private class Node(val index: Int, val f: Float)

    private companion object {
        val SQRT2 = sqrt(2f)
        const val MAX_SEARCH = 8
    }
}
