/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.other

import net.naste.features.module.modules.movement.Fly.vanillaSpeed
import net.naste.features.module.modules.movement.flymodes.FlyMode
import net.naste.utils.client.PacketUtils.sendPackets
import net.naste.utils.extensions.component1
import net.naste.utils.extensions.component2
import net.naste.utils.extensions.component3
import net.naste.utils.extensions.toRadiansD
import net.naste.utils.movement.MovementUtils.strafe
import net.naste.utils.timing.MSTimer
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition
import kotlin.math.cos
import kotlin.math.sin

object MineSecure : FlyMode("MineSecure") {
    private val timer = MSTimer()

    override fun onUpdate() {
        mc.thePlayer.capabilities.isFlying = false

        mc.thePlayer.motionY =
            if (mc.gameSettings.keyBindSneak.isKeyDown) 0.0
            else -0.01

        strafe(vanillaSpeed, true)

        if (!timer.hasTimePassed(150) || !mc.gameSettings.keyBindJump.isKeyDown)
            return

        val (x, y, z) = mc.thePlayer

        sendPackets(
            C04PacketPlayerPosition(x, y + 5, z, false),
            C04PacketPlayerPosition(0.5, -1000.0, 0.5, false)
        )

        val yaw = mc.thePlayer.rotationYaw.toRadiansD()

        mc.thePlayer.setPosition(x - sin(yaw) * 0.4, y, z + cos(yaw) * 0.4)
        timer.reset()
    }
}
