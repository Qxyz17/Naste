package net.naste.features.command.special

import net.naste.features.command.Command
import net.naste.features.module.modules.misc.NasteChat
import net.naste.utils.kotlin.StringUtils

object NasteChatCommand : Command("chat", "lc", "irc") {

    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        if (args.size > 1) {
            if (!NasteChat.state) {
                chat("§cError: §7NasteChat is disabled!")
                return
            }

            if (!NasteChat.client.isConnected()) {
                chat("§cError: §7NasteChat is currently not connected to the server!")
                return
            }

            val message = StringUtils.toCompleteString(args, 1)

            NasteChat.client.sendMessage(message)
        } else
            chatSyntax("chat <message>")
    }
}