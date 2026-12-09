package com.gru.firefight.render

import com.gru.firefight.gfx.Camera
import com.gru.firefight.gfx.IsoBox
import com.gru.firefight.gfx.SpriteBatch
import com.gru.firefight.gfx.Texture
import com.gru.firefight.render.sprites.SpriteTextureCache
import com.gru.firefight.render.sprites.UnitSprite
import com.gru.firefight.world.GameUnit
import com.gru.firefight.world.UnitType

/**
 * Draws units with their sprite frames, anchored at the feet. When the sprite files are not in the
 * APK, [sprites] is null and every unit is drawn as a coloured box with its real footprint.
 */
class UnitRenderer(private val sprites: SpriteTextureCache?, private val white: Texture) {

    fun draw(batch: SpriteBatch, camera: Camera, unit: GameUnit) {
        val cache = sprites
        if (cache == null) {
            drawFallback(batch, camera, unit)
            return
        }
        drawFrame(batch, camera, cache.get(unit.type.sprite, unit.facing), unit)
        if (unit.type == UnitType.T72) {
            drawFrame(batch, camera, cache.get(UnitSprite.T72_TURRET, unit.facing), unit)
        }
    }

    private fun drawFrame(batch: SpriteBatch, camera: Camera, tex: Texture, unit: GameUnit) {
        val size = unit.type.spriteMetres * camera.zoom
        val ax = camera.screenX(unit.x, unit.y)
        val ay = camera.screenY(unit.x, unit.y, 0f)
        val left = ax - size / 2f
        val right = ax + size / 2f
        val top = ay - size
        batch.quad(tex, left, top, right, top, right, ay, left, ay, 0f, 0f, 1f, 1f)
    }

    private fun drawFallback(batch: SpriteBatch, camera: Camera, unit: GameUnit) {
        val t = unit.type
        val h = t.boxHalf
        val r = if (t.isVehicle) 0.30f else 0.22f
        val g = if (t.isVehicle) 0.32f else 0.32f
        val b = if (t.isVehicle) 0.22f else 0.18f
        IsoBox.draw(batch, camera, white, unit.x - h, unit.y - h, unit.x + h, unit.y + h, t.boxHeight, r, g, b)
    }
}
