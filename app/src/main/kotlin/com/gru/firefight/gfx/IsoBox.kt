package com.gru.firefight.gfx

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Isometric boxes made of solid-colour quads. The camera looks from +x, +y, +z, so the top and the
 * faces at x = x1 and y = y1 are the visible ones. Used only on the GL thread.
 */
object IsoBox {
    private const val SHADE_TOP = 1.0f
    private const val SHADE_SIDE_X = 0.78f
    private const val SHADE_SIDE_Y = 0.60f

    /** A 1x1 white texture; solid colours are drawn by tinting it. */
    fun createWhite(): Texture {
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        bitmap.setPixel(0, 0, Color.WHITE)
        val texture = Texture.fromBitmap(bitmap, mipmaps = false)
        bitmap.recycle()
        return texture
    }

    /** Box over the ground rectangle x0..x1, y0..y1 with height [h]. */
    fun draw(
        batch: SpriteBatch, camera: Camera, white: Texture,
        x0: Float, y0: Float, x1: Float, y1: Float, h: Float,
        r: Float, g: Float, b: Float,
    ) {
        face(batch, camera, white, x0, y0, h, x1, y0, h, x1, y1, h, x0, y1, h, r, g, b, SHADE_TOP)
        face(batch, camera, white, x1, y0, 0f, x1, y1, 0f, x1, y1, h, x1, y0, h, r, g, b, SHADE_SIDE_X)
        face(batch, camera, white, x0, y1, 0f, x1, y1, 0f, x1, y1, h, x0, y1, h, r, g, b, SHADE_SIDE_Y)
    }

    private fun face(
        batch: SpriteBatch, camera: Camera, white: Texture,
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
}
