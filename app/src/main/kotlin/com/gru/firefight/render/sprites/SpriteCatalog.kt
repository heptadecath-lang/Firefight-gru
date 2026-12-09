package com.gru.firefight.render.sprites

import android.content.res.AssetManager
import java.io.IOException

/** Resolves sprite file paths and checks that every slot is filled. */
object SpriteCatalog {
    const val ROOT = "sprites"

    fun path(sprite: UnitSprite, facing: Direction): String =
        "$ROOT/${sprite.folder}/${facing.opposite().name}.png"

    fun allPaths(): List<String> =
        UnitSprite.values().flatMap { sprite -> Direction.values().map { path(sprite, it) } }

    /** Sprite files that are not in the APK assets. Empty when every slot is filled. */
    fun missing(assets: AssetManager): List<String> = allPaths().filterNot { exists(assets, it) }

    /** Fails fast with the list of missing files. */
    fun verifyAll(assets: AssetManager) {
        val absent = missing(assets)
        check(absent.isEmpty()) {
            "Missing sprite assets (${absent.size}): ${absent.take(10).joinToString()}"
        }
    }

    private fun exists(assets: AssetManager, path: String): Boolean =
        try {
            assets.open(path).close()
            true
        } catch (e: IOException) {
            false
        }
}
