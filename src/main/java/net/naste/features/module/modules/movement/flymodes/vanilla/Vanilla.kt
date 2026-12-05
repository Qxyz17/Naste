/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.vanilla

import net.naste.event.MoveEvent
import net.naste.features.module.modules.movement.Fly.handleVanillaKickBypass
import net.naste.features.module.modules.movement.Fly.vanillaSpeed
import net.naste.features.module.modules.movement.flymodes.FlyMode
import net.naste.utils.movement.MovementUtils.strafe

object Vanilla : FlyMode("Vanilla") {
    override fun onMove(event: MoveEvent) {
        val thePlayer = mc.thePlayer ?: return

        strafe(vanillaSpeed, true, event)

        thePlayer.onGround = false
        thePlayer.isInWeb = false

        thePlayer.capabilities.isFlying = false

        var ySpeed = 0.0

        if (mc.gameSettings.keyBindJump.isKeyDown)
            ySpeed += vanillaSpeed

        if (mc.gameSettings.keyBindSneak.isKeyDown)
            ySpeed -= vanillaSpeed

        thePlayer.motionY = ySpeed
        event.y = ySpeed

        handleVanillaKickBypass()
    }
}
