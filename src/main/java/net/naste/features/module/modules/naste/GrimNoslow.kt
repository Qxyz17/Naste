package net.naste.features.module.modules.naste

import net.naste.event.EventState
import net.naste.event.MotionEvent
import net.naste.event.SlowDownEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.utils.client.PacketUtils.sendPacket
import net.naste.utils.extensions.isMoving
import net.naste.utils.inventory.InventoryUtils
import net.naste.utils.inventory.SilentHotbar
import net.minecraft.item.ItemBow
import net.minecraft.item.ItemBucketMilk
import net.minecraft.item.ItemFood
import net.minecraft.item.ItemPotion
import net.minecraft.item.ItemSword
import net.minecraft.network.play.client.C07PacketPlayerDigging
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action.RELEASE_USE_ITEM
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement
import net.minecraft.util.BlockPos
import net.minecraft.util.EnumFacing

/**
 * GrimNoslow — 专门针对 Grim AC 的 NoSlow 绕过
 *
 * 核心模式 Grim2365 针对 oldgrim (2.3.65) 的时序漏洞：
 * 在 MotionEvent.PRE 发送 RELEASE_USE_ITEM，让 Grim 的移动预测器
 * 认为玩家已停止使用物品从而不施加减速；客户端保持 isUsingItem 状态，
 * vanilla 逻辑会在移动包之后自动发送 C08 恢复使用状态，吃东西/格挡不中断。 *
 * 其他模式借鉴 NekoBounce NoSlow 实现。 */
object GrimNoslow : Module("GrimNoslow", Category.NASTE, gameDetecting = false, spacedName = "GrimNoslow") {

    private val mode by choices(
        "Mode",
        arrayOf("Grim2365", "NCP", "UpdatedNCP", "AAC5", "SwitchItem", "InvalidC08", "Intave"),
        "Grim2365"
    )

    private val forwardMultiplier by float("ForwardMultiplier", 1f, 0.2f..1f)
    private val strafeMultiplier by float("StrafeMultiplier", 1f, 0.2f..1f)

    private val onlyMove by boolean("OnlyMove", true)
    private val sword by boolean("Sword", false)
    private val consume by boolean("Consume", false)
    private val bow by boolean("Bow", true)

    // UpdatedNCP 模式用
    private var shouldSwap = false

    override fun onDisable() {
        shouldSwap = false
    }

    val onMotion = handler<MotionEvent> { event ->
        val player = mc.thePlayer ?: return@handler
        val heldItem = player.heldItem ?: return@handler

        if (onlyMove && !player.isMoving)
            return@handler

        val isUsingItem = player.isUsingItem
        if (!isUsingItem && !shouldSwap)
            return@handler

        val item = heldItem.item
        val isSword = sword && item is ItemSword
        val isConsume = consume && (item is ItemFood || item is ItemPotion || item is ItemBucketMilk)
        val isBow = bow && item is ItemBow

        if (!isSword && !isConsume && !isBow)
            return@handler

        when (mode.lowercase()) {
            // ============================================================
            // Grim2365 — 针对 oldgrim (2.3.65) 的时序绕过
            // PRE 发 RELEASE_USE_ITEM 欺骗 Grim 移动预测
            // 不手动发 C08，依赖 vanilla 自动发送（在移动包之后到达）
            // ============================================================
            "grim2365" -> {
                if (event.eventState == EventState.PRE) {
                    sendPacket(
                        C07PacketPlayerDigging(
                            RELEASE_USE_ITEM,
                            BlockPos.ORIGIN,
                            EnumFacing.DOWN
                        )
                    )
                }
                // POST 阶段不做任何事，vanilla 会自动发 C08
            }

            // ============================================================
            // NCP — PRE RELEASE + POST C08
            // ============================================================
            "ncp" -> {
                when (event.eventState) {
                    EventState.PRE -> sendPacket(
                        C07PacketPlayerDigging(RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN)
                    )

                    EventState.POST -> sendPacket(
                        C08PacketPlayerBlockPlacement(
                            BlockPos(-1, -1, -1), 255, heldItem, 0f, 0f, 0f
                        )
                    )

                    else -> return@handler
                }
            }

            // ============================================================
            // UpdatedNCP — POST C08 + shouldSwap 机制
            // ============================================================
            "updatedncp" -> {
                if (event.eventState == EventState.POST && shouldSwap) {
                    updateSlot()
                    sendPacket(C08PacketPlayerBlockPlacement(BlockPos.ORIGIN, 255, heldItem, 0f, 0f, 0f))
                    shouldSwap = false
                }
            }

            // ============================================================
            // AAC5 — POST C08 用无效位置
            // ============================================================
            "aac5" -> {
                if (event.eventState == EventState.POST) {
                    sendPacket(
                        C08PacketPlayerBlockPlacement(BlockPos(-1, -1, -1), 255, heldItem, 0f, 0f, 0f)
                    )
                }
            }

            // ============================================================
            // SwitchItem — 切换快捷栏槽位
            // ============================================================
            "switchitem" -> {
                if (event.eventState == EventState.PRE) {
                    updateSlot()
                }
            }

            // ============================================================
            // InvalidC08 — 每 3 tick 发无效 C08
            // ============================================================
            "invalidc08" -> {
                if (event.eventState == EventState.PRE) {
                    if (InventoryUtils.hasSpaceInInventory()) {
                        if (player.ticksExisted % 3 == 0)
                            sendPacket(
                                C08PacketPlayerBlockPlacement(
                                    BlockPos(-1, -1, -1), 1, null, 0f, 0f, 0f
                                )
                            )
                    }
                }
            }

            // ============================================================
            // Intave — PRE RELEASE_USE_ITEM
            // ============================================================
            "intave" -> {
                if (event.eventState == EventState.PRE) {
                    sendPacket(C07PacketPlayerDigging(RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.UP))
                }
            }
        }
    }

    val onSlowDown = handler<SlowDownEvent> { event ->
        val player = mc.thePlayer ?: return@handler
        val heldItem = player.heldItem ?: return@handler

        if (onlyMove && !player.isMoving)
            return@handler

        val item = heldItem.item
        val isSword = sword && item is ItemSword
        val isConsume = consume && (item is ItemFood || item is ItemPotion || item is ItemBucketMilk)
        val isBow = bow && item is ItemBow

        if (!isSword && !isConsume && !isBow)
            return@handler

        if (!player.isUsingItem)
            return@handler

        event.forward = forwardMultiplier
        event.strafe = strafeMultiplier
    }

    /**
     * SwitchItem / UpdatedNCP 用：静默切换到下一个槽位再切回来     */
    private fun updateSlot() {
        SilentHotbar.selectSlotSilently(this, (SilentHotbar.currentSlot + 1) % 9, immediate = true)
        SilentHotbar.resetSlot(this, true)
    }
}
