package com.gru.firefight.world

/** The GRU force: 7 infantry and up to 4 vehicles within the rules' limits. */
object GruRoster {
    /** Commander AK-12 1, top shooter AK-74M 1, RPG-7 1, AK-74M riflemen 3, SVD sniper 1. */
    val infantry: List<UnitType> = listOf(
        UnitType.COMMANDER, UnitType.SHOOTER, UnitType.GRENADIER,
        UnitType.RIFLEMAN, UnitType.RIFLEMAN, UnitType.RIFLEMAN, UnitType.SNIPER,
    )

    /** Rules: BMP-2M max 1, BTR-82A max 2, T-72 max 1. This is the full allowance. */
    val vehicles: List<UnitType> = listOf(UnitType.BMP2M, UnitType.BTR82A, UnitType.BTR82A, UnitType.T72)

    val standard: List<UnitType> get() = infantry + vehicles

    fun validate(types: List<UnitType>) {
        require(types.count { !it.isVehicle } == 7) { "Squad must have exactly 7 infantry" }
        for (type in UnitType.values()) {
            val count = types.count { it == type }
            require(count <= type.maxPerRoster) { "${type.name}: $count exceeds limit ${type.maxPerRoster}" }
        }
    }
}
