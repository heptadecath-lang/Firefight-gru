package com.gru.firefight.world

/** Game state: units, their orders and the destructible map. Used only on the GL thread. */
class World(initial: VillageMap) {
    var map: VillageMap = initial
        private set
    var pathfinder: Pathfinder = Pathfinder(initial)
        private set
    var visibility: Visibility = Visibility(initial)
        private set

    private val objectHp = HashMap<Int, Float>().apply {
        for (o in initial.objects) put(o.id, o.kind.maxHp)
    }

    private val combat = Combat(this)
    private val unitList = ArrayList<GameUnit>()
    val units: List<GameUnit> get() = unitList
    private var nextId = 1

    fun spawnStandardRoster() = spawn(GruRoster.standard)

    /** Places the enemy force on the far side of the village. */
    fun spawnEnemyForce() {
        for ((type, p) in ENEMY_FORCE) {
            require(pathfinder.isFree(p.x, p.y, type.isVehicle)) {
                "Enemy spawn $p is blocked for ${type.name}"
            }
            unitList.add(GameUnit(nextId++, type, p.x, p.y, Side.ENEMY))
        }
    }

    fun unitById(id: Int): GameUnit? = unitList.firstOrNull { it.id == id }

    /**
     * Orders the friendly force to move. Infantry and vehicles take their formation offsets around
     * the target; a unit whose route is blocked stops where it is.
     */
    fun orderMove(targetX: Float, targetY: Float) {
        var inf = 0
        var veh = 0
        for (unit in unitList) {
            if (unit.side != Side.FRIENDLY || !unit.alive) continue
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
        combat.tick(dt)
    }

    /**
     * A unit is visible to [side] when it belongs to that side, or when a living unit of that side
     * has it within sight range and an unobstructed line of sight.
     */
    fun isVisibleTo(side: Side, target: GameUnit): Boolean {
        if (target.side == side) return true
        return unitList.any { it.alive && it.side == side && visibility.canSee(it, target) }
    }

    /** Applies damage to a map object. Objects that run out of HP are removed from the map. */
    fun damageObject(id: Int, amount: Float) {
        val hp = (objectHp[id] ?: return) - amount
        if (hp <= 0f) {
            removeObject(id)
        } else {
            objectHp[id] = hp
        }
    }

    private fun removeObject(id: Int) {
        objectHp.remove(id)
        map = VillageMap(map.width, map.height, map.objects.filter { it.id != id })
        pathfinder = Pathfinder(map)
        visibility = Visibility(map)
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

        /** Enemy force on the open ground at the far edge of the village. */
        val ENEMY_FORCE: List<Pair<UnitType, Point>> = listOf(
            UnitType.RIFLEMAN to Point(30f, 88f),
            UnitType.RIFLEMAN to Point(34f, 88f),
            UnitType.RIFLEMAN to Point(38f, 88f),
            UnitType.RIFLEMAN to Point(42f, 88f),
            UnitType.SHOOTER to Point(46f, 88f),
            UnitType.GRENADIER to Point(50f, 88f),
            UnitType.SNIPER to Point(54f, 88f),
            UnitType.BMP2M to Point(70f, 86f),
            UnitType.T72 to Point(84f, 86f),
        )
    }
}
