/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.speedmodes.hypixel

import net.naste.event.JumpEvent
import net.naste.features.module.modules.movement.Speed.glide
import net.naste.features.module.modules.movement.speedmodes.SpeedMode
import net.naste.utils.extensions.airTicks
import net.naste.utils.extensions.isMoving
import net.naste.utils.extensions.tryJump
import net.naste.utils.movement.MovementUtils.speed
import net.naste.utils.movement.MovementUtils.strafe
import net.minecraft.potion.Potion

/**
 * Working on Hypixel (Watchdog)
 * Tested on: play.hypixel.net
 * Credit: @NasteSquid / Nextgen
 */
object HypixelLowHop : SpeedMode("HypixelLowHop") {

    override fun onUpdate() {
        val player = mc.thePlayer ?: return

        if (!player.isMoving || player.fallDistance > 1.2) return

        if (player.onGround) {
            player.tryJump()
            strafe()
            return
        } else {
            when (player.airTicks) {
                1 -> {
                    strafe()
                }

                5 -> player.motionY -= 0.1905189780583944
                4 -> player.motionY -= 0.03
                6 -> player.motionY *= 1.01
                7 -> if (glide) player.motionY /= 1.5
            }

            if (player.airTicks >= 7 && glide) {
                strafe(speed = speed.coerceAtLeast(0.281F), strength = 0.7)
            }

            if (player.hurtTime == 9) {
                strafe()
            }

            if ((player.getActivePotionEffect(Potion.moveSpeed)?.amplifier ?: 0) == 2) {
                when (player.airTicks) {
                    1, 2, 5, 6, 8 -> {
                        player.motionX *= 1.2
                        player.motionZ *= 1.2
                    }
                }
            }
        }
    }

    override fun onJump(event: JumpEvent) {
        val player = mc.thePlayer ?: return
        if (!player.isMoving) return
        val atLeast = 0.281F + 0.13F * (player.getActivePotionEffect(Potion.moveSpeed)?.amplifier ?: 0)

        strafe(speed = speed.coerceAtLeast(atLeast))
    }
}
