/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.aac

import net.naste.features.module.modules.movement.flymodes.FlyMode
import net.naste.utils.client.PacketUtils.sendPacket
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition

object AAC316 : FlyMode("AAC3.1.6-Gomme") {
    private var tick = 0
    private var noFlag = false

    override fun onUpdate() {
        mc.thePlayer.capabilities.isFlying = true

        if (tick == 2) {
            mc.thePlayer.motionY += 0.05
        } else if (tick > 2) {
            mc.thePlayer.motionY -= 0.05
            tick = 0
        }

        tick++

        if (!noFlag)
            sendPacket(
                C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.onGround)
            )

        if (mc.thePlayer.posY <= 0.0) noFlag = true
    }

    override fun onDisable() {
        noFlag = false
    }
}
