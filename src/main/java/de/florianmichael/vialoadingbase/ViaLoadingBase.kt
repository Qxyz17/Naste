package de.florianmichael.vialoadingbase

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion

class ViaLoadingBase private constructor() {
    val targetVersion: ProtocolVersion = ProtocolVersion.v1_8

    companion object {
        private val instance = ViaLoadingBase()
        fun getInstance(): ViaLoadingBase = instance
    }
}