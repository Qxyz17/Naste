/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.player

import net.naste.event.BlockBBEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.minecraft.block.BlockCactus
import net.minecraft.util.AxisAlignedBB

object AntiCactus : Module("AntiCactus", Category.PLAYER, gameDetecting = false) {

    val onBlockBB = handler<BlockBBEvent> { event ->
        if (event.block is BlockCactus)
            event.boundingBox = AxisAlignedBB(
                event.x.toDouble(), event.y.toDouble(), event.z.toDouble(),
                event.x + 1.0, event.y + 1.0, event.z + 1.0
            )
    }
}
