/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.`fun`

import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.utils.kotlin.RandomUtils.nextFloat
import net.naste.utils.rotation.Rotation
import net.naste.utils.rotation.RotationUtils.currentRotation
import net.naste.utils.rotation.RotationUtils.serverRotation
import net.naste.utils.rotation.RotationUtils.syncSpecialModuleRotations

object Derp : Module("Derp", Category.FUN, subjective = true) {

    private val headless by boolean("Headless", false)
    private val spinny by boolean("Spinny", false)
    private val increment by float("Increment", 1F, 0F..50F) { spinny }

    override fun onDisable() {
        syncSpecialModuleRotations()
    }

    val rotation: Rotation
        get() {
            val rotationToUse = currentRotation ?: serverRotation

            val rot = Rotation(rotationToUse.yaw, nextFloat(-90f, 90f))

            if (headless)
                rot.pitch = 180F

            rot.yaw += if (spinny) increment else nextFloat(-180f, 180f)

            return rot.fixedSensitivity()
        }

}