/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement

import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.features.module.modules.movement.nowebmodes.aac.AAC
import net.naste.features.module.modules.movement.nowebmodes.aac.LAAC
import net.naste.features.module.modules.movement.nowebmodes.intave.IntaveNew
import net.naste.features.module.modules.movement.nowebmodes.intave.IntaveOld
import net.naste.features.module.modules.movement.nowebmodes.other.None
import net.naste.features.module.modules.movement.nowebmodes.other.OldGrim
import net.naste.features.module.modules.movement.nowebmodes.other.Rewi

object NoWeb : Module("NoWeb", Category.MOVEMENT) {

    private val noWebModes = arrayOf(
        // Vanilla
        None,

        // AAC
        AAC, LAAC,

        // Intave
        IntaveOld,
        IntaveNew,

        // Other
        Rewi,
        OldGrim
    )

    private val modes = noWebModes.map { it.modeName }.toTypedArray()

    val mode by choices(
        "Mode", modes, "None"
    )

    val onUpdate = handler<UpdateEvent> {
        modeModule.onUpdate()
    }

    override val tag
        get() = mode

    private val modeModule
        get() = noWebModes.find { it.modeName == mode }!!
}
