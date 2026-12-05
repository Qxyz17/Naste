/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.command.commands

import net.naste.Naste.isStarting
import net.naste.Naste.moduleManager
import net.naste.features.command.Command
import net.naste.features.command.CommandManager
import net.naste.file.FileManager.accountsConfig
import net.naste.file.FileManager.clickGuiConfig
import net.naste.file.FileManager.friendsConfig
import net.naste.file.FileManager.hudConfig
import net.naste.file.FileManager.loadConfig
import net.naste.file.FileManager.modulesConfig
import net.naste.file.FileManager.valuesConfig
import net.naste.file.FileManager.xrayConfig
import net.naste.script.ScriptManager.disableScripts
import net.naste.script.ScriptManager.reloadScripts
import net.naste.script.ScriptManager.unloadScripts
import net.naste.ui.font.Fonts

object ReloadCommand : Command("reload", "configreload") {
    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        chat("Reloading...")
        isStarting = true

        chat("§c§lReloading commands...")
        CommandManager.registerCommands()

        disableScripts()
        unloadScripts()

        for (module in moduleManager)
            moduleManager.generateCommand(module)

        chat("§c§lReloading scripts...")
        reloadScripts()

        chat("§c§lReloading fonts...")
        Fonts.loadFonts()

        chat("§c§lReloading modules...")
        loadConfig(modulesConfig)


        chat("§c§lReloading values...")
        loadConfig(valuesConfig)

        chat("§c§lReloading accounts...")
        loadConfig(accountsConfig)

        chat("§c§lReloading friends...")
        loadConfig(friendsConfig)

        chat("§c§lReloading xray...")
        loadConfig(xrayConfig)

        chat("§c§lReloading HUD...")
        loadConfig(hudConfig)

        chat("§c§lReloading ClickGUI...")
        loadConfig(clickGuiConfig)

        isStarting = false
        chat("Reloaded.")
    }
}
