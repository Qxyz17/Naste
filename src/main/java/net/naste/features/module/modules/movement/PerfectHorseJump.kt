/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement

import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module

object PerfectHorseJump : Module("PerfectHorseJump", Category.MOVEMENT, subjective = true, gameDetecting = false) {

    val onUpdate = handler<UpdateEvent> {
        val thePlayer = mc.thePlayer ?: return@handler

        thePlayer.horseJumpPowerCounter = 9
        thePlayer.horseJumpPower = 1f
    }
}
