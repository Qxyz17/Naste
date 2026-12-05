package net.naste.features.module.modules.movement.nowebmodes

import net.naste.utils.client.MinecraftInstance

open class NoWebMode(val modeName: String) : MinecraftInstance {
    open fun onUpdate() {}
}
