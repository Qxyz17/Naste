/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.special

import io.netty.buffer.Unpooled
import net.naste.config.Configurable
import net.naste.event.Listenable
import net.naste.event.PacketEvent
import net.naste.event.handler
import net.naste.utils.client.ClientUtils.LOGGER
import net.naste.utils.client.MinecraftInstance
import net.minecraft.network.PacketBuffer
import net.minecraft.network.play.client.C17PacketCustomPayload

object ClientFixes : Configurable("Features"), MinecraftInstance, Listenable {

    var fmlFixesEnabled by boolean("AntiForge", true)

    var blockFML by boolean("AntiForgeFML", true)

    var blockProxyPacket by boolean("AntiForgeProxy", true)

    var blockPayloadPackets by boolean("AntiForgePayloads", true)

    var blockResourcePackExploit by boolean("FixResourcePackExploit", true)

    val possibleBrands = arrayOf(
        "Vanilla",
        "Forge",
        "LunarClient",
        "CheatBreaker",
        "LabyMod",
        "Geyser"
    )

    var clientBrand by choices("ClientBrand", possibleBrands, "Vanilla")

    var bungeeSpoofValue = boolean("BungeeSpoof", false)

    var autoReconnectDelayValue = int("AutoReconnectDelay", 5000, AutoReconnect.MIN..AutoReconnect.MAX).onChanged { value ->
        AutoReconnect.isEnabled = value < AutoReconnect.MAX
    }

    val onPacket = handler<PacketEvent> { event ->
        runCatching {
            val packet = event.packet

            if (mc.isIntegratedServerRunning || !fmlFixesEnabled) {
                return@runCatching
            }

            when {
                blockProxyPacket && packet.javaClass.name == "net.minecraftforge.fml.common.network.internal.FMLProxyPacket" -> {
                    event.cancelEvent()
                    return@runCatching
                }

                packet is C17PacketCustomPayload -> when {
                    blockPayloadPackets && !packet.channelName.startsWith("MC|") -> {
                        event.cancelEvent()
                    }
                    packet.channelName == "MC|Brand" -> {
                        packet.data = PacketBuffer(Unpooled.buffer()).writeString(
                            when (clientBrand) {
                                "Vanilla" -> "vanilla"
                                "LunarClient" -> "lunarclient:v2.18.2-2452"
                                "CheatBreaker" -> "CB"
                                "LabyMod" -> "labymod"
                                "Geyser" -> "geyser"
                                else -> {
                                    // do nothing
                                    return@runCatching
                                }
                            }
                        )
                    }
                }
            }
        }.onFailure {
            LOGGER.error("Failed to handle packet on client fixes.", it)
        }
    }

}