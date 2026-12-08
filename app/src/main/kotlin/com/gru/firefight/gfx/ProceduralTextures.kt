package com.gru.firefight.gfx

import android.graphics.Bitmap
import kotlin.math.floor
import kotlin.math.sqrt

/** Textures generated in code, so the game needs no image files for terrain and markers. */
object ProceduralTextures {
    const val ATLAS_SIZE = 256
    private const val CELL = ATLAS_SIZE / 2

    /** 2x2 atlas of seamless grass variants. */
    fun groundAtlas(): Bitmap {
        val pixels = IntArray(ATLAS_SIZE * ATLAS_SIZE)
        for (variant in 0 until 4) {
            val ox = (variant and 1) * CELL
            val oy = (variant shr 1) * CELL
            val seed = 17 + variant * 101
            for (py in 0 until CELL) {
                for (px in 0 until CELL) {
                    val nx = px / CELL.toFloat()
                    val ny = py / CELL.toFloat()
                    val n1 = noise(nx, ny, 4, seed)
                    val n2 = noise(nx, ny, 16, seed + 1)
                    val n3 = noise(nx, ny, 64, seed + 2)
                    val shade = 0.78f + 0.5f * (0.5f * n1 + 0.3f * n2 + 0.2f * n3)
                    val dirt = smooth((noise(nx, ny, 4, seed + 7) - 0.62f) * 5f)
                    val r = lerp(78f * shade, 118f * shade, dirt)
                    val g = lerp(104f * shade, 98f * shade, dirt)
                    val b = lerp(56f * shade, 66f * shade, dirt)
                    pixels[(oy + py) * ATLAS_SIZE + ox + px] = argb(255, r, g, b)
                }
            }
        }
        val bmp = Bitmap.createBitmap(ATLAS_SIZE, ATLAS_SIZE, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, ATLAS_SIZE, 0, 0, ATLAS_SIZE, ATLAS_SIZE)
        return bmp
    }

    /** Soft white ring, used for ground markers; tinted through vertex colour. */
    fun ring(): Bitmap {
        val size = 64
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = (x + 0.5f) / size - 0.5f
                val dy = (y + 0.5f) / size - 0.5f
                val d = sqrt(dx * dx + dy * dy)
                val a = 1f - smooth(kotlin.math.abs(d - 0.40f) / 0.07f)
                val v = (a * 255f).toInt().coerceIn(0, 255)
                pixels[y * size + x] = argb(v, v.toFloat(), v.toFloat(), v.toFloat())
            }
        }
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    /** One white pixel for flat-coloured quads. */
    fun white(): Bitmap {
        val bmp = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        bmp.setPixel(0, 0, -1)
        return bmp
    }

    private fun argb(a: Int, r: Float, g: Float, b: Float): Int =
        (a shl 24) or (r.toInt().coerceIn(0, 255) shl 16) or (g.toInt().coerceIn(0, 255) shl 8) or b.toInt().coerceIn(0, 255)

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    private fun smooth(t: Float): Float {
        val c = t.coerceIn(0f, 1f)
        return c * c * (3f - 2f * c)
    }

    private fun hash(ix: Int, iy: Int, seed: Int): Float {
        var h = ix * 374761393 + iy * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    /** Value noise on a lattice of [period] cells that wraps, so the result tiles seamlessly. */
    private fun noise(x: Float, y: Float, period: Int, seed: Int): Float {
        val fx = x * period
        val fy = y * period
        val x0 = floor(fx).toInt()
        val y0 = floor(fy).toInt()
        val tx = smooth(fx - x0)
        val ty = smooth(fy - y0)
        val xa = Math.floorMod(x0, period)
        val xb = Math.floorMod(x0 + 1, period)
        val ya = Math.floorMod(y0, period)
        val yb = Math.floorMod(y0 + 1, period)
        val top = lerp(hash(xa, ya, seed), hash(xb, ya, seed), tx)
        val bottom = lerp(hash(xa, yb, seed), hash(xb, yb, seed), tx)
        return lerp(top, bottom, ty)
    }
}
