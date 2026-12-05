/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.command.commands

import net.naste.Naste.moduleManager
import net.naste.features.command.Command
import org.lwjgl.input.Keyboard

object BindsCommand : Command("binds") {
    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        if (args.size > 1) {
            if (args[1].equals("clear", true)) {
                for (module in moduleManager)
                    module.keyBind = Keyboard.KEY_NONE

                chat("Removed all binds.")
                return
            }
        }

        chat("§c§lBinds")
        moduleManager.forEach {
            if (it.keyBind != Keyboard.KEY_NONE)
                chat("§6> §c${it.getName()}: §a§l${Keyboard.getKeyName(it.keyBind)}")
        }

        chatSyntax("binds clear")
    }
}