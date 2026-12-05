/**
 * NekoBounce 兼容:Ping 欺骗工具类
 * @author FireFly_Legit (移植自 NekoBounce utils/client/PingSpoofUtils.kt)
 * 依赖: utils.client.PacketUtils.schedulePacketProcess (Naste 原生有)
 *       features.module.modules.combat.KillAura.state (Naste 原生有)
 */
package net.naste.utils.client

import net.naste.features.module.modules.combat.KillAura
import net.minecraft.network.Packet
import net.minecraft.network.play.client.C0CPacketInput
import net.minecraft.network.play.server.*

object PingSpoofUtils {

    private data class DelayedPacket(val packet: Packet<*>, val timestamp: Long, val delay: Int)

    private val packetQueue = mutableListOf<DelayedPacket>()

    /**
     * 延迟处理数据包,实现 ping 欺骗
     * @param packet 要处理的数据包
     * @param pingOnly 只欺骗 ping 相关包(S32/S00)
     * @param onlyKillAura 只在 KillAura 启用时生效
     * @param spoofDelay 延迟毫秒
     * @param delayMode Velocity 延迟模式(此模式下 S12 速度包不拦)
     * @return true=拦截并加入延迟队列;false=放过
     */
    fun spoof(
        packet: Packet<*>,
        pingOnly: Boolean = true,
        onlyKillAura: Boolean = false,
        spoofDelay: Int = 500,
        delayMode: Boolean = false,
        killAuraState: Boolean = KillAura.state
    ): Boolean {
        if (onlyKillAura && !killAuraState) return false

        val shouldDelay = if (pingOnly) {
            packet is S32PacketConfirmTransaction || packet is S00PacketKeepAlive
        } else {
            packet is S32PacketConfirmTransaction || packet is S00PacketKeepAlive
                    || packet is S19PacketEntityStatus
                    || (packet is S12PacketEntityVelocity && !delayMode)
                    || packet is S08PacketPlayerPosLook
                    || packet is C0CPacketInput
        }

        if (shouldDelay) {
            synchronized(packetQueue) {
                packetQueue.add(DelayedPacket(packet, System.currentTimeMillis(), spoofDelay))
            }
            return true
        }
        return false
    }

    /** 游戏循环中定期调用:把到期的延迟包交给 PacketUtils 处理队列 */
    fun processQueue(all: Boolean = false) {
        synchronized(packetQueue) {
            val iter = packetQueue.iterator()
            while (iter.hasNext()) {
                val d = iter.next()
                if (all || System.currentTimeMillis() >= d.timestamp + d.delay) {
                    PacketUtils.schedulePacketProcess(d.packet)
                    iter.remove()
                }
            }
        }
    }

    /** 立即停止欺骗并 flush 全部延迟包 */
    fun stopSpoof() {
        processQueue(all = true)
        clearQueue()
    }

    /** stopSpoof 别名 */
    fun reset() = stopSpoof()

    val queueSize: Int
        get() = synchronized(packetQueue) { packetQueue.size }

    fun clearQueue() {
        synchronized(packetQueue) { packetQueue.clear() }
    }

    val hasPackets: Boolean
        get() = queueSize > 0

    /** 处理队列并返回是否还有剩余 */
    fun tick(): Boolean {
        processQueue()
        return hasPackets
    }
}