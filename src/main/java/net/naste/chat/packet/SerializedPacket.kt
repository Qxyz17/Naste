/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.chat.packet

import com.google.gson.annotations.SerializedName
import net.naste.chat.packet.packets.Packet

/**
 * Serialized packet
 *
 * @param packetName name of packet
 * @param packetContent content of packet
 */
data class SerializedPacket(
    @SerializedName("m")
    val packetName: String,

    @SerializedName("c")
    val packetContent: Packet?
)