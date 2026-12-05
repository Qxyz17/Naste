package net.naste.features.command.special

import net.naste.features.command.Command
import net.naste.features.module.modules.misc.NasteChat
import net.naste.utils.kotlin.StringUtils

object PrivateChatCommand : Command("pchat", "privatechat", "lcpm") {

    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        if (args.size > 2) {
            if (!NasteChat.state) {
                chat("§cError: §7NasteChat is disabled!")
                return
            }

            if (!NasteChat.client.isConnected()) {
                chat("§cError: §7NasteChat is currently not connected to the server!")
                return
            }

            val target = args[1]
            val message = StringUtils.toCompleteString(args, 2)

            NasteChat.client.sendPrivateMessage(target, message)
            chat("Message was successfully sent.")
        } else
            chatSyntax("pchat <username> <message>")
    }
}