/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.misc

import kotlinx.coroutines.delay
import net.naste.event.PacketEvent
import net.naste.event.async.loopSequence
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.minecraft.network.play.client.C01PacketChatMessage
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

object AtAllProvider :
    Module("AtAllProvider", Category.MISC, subjective = true, gameDetecting = false) {

    private val delay by intRange("Delay", 500..1000, 0..20000)

    private val retry by boolean("Retry", false)
    private val sendQueue = ArrayDeque<String>()
    private val retryQueue = ArrayDeque<String>()

    private val lock = ReentrantLock()

    override fun onDisable() {
        lock.withLock {
            sendQueue.clear()
            retryQueue.clear()
        }

        super.onDisable()
    }

    val onUpdate = loopSequence {
        lock.withLock {
            if (sendQueue.isEmpty()) {
                if (!retry || retryQueue.isEmpty())
                    return@loopSequence
                else
                    sendQueue += retryQueue
            }

            mc.thePlayer.sendChatMessage(sendQueue.removeFirst())
        }

        delay(delay.random().toLong())
    }

    val onPacket = handler<PacketEvent> { event ->
        if (event.packet !is C01PacketChatMessage)
            return@handler

        val message = event.packet.message

        if ("@a" !in message)
            return@handler

        lock.withLock {
            val selfName = mc.thePlayer.name
            for (playerInfo in mc.netHandler.playerInfoMap) {
                val playerName = playerInfo?.gameProfile?.name

                if (playerName == selfName)
                    continue

                // Replace out illegal characters
                val filteredName = playerName?.replace("[^a-zA-Z0-9_]", "")?.let {
                    message.replace("@a", it)
                } ?: continue

                sendQueue += filteredName
            }

            if (retry) {
                retryQueue.clear()
                retryQueue += sendQueue
            }
        }

        event.cancelEvent()
    }
}