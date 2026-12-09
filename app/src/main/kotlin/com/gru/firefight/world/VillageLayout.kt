package com.gru.firefight.world

import com.gru.firefight.GameConfig

/** The single village map: houses along two rows, fenced yards, parked cars and concrete barriers. */
object VillageLayout {

    fun build(): VillageMap {
        val list = ArrayList<MapObject>()
        fun add(kind: ObjectKind, x0: Float, y0: Float, x1: Float, y1: Float) {
            list.add(MapObject(list.size + 1, kind, x0, y0, x1, y1))
        }

        // Houses
        add(ObjectKind.HOUSE, 10f, 10f, 26f, 22f)
        add(ObjectKind.HOUSE, 34f, 10f, 48f, 22f)
        add(ObjectKind.HOUSE, 56f, 12f, 70f, 24f)
        add(ObjectKind.HOUSE, 84f, 14f, 98f, 26f)
        add(ObjectKind.HOUSE, 100f, 14f, 116f, 28f)
        add(ObjectKind.HOUSE, 14f, 60f, 30f, 74f)
        add(ObjectKind.HOUSE, 40f, 62f, 56f, 72f)
        add(ObjectKind.HOUSE, 80f, 56f, 96f, 70f)

        // Fences: yard boundaries, a gap at x 60..64 is the road
        // The horizontal yard fence is split at the vertical fences (x 12..12.4 and 30..30.4)
        // so that no two footprints overlap; the segments meet end to end.
        add(ObjectKind.FENCE, 6f, 34f, 12f, 34.4f)
        add(ObjectKind.FENCE, 12.4f, 34f, 30f, 34.4f)
        add(ObjectKind.FENCE, 30.4f, 34f, 60f, 34.4f)
        add(ObjectKind.FENCE, 64f, 34f, 122f, 34.4f)
        add(ObjectKind.FENCE, 12f, 28f, 12.4f, 48f)
        add(ObjectKind.FENCE, 30f, 28f, 30.4f, 40f)
        add(ObjectKind.FENCE, 90f, 46f, 110f, 46.4f)
        add(ObjectKind.FENCE, 0f, 0f, 0.4f, 96f)
        add(ObjectKind.FENCE, 127.6f, 0f, 128f, 96f)

        // Parked cars
        add(ObjectKind.CAR, 42f, 46f, 46.4f, 48f)
        add(ObjectKind.CAR, 86f, 40f, 88f, 44.4f)
        add(ObjectKind.CAR, 20f, 40f, 24.4f, 42f)

        // Concrete barriers (cover)
        add(ObjectKind.BARRIER, 60f, 46f, 64f, 47.2f)
        add(ObjectKind.BARRIER, 108f, 50f, 109.2f, 53f)
        add(ObjectKind.BARRIER, 70f, 35f, 71.2f, 38f)

        return VillageMap(GameConfig.MAP_WIDTH, GameConfig.MAP_HEIGHT, list)
    }
}
