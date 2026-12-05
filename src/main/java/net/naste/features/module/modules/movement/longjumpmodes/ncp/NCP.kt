/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.longjumpmodes.ncp

import net.naste.event.MoveEvent
import net.naste.features.module.modules.movement.LongJump.canBoost
import net.naste.features.module.modules.movement.LongJump.jumped
import net.naste.features.module.modules.movement.LongJump.ncpBoost
import net.naste.features.module.modules.movement.longjumpmodes.LongJumpMode
import net.naste.utils.extensions.isMoving
import net.naste.utils.movement.MovementUtils.speed

object NCP : LongJumpMode("NCP") {
    override fun onUpdate() {
        speed *= if (canBoost) ncpBoost else 1f
        canBoost = false
    }

    override fun onMove(event: MoveEvent) {
        if (!mc.thePlayer.isMoving && jumped) {
            mc.thePlayer.motionX = 0.0
            mc.thePlayer.motionZ = 0.0
            event.zeroXZ()
        }
    }
}