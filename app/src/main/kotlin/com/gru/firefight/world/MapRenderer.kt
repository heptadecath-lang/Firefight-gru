package com.gru.firefight.world

import com.gru.firefight.gfx.Camera
import com.gru.firefight.gfx.IsoBox
import com.gru.firefight.gfx.SpriteBatch
import com.gru.firefight.gfx.Texture

/** Draws the static map objects as isometric boxes. */
class MapRenderer(private val map: VillageMap, private val white: Texture) {

    /** Objects whose footprint intersects [bounds] (minX, minY, maxX, maxY), back to front. */
    fun visible(bounds: FloatArray): List<MapObject> =
        map.objects.filter { o ->
            !(o.x1 < bounds[0] || o.x0 > bounds[2] || o.y1 < bounds[1] || o.y0 > bounds[3])
        }

    fun drawObject(batch: SpriteBatch, camera: Camera, o: MapObject) {
        val k = o.kind
        IsoBox.draw(batch, camera, white, o.x0, o.y0, o.x1, o.y1, k.height, k.r, k.g, k.b)
    }
}
