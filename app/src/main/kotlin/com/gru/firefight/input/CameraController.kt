package com.gru.firefight.input

import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewConfiguration
import com.gru.firefight.gfx.Camera
import kotlin.math.hypot

/**
 * One finger drags the map, two fingers pinch-zoom and drag, a short touch is a tap.
 * Touch events arrive on the UI thread and are forwarded to the GL thread, which owns the camera.
 */
class CameraController(
    private val surface: GLSurfaceView,
    private val camera: Camera,
    private val onTap: (screenX: Float, screenY: Float) -> Unit
) {
    private val slop = ViewConfiguration.get(surface.context).scaledTouchSlop.toFloat()
    private val scaleDetector = ScaleGestureDetector(
        surface.context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                val fx = detector.focusX
                val fy = detector.focusY
                surface.queueEvent { camera.zoomAt(factor, fx, fy) }
                return true
            }
        }
    )

    private var startX = 0f
    private var startY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var downTime = 0L
    private var moved = false
    private var multi = false

    fun onTouch(e: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(e)

        val skip = if (e.actionMasked == MotionEvent.ACTION_POINTER_UP) e.actionIndex else -1
        var sumX = 0f
        var sumY = 0f
        var n = 0
        for (i in 0 until e.pointerCount) {
            if (i == skip) continue
            sumX += e.getX(i)
            sumY += e.getY(i)
            n++
        }
        if (n == 0) return true
        val cx = sumX / n
        val cy = sumY / n

        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = cx; startY = cy
                lastX = cx; lastY = cy
                downTime = e.eventTime
                moved = false
                multi = false
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                multi = true
                lastX = cx; lastY = cy
            }
            MotionEvent.ACTION_MOVE -> {
                if (multi || hypot(cx - startX, cy - startY) > slop) moved = true
                if (moved) {
                    val dx = cx - lastX
                    val dy = cy - lastY
                    if (dx != 0f || dy != 0f) surface.queueEvent { camera.panByScreen(dx, dy) }
                }
                lastX = cx; lastY = cy
            }
            MotionEvent.ACTION_UP -> {
                if (!moved && !multi && e.eventTime - downTime < TAP_MAX_MS) {
                    val x = e.x
                    val y = e.y
                    surface.queueEvent { onTap(x, y) }
                }
            }
        }
        return true
    }

    companion object {
        private const val TAP_MAX_MS = 400L
    }
}
