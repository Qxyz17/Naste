/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.combat

import net.naste.features.module.Category
import net.naste.features.module.Module

object KeepSprint : Module("KeepSprint", Category.COMBAT) {
    val motionAfterAttackOnGround by float("MotionAfterAttackOnGround", 1f, 0.0f..1f)
    val motionAfterAttackInAir by float("MotionAfterAttackInAir", 1f, 0.0f..1f)

    val motionAfterAttack
        get() = if (mc.thePlayer.onGround) motionAfterAttackOnGround else motionAfterAttackInAir
}