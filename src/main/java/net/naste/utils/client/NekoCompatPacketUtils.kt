package net.naste.utils.client

import net.minecraft.network.Packet

fun PacketUtils.sendPacket(packet: Packet<*>) {
    sendPacket(packet, false)
}