/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement

import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.utils.block.block
import net.naste.utils.extensions.isMoving
import net.minecraft.init.Blocks
import net.minecraft.util.BlockPos

object IceSpeed : Module("IceSpeed", Category.MOVEMENT) {
    private val mode by choices("Mode", arrayOf("NCP", "AAC", "Spartan"), "NCP")
    override fun onEnable() {
        if (mode == "NCP") {
            Blocks.ice.slipperiness = 0.39f
            Blocks.packed_ice.slipperiness = 0.39f
        }
        super.onEnable()
    }

    val onUpdate = handler<UpdateEvent> {
        val mode = mode
        if (mode == "NCP") {
            Blocks.ice.slipperiness = 0.39f
            Blocks.packed_ice.slipperiness = 0.39f
        } else {
            Blocks.ice.slipperiness = 0.98f
            Blocks.packed_ice.slipperiness = 0.98f
        }

        val thePlayer = mc.thePlayer ?: return@handler

        if (!thePlayer.onGround || thePlayer.isOnLadder || thePlayer.isSneaking || !thePlayer.isSprinting || !thePlayer.isMoving) {
            return@handler
        }

        if (thePlayer.position.down().block.let { it != Blocks.ice && it != Blocks.packed_ice }) {
            return@handler
        }

        when (mode) {
            "AAC" -> {
                thePlayer.motionX *= 1.342
                thePlayer.motionZ *= 1.342
                Blocks.ice.slipperiness = 0.6f
                Blocks.packed_ice.slipperiness = 0.6f
            }

            "Spartan" -> {
                val upBlock = BlockPos(thePlayer).up(2).block

                if (upBlock != Blocks.air) {
                    thePlayer.motionX *= 1.342
                    thePlayer.motionZ *= 1.342
                } else {
                    thePlayer.motionX *= 1.18
                    thePlayer.motionZ *= 1.18
                }

                Blocks.ice.slipperiness = 0.6f
                Blocks.packed_ice.slipperiness = 0.6f
            }
        }
    }

    override fun onDisable() {
        Blocks.ice.slipperiness = 0.98f
        Blocks.packed_ice.slipperiness = 0.98f
        super.onDisable()
    }
}