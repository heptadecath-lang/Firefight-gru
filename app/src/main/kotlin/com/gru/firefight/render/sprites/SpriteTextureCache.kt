package com.gru.firefight.render.sprites

import android.content.Context
import android.graphics.BitmapFactory
import com.gru.firefight.gfx.Texture

/** Loads sprite PNGs into GL textures on demand. Must be used only on the GL thread. */
class SpriteTextureCache(private val context: Context) {

    private val cache = HashMap<String, Texture>()

    fun get(sprite: UnitSprite, facing: Direction): Texture {
        val path = SpriteCatalog.path(sprite, facing)
        return cache.getOrPut(path) { upload(path, sprite.frameSizePx) }
    }

    fun release() {
        for (texture in cache.values) texture.release()
        cache.clear()
    }

    private fun upload(path: String, expectedPx: Int): Texture {
        val bitmap = context.assets.open(path).use { BitmapFactory.decodeStream(it) }
            ?: error("Cannot decode sprite $path")
        try {
            check(bitmap.width == expectedPx && bitmap.height == expectedPx) {
                "Sprite $path is ${bitmap.width}x${bitmap.height}, expected ${expectedPx}x$expectedPx"
            }
            return Texture.fromBitmap(bitmap, mipmaps = false)
        } finally {
            bitmap.recycle()
        }
    }
}
