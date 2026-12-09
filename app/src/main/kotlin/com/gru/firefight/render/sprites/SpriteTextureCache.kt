package com.gru.firefight.render.sprites

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLES30
import android.opengl.GLUtils

/** Loads sprite PNGs into GL textures on demand. Must be used only on the GL thread. */
class SpriteTextureCache(private val context: Context) {

    class Texture(val id: Int, val widthPx: Int, val heightPx: Int)

    private val cache = HashMap<String, Texture>()

    fun get(sprite: UnitSprite, facing: Direction): Texture {
        val path = SpriteCatalog.path(sprite, facing)
        return cache.getOrPut(path) { upload(path, sprite.frameSizePx) }
    }

    fun release() {
        for (texture in cache.values) {
            GLES30.glDeleteTextures(1, intArrayOf(texture.id), 0)
        }
        cache.clear()
    }

    private fun upload(path: String, expectedPx: Int): Texture {
        val bitmap = context.assets.open(path).use { BitmapFactory.decodeStream(it) }
            ?: error("Cannot decode sprite $path")
        check(bitmap.width == expectedPx && bitmap.height == expectedPx) {
            "Sprite $path is ${bitmap.width}x${bitmap.height}, expected ${expectedPx}x$expectedPx"
        }

        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ids[0])
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)

        val texture = Texture(ids[0], bitmap.width, bitmap.height)
        bitmap.recycle()
        return texture
    }
}
