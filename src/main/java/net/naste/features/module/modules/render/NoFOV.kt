/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.render

import net.naste.features.module.Category
import net.naste.features.module.Module

object NoFOV : Module("NoFOV", Category.RENDER, gameDetecting = false) {
    val fov by float("FOV", 1f, 0f..1.5f)
}
