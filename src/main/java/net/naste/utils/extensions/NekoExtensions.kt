package net.naste.utils.extensions

import net.minecraft.entity.Entity
import net.minecraft.entity.player.EntityPlayer
import kotlin.math.sqrt

fun EntityPlayer.distanceToEntityBox(entity: Entity): Double {
    val dx = entity.posX - this.posX
    val dy = entity.posY - this.posY
    val dz = entity.posZ - this.posZ
    return sqrt(dx * dx + dy * dy + dz * dz)
}

fun EntityPlayer.isMoving(): Boolean {
    return this.motionX != 0.0 || this.motionY != 0.0 || this.motionZ != 0.0
}