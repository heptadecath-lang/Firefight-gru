package com.gru.firefight.render.sprites

import android.content.res.AssetManager
import java.io.IOException

/** Resolves sprite file paths and verifies that every slot is filled. */
object SpriteCatalog {
    const val ROOT = "sprites"

    fun path(sprite: UnitSprite, facing: Direction): String =
        "$ROOT/${sprite.folder}/${facing.opposite().name}.png"

    fun allPaths(): List<String> =
        UnitSprite.values().flatMap { sprite -> Direction.values().map { path(sprite, it) } }

    /** Fails fast with the list of missing files. Call once at startup. */
    fun verifyAll(assets: AssetManager) {
        val missing = allPaths().filterNot { exists(assets, it) }
        check(missing.isEmpty()) {
            "Missing sprite assets (${missing.size}): ${missing.take(10).joinToString()}"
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
