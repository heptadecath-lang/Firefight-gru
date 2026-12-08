package com.gru.firefight.gfx

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Isometric camera: yaw 45 degrees, pitch [PITCH_DEG] degrees above the ground plane.
 * World: x/y ground plane in metres, z up. Screen: pixels, origin top-left.
 * Only used from the GL thread.
 */
class Camera {
    var viewW = 1f
        private set
    var viewH = 1f
        private set
    var centerX = 0f
        private set
    var centerY = 0f
        private set
    var zoom = DEFAULT_ZOOM
        private set
    private var mapW = 1f
    private var mapH = 1f

    fun setViewport(w: Int, h: Int) {
        viewW = max(1, w).toFloat()
        viewH = max(1, h).toFloat()
    }

    fun setMap(width: Float, height: Float) {
        mapW = width
        mapH = height
        centerX = width / 2f
        centerY = height / 2f
    }

    private fun viewU(wx: Float, wy: Float) = (wx - wy) * K
    private fun viewV(wx: Float, wy: Float, wz: Float) = (wx + wy) * K * SIN_P - wz * COS_P

    fun screenX(wx: Float, wy: Float): Float = viewW * 0.5f + (viewU(wx, wy) - viewU(centerX, centerY)) * zoom

    fun screenY(wx: Float, wy: Float, wz: Float): Float =
        viewH * 0.5f + (viewV(wx, wy, wz) - viewV(centerX, centerY, 0f)) * zoom

    /** Converts a screen point to the ground plane (z = 0). */
    fun screenToWorld(sx: Float, sy: Float, out: FloatArray) {
        val u = (sx - viewW * 0.5f) / zoom + viewU(centerX, centerY)
        val v = (sy - viewH * 0.5f) / zoom + viewV(centerX, centerY, 0f)
        val a = u / K
        val b = v / (K * SIN_P)
        out[0] = (a + b) * 0.5f
        out[1] = (b - a) * 0.5f
    }

    /** Drags the map so the point under the finger follows it. */
    fun panByScreen(dx: Float, dy: Float) {
        val t = tmp
        screenToWorld(viewW * 0.5f - dx, viewH * 0.5f - dy, t)
        centerX = t[0]
        centerY = t[1]
        clampCenter()
    }

    /** Multiplies the zoom keeping the world point under (fx, fy) fixed. */
    fun zoomAt(factor: Float, fx: Float, fy: Float) {
        val before = FloatArray(2)
        screenToWorld(fx, fy, before)
        zoom = min(MAX_ZOOM, max(MIN_ZOOM, zoom * factor))
        val after = FloatArray(2)
        screenToWorld(fx, fy, after)
        centerX += before[0] - after[0]
        centerY += before[1] - after[1]
        clampCenter()
    }

    /** Writes the ground-plane bounding box of the screen into out as minX, minY, maxX, maxY. */
    fun visibleBounds(out: FloatArray) {
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        val t = tmp
        for (i in 0 until 4) {
            screenToWorld(if (i == 1 || i == 2) viewW else 0f, if (i >= 2) viewH else 0f, t)
            minX = min(minX, t[0]); maxX = max(maxX, t[0])
            minY = min(minY, t[1]); maxY = max(maxY, t[1])
        }
        out[0] = minX; out[1] = minY; out[2] = maxX; out[3] = maxY
    }

    private fun clampCenter() {
        centerX = min(mapW, max(0f, centerX))
        centerY = min(mapH, max(0f, centerY))
    }

    private val tmp = FloatArray(2)

    companion object {
        const val PITCH_DEG = 45.0
        const val MIN_ZOOM = 14f
        const val MAX_ZOOM = 90f
        const val DEFAULT_ZOOM = 34f
        private val K = cos(PI / 4.0).toFloat()
        private val SIN_P = sin(Math.toRadians(PITCH_DEG)).toFloat()
        private val COS_P = cos(Math.toRadians(PITCH_DEG)).toFloat()
    }
}
