/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.utils.extensions

import net.minecraft.util.MovementInput

fun MovementInput.reset() {
    this.moveForward = 0f
    this.moveStrafe = 0f
    this.jump = false
    this.sneak = false
}

val MovementInput.isSideways
    get() = moveForward != 0f && moveStrafe != 0f

val MovementInput.isMoving
    get() = moveForward != 0f || moveStrafe != 0f