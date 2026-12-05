package net.naste.features.command.special

import net.naste.Naste.commandManager
import net.naste.chat.packet.packets.ServerRequestJWTPacket
import net.naste.features.command.Command
import net.naste.features.module.modules.misc.NasteChat
import net.naste.utils.io.MiscUtils
import net.naste.utils.kotlin.StringUtils

object ChatTokenCommand : Command("chattoken") {

    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        if (args.size <= 1) {
            chatSyntax("chattoken <set/copy/generate>")
            return
        }

        when (args[1].lowercase()) {
            "set" -> {
                if (args.size > 2) {
                    NasteChat.jwtToken = StringUtils.toCompleteString(args, 2)
                    NasteChat.jwt = true

                    if (NasteChat.state) {
                        NasteChat.state = false
                        NasteChat.state = true
                    }
                } else {
                    chatSyntax("chattoken set <token>")
                }
            }

            "generate" -> {
                if (!NasteChat.state) {
                    chat("§cError: §7NasteChat is disabled!")
                    return
                }

                NasteChat.client.sendPacket(ServerRequestJWTPacket())
            }

            "copy" -> {
                if (NasteChat.jwtToken.isEmpty()) {
                    chat("§cError: §7No token set! Generate one first using '${commandManager.prefix}chattoken generate'.")
                    return
                }

                MiscUtils.copy(NasteChat.jwtToken)
                chat("§aCopied to clipboard!")
            }
        }
    }

    override fun tabComplete(args: Array<String>): List<String> {
        if (args.isEmpty())
            return emptyList()

        return when (args.size) {
            1 -> {
                arrayOf("set", "generate", "copy")
                    .map { it.lowercase() }
                    .filter { it.startsWith(args[0], true) }
            }

            else -> emptyList()
        }
    }

}