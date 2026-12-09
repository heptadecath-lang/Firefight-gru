package com.gru.firefight.world

import com.gru.firefight.gfx.Camera
import com.gru.firefight.gfx.IsoBox
import com.gru.firefight.gfx.SpriteBatch
import com.gru.firefight.gfx.Texture

/**
 * Draws the map objects as isometric boxes. The object list is passed in on every call,
 * because walls can be destroyed during play.
 */
class MapRenderer(private val white: Texture) {

    /** Objects whose footprint intersects [bounds] (minX, minY, maxX, maxY), in the given order. */
    fun visible(objects: List<MapObject>, bounds: FloatArray): List<MapObject> =
        objects.filter { o ->
            !(o.x1 < bounds[0] || o.x0 > bounds[2] || o.y1 < bounds[1] || o.y0 > bounds[3])
        }

    fun drawObject(batch: SpriteBatch, camera: Camera, o: MapObject) {
        val k = o.kind
        IsoBox.draw(batch, camera, white, o.x0, o.y0, o.x1, o.y1, k.height, k.r, k.g, k.b)
    }
}
