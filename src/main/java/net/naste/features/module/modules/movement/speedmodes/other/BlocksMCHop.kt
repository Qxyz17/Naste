/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.speedmodes.other

import net.naste.features.module.modules.movement.Speed.bmcDamageBoost
import net.naste.features.module.modules.movement.Speed.bmcLowHop
import net.naste.features.module.modules.movement.Speed.damageLowHop
import net.naste.features.module.modules.movement.Speed.fullStrafe
import net.naste.features.module.modules.movement.Speed.safeY
import net.naste.features.module.modules.movement.speedmodes.SpeedMode
import net.naste.utils.extensions.airTicks
import net.naste.utils.extensions.isInLiquid
import net.naste.utils.extensions.isMoving
import net.naste.utils.extensions.tryJump
import net.naste.utils.movement.MovementUtils.speed
import net.naste.utils.movement.MovementUtils.strafe
import net.minecraft.potion.Potion

object BlocksMCHop : SpeedMode("BlocksMCHop") {

    override fun onUpdate() {
        val player = mc.thePlayer ?: return
        if (player.isInLiquid || player.isInWeb || player.isOnLadder) return

        if (player.isMoving) {
            if (player.onGround) {
                player.tryJump()
            } else {
                if (fullStrafe) {
                    strafe(speed - 0.004F)
                } else {
                    if (player.airTicks >= 6) {
                        strafe()
                    }
                }

                if ((player.getActivePotionEffect(Potion.moveSpeed)?.amplifier ?: 0) > 0 && player.airTicks == 3) {
                    player.motionX *= 1.12
                    player.motionZ *= 1.12
                }

                if (bmcLowHop && player.airTicks == 4) {
                    if (safeY) {
                        if (player.posY % 1.0 == 0.16610926093821377) {
                            player.motionY = -0.09800000190734863
                        }
                    } else {
                        player.motionY = -0.09800000190734863
                    }
                }

                if (player.hurtTime == 9 && bmcDamageBoost) {
                    strafe(speed.coerceAtLeast(0.7F))
                }

                if (damageLowHop && player.hurtTime >= 1) {
                    if (player.motionY > 0) {
                        player.motionY -= 0.15
                    }
                }
            }
        }
    }

}