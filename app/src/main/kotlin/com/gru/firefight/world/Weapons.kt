package com.gru.firefight.world

/**
 * Fire model of one unit kind. [structureDamage] is dealt to map objects; zero means the weapon
 * cannot break walls. [suppression] is added to a target that is shot at.
 */
data class Weapon(
    val range: Float,
    val damage: Float,
    val structureDamage: Float,
    val interval: Float,
    val accuracy: Float,
    val ammo: Int,
    val suppression: Float,
)

object Weapons {
    private val AK74 = Weapon(45f, 22f, 0f, 0.6f, 0.45f, 150, 0.25f)
    private val AK74_MARKSMAN = Weapon(50f, 24f, 0f, 0.6f, 0.55f, 150, 0.25f)
    private val SVD = Weapon(70f, 95f, 0f, 3.0f, 0.8f, 20, 0.1f)
    private val RPG7 = Weapon(40f, 60f, 180f, 8f, 0.6f, 2, 0.6f)
    private val BMP_GUN = Weapon(50f, 40f, 25f, 1.0f, 0.4f, 300, 0.5f)
    private val BTR_GUN = Weapon(50f, 35f, 20f, 1.0f, 0.4f, 300, 0.5f)
    private val T72_GUN = Weapon(60f, 260f, 300f, 6.0f, 0.6f, 40, 0.8f)

    fun of(type: UnitType): Weapon = when (type) {
        UnitType.COMMANDER -> AK74
        UnitType.SHOOTER -> AK74_MARKSMAN
        UnitType.GRENADIER -> RPG7
        UnitType.RIFLEMAN -> AK74
        UnitType.SNIPER -> SVD
        UnitType.BMP2M -> BMP_GUN
        UnitType.BTR82A -> BTR_GUN
        UnitType.T72 -> T72_GUN
    }
}
