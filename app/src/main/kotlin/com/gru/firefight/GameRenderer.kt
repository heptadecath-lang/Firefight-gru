package com.gru.firefight

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.os.SystemClock
import android.util.Log
import com.gru.firefight.gfx.Camera
import com.gru.firefight.gfx.ProceduralTextures
import com.gru.firefight.gfx.SpriteBatch
import com.gru.firefight.gfx.Texture
import com.gru.firefight.world.MapRenderer
import com.gru.firefight.world.VillageLayout
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class GameRenderer(private val camera: Camera) : GLSurfaceView.Renderer {
    private lateinit var batch: SpriteBatch
    private lateinit var groundTexture: Texture
    private lateinit var ringTexture: Texture
    private lateinit var mapRenderer: MapRenderer

    private val bounds = FloatArray(4)
    private val point = FloatArray(2)

    private var markerX = 0f
    private var markerY = 0f
    private var markerAge = MARKER_LIFETIME

    private var lastNanos = 0L
    private var fpsFrames = 0
    private var fpsStart = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.07f, 0.09f, 0.06f, 1f)
        batch = SpriteBatch()
        batch.create()
        val ground = ProceduralTextures.groundAtlas()
        groundTexture = Texture.fromBitmap(ground)
        ground.recycle()
        val ring = ProceduralTextures.ring()
        ringTexture = Texture.fromBitmap(ring, mipmaps = false)
        ring.recycle()
        mapRenderer = MapRenderer(VillageLayout.build())
        mapRenderer.createTexture()
        camera.setMap(GameConfig.MAP_WIDTH, GameConfig.MAP_HEIGHT)
        lastNanos = 0L
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        camera.setViewport(width, height)
    }

    /** Called on the GL thread with the screen position of a tap. */
    fun onTap(screenX: Float, screenY: Float) {
        camera.screenToWorld(screenX, screenY, point)
        markerX = min(GameConfig.MAP_WIDTH, max(0f, point[0]))
        markerY = min(GameConfig.MAP_HEIGHT, max(0f, point[1]))
        markerAge = 0f
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = if (lastNanos == 0L) 0f else min(0.1f, (now - lastNanos) / 1e9f)
        lastNanos = now
        markerAge += dt

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
        batch.begin(camera.viewW, camera.viewH)
        drawGround()
        mapRenderer.draw(batch, camera, bounds)
        drawMarker()
        batch.end()
        trackFps()
    }

    private fun drawGround() {
        camera.visibleBounds(bounds)
        val t = GameConfig.GROUND_TILE
        val i0 = max(0, floor(bounds[0] / t).toInt())
        val j0 = max(0, floor(bounds[1] / t).toInt())
        val i1 = min(ceil(GameConfig.MAP_WIDTH / t).toInt(), ceil(bounds[2] / t).toInt())
        val j1 = min(ceil(GameConfig.MAP_HEIGHT / t).toInt(), ceil(bounds[3] / t).toInt())
        val eps = 0.5f / ProceduralTextures.ATLAS_SIZE
        for (j in j0 until j1) {
            for (i in i0 until i1) {
                val x0 = i * t
                val y0 = j * t
                val x1 = x0 + t
                val y1 = y0 + t
                val variant = (i * 73856093 xor j * 19349663) ushr 4 and 3
                val u0 = (variant and 1) * 0.5f + eps
                val v0 = (variant shr 1) * 0.5f + eps
                batch.quad(
                    groundTexture,
                    camera.screenX(x0, y0), camera.screenY(x0, y0, 0f),
                    camera.screenX(x1, y0), camera.screenY(x1, y0, 0f),
                    camera.screenX(x1, y1), camera.screenY(x1, y1, 0f),
                    camera.screenX(x0, y1), camera.screenY(x0, y1, 0f),
                    u0, v0, u0 + 0.5f - 2 * eps, v0 + 0.5f - 2 * eps
                )
            }
        }
    }

    private fun drawMarker() {
        if (markerAge >= MARKER_LIFETIME) return
        val k = markerAge / MARKER_LIFETIME
        val half = 0.6f + 0.5f * k
        val alpha = 1f - k
        val x0 = markerX - half
        val y0 = markerY - half
        val x1 = markerX + half
        val y1 = markerY + half
        batch.quad(
            ringTexture,
            camera.screenX(x0, y0), camera.screenY(x0, y0, 0f),
            camera.screenX(x1, y0), camera.screenY(x1, y0, 0f),
            camera.screenX(x1, y1), camera.screenY(x1, y1, 0f),
            camera.screenX(x0, y1), camera.screenY(x0, y1, 0f),
            0f, 0f, 1f, 1f,
            1f, 0.85f, 0.25f, alpha
        )
    }

    private fun trackFps() {
        val now = SystemClock.elapsedRealtime()
        if (fpsStart == 0L) fpsStart = now
        fpsFrames++
        if (now - fpsStart >= 2000L) {
            val fps = fpsFrames * 1000f / (now - fpsStart)
            Log.i(GameConfig.TAG, "fps=%.1f drawCalls=%d zoom=%.1f".format(fps, batch.drawCalls, camera.zoom))
            fpsFrames = 0
            fpsStart = now
        }
    }

    companion object {
        private const val MARKER_LIFETIME = 1.2f
    }
}
