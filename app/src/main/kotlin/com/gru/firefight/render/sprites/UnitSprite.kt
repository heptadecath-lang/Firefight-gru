package com.gru.firefight.render.sprites

/**
 * Every sprite slot in the game. [folder] is relative to assets/sprites/.
 * [frameSizePx] is the square size every PNG in that folder must have.
 */
enum class UnitSprite(val folder: String, val frameSizePx: Int) {
    COMMANDER_AK12("infantry/commander_ak12", 256),
    SHOOTER_AK74M("infantry/shooter_ak74m", 256),
    GRENADIER_RPG7("infantry/grenadier_rpg7", 256),
    RIFLEMAN_AK74M("infantry/rifleman_ak74m", 256),
    SNIPER_SVD("infantry/sniper_svd", 256),
    BMP2M("vehicles/bmp2m", 512),
    BTR82A("vehicles/btr82a", 512),
    T72("vehicles/t72", 512),
    T72_TURRET("vehicles/t72_turret", 512);

    val isVehicle: Boolean get() = folder.startsWith("vehicles/")
}
