package com.gru.firefight.orders

/** Orders the player can give. [label] is shown on the order button and in the HUD. */
enum class OrderType(val label: String) {
    MOVE("Идти"),
    OCCUPY("Занять"),
    FIRE("Огонь"),
    SUPPRESS("Подавить"),
    RETREAT("Отход"),
}
