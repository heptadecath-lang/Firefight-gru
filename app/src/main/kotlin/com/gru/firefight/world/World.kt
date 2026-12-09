package com.gru.firefight.world

/** Game state for the map: spawned units and their orders. Used only on the GL thread. */
class World(val map: VillageMap) {
    val pathfinder = Pathfinder(map)
    val visibility = Visibility(map)

    private val unitList = ArrayList<GameUnit>()
    val units: List<GameUnit> get() = unitList
    private var nextId = 1

    fun spawnStandardRoster() = spawn(GruRoster.standard)

    /**
     * Orders the whole force to move. Infantry and vehicles take their formation offsets around
     * the target; a unit whose route is blocked stops where it is.
     */
    fun orderMove(targetX: Float, targetY: Float) {
        var inf = 0
        var veh = 0
        for (unit in unitList) {
            val offset = if (unit.type.isVehicle) VEHICLE_OFFSETS[veh++] else INFANTRY_OFFSETS[inf++]
            val gx = (targetX + offset.x).coerceIn(0.5f, map.width - 0.5f)
            val gy = (targetY + offset.y).coerceIn(0.5f, map.height - 0.5f)
            val path = pathfinder.findPath(unit.x, unit.y, gx, gy, unit.type.isVehicle)
            if (path != null) unit.setPath(path) else unit.stop()
        }
    }

    fun update(dt: Float) {
        for (unit in unitList) {
            unit.update(dt)
            unit.inCover = visibility.inCover(unit.x, unit.y)
        }
    }

    /**
     * Friendly units are always shown. Any other unit is shown only while a friendly unit has it
     * within sight range and an unobstructed line of sight.
     */
    fun isVisibleToPlayer(target: GameUnit): Boolean {
        if (target.side == Side.FRIENDLY) return true
        return unitList.any { it.side == Side.FRIENDLY && visibility.canSee(it, target) }
    }

    private fun spawn(types: List<UnitType>) {
        GruRoster.validate(types)
        var inf = 0
        var veh = 0
        for (type in types) {
            val p = if (type.isVehicle) VEHICLE_SPAWN[veh++] else INFANTRY_SPAWN[inf++]
            require(pathfinder.isFree(p.x, p.y, type.isVehicle)) {
                "Spawn point $p is blocked for ${type.name}"
            }
            unitList.add(GameUnit(nextId++, type, p.x, p.y))
        }
    }

    private companion object {
        /** Open ground south of the houses, in the order of [GruRoster.infantry]. */
        val INFANTRY_SPAWN = listOf(
            Point(20f, 4f), Point(22f, 4f), Point(24f, 4f),
            Point(20f, 6f), Point(22f, 6f), Point(24f, 6f), Point(26f, 5f),
        )
        /** In the order of [GruRoster.vehicles]. */
        val VEHICLE_SPAWN = listOf(Point(38f, 5f), Point(46f, 5f), Point(54f, 5f), Point(62f, 5f))

        /** Formation around the order point, in the same order as the units. */
        val INFANTRY_OFFSETS = listOf(
            Point(0f, 0f), Point(-1.5f, -1.5f), Point(1.5f, -1.5f),
            Point(-3f, 0f), Point(3f, 0f), Point(0f, -3f), Point(0f, 1.5f),
        )
        val VEHICLE_OFFSETS = listOf(Point(7f, 0f), Point(-7f, 0f), Point(0f, 7f), Point(0f, -7f))
    }
}
