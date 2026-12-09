package com.gru.firefight.world

import android.graphics.Bitmap
import android.graphics.Color
import com.gru.firefight.gfx.Camera
import com.gru.firefight.gfx.SpriteBatch
import com.gru.firefight.gfx.Texture

/**
 * Draws map objects as isometric boxes made of solid-colour quads.
 * The camera looks from +x, +y, +z, so the top and the faces at x = x1 and y = y1 are visible.
 * Must be used only on the GL thread.
 */
class MapRenderer(private val map: VillageMap) {
    private lateinit var white: Texture

    fun createTexture() {
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        bitmap.setPixel(0, 0, Color.WHITE)
        white = Texture.fromBitmap(bitmap, mipmaps = false)
        bitmap.recycle()
    }

    /** [bounds] is the visible ground box as minX, minY, maxX, maxY. Objects outside it are skipped. */
    fun draw(batch: SpriteBatch, camera: Camera, bounds: FloatArray) {
        for (o in map.objects) {
            if (o.x1 < bounds[0] || o.x0 > bounds[2] || o.y1 < bounds[1] || o.y0 > bounds[3]) continue
            drawBox(batch, camera, o)
        }
    }

    private fun drawBox(batch: SpriteBatch, camera: Camera, o: MapObject) {
        val h = o.kind.height
        val r = o.kind.r
        val g = o.kind.g
        val b = o.kind.b
        face(batch, camera, o.x0, o.y0, h, o.x1, o.y0, h, o.x1, o.y1, h, o.x0, o.y1, h, r, g, b, SHADE_TOP)
        face(batch, camera, o.x1, o.y0, 0f, o.x1, o.y1, 0f, o.x1, o.y1, h, o.x1, o.y0, h, r, g, b, SHADE_SIDE_X)
        face(batch, camera, o.x0, o.y1, 0f, o.x1, o.y1, 0f, o.x1, o.y1, h, o.x0, o.y1, h, r, g, b, SHADE_SIDE_Y)
    }

    private fun face(
        batch: SpriteBatch, camera: Camera,
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        dx: Float, dy: Float, dz: Float,
        r: Float, g: Float, b: Float, shade: Float,
    ) {
        batch.quad(
            white,
            camera.screenX(ax, ay), camera.screenY(ax, ay, az),
            camera.screenX(bx, by), camera.screenY(bx, by, bz),
            camera.screenX(cx, cy), camera.screenY(cx, cy, cz),
            camera.screenX(dx, dy), camera.screenY(dx, dy, dz),
            0f, 0f, 1f, 1f,
            r * shade, g * shade, b * shade, 1f,
        )
    }

    private companion object {
        const val SHADE_TOP = 1.0f
        const val SHADE_SIDE_X = 0.78f
        const val SHADE_SIDE_Y = 0.60f
    }
}
