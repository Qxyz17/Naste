/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.player

import net.naste.features.module.Category
import net.naste.features.module.Module
import kotlin.math.max

object Reach : Module("Reach", Category.PLAYER) {

    val combatReach by float("CombatReach", 3.5f, 3f..7f)
    val buildReach by float("BuildReach", 5f, 4.5f..7f)

    val maxRange
        get() = max(combatReach, buildReach)
}
