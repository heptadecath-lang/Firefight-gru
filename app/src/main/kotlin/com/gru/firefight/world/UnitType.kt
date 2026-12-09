package com.gru.firefight.world

import com.gru.firefight.render.sprites.UnitSprite

/**
 * Every unit kind. [maxPerRoster] is the limit from the rules, [speed] is metres per second,
 * [spriteMetres] is the ground width of one sprite frame, [boxHalf] and [boxHeight] size the
 * fallback box that is drawn while sprite files are missing.
 */
enum class UnitType(
    val sprite: UnitSprite,
    val maxPerRoster: Int,
    val speed: Float,
    val spriteMetres: Float,
    val boxHalf: Float,
    val boxHeight: Float,
) {
    COMMANDER(UnitSprite.COMMANDER_AK12, 1, 2.2f, 2.6f, 0.35f, 1.8f),
    SHOOTER(UnitSprite.SHOOTER_AK74M, 1, 2.2f, 2.6f, 0.35f, 1.8f),
    GRENADIER(UnitSprite.GRENADIER_RPG7, 1, 2.0f, 2.6f, 0.35f, 1.8f),
    RIFLEMAN(UnitSprite.RIFLEMAN_AK74M, 3, 2.2f, 2.6f, 0.35f, 1.8f),
    SNIPER(UnitSprite.SNIPER_SVD, 1, 1.8f, 2.6f, 0.35f, 1.8f),
    BMP2M(UnitSprite.BMP2M, 1, 3.5f, 8f, 1.8f, 2.4f),
    BTR82A(UnitSprite.BTR82A, 2, 4.0f, 8f, 1.8f, 2.4f),
    T72(UnitSprite.T72, 1, 3.0f, 8f, 2.0f, 2.6f);

    val isVehicle: Boolean get() = sprite.isVehicle
}
