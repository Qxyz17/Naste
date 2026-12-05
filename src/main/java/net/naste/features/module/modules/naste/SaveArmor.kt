/*
 * NekoBounce Hacked Client
 * A free open source mixin-based injection hacked client for Minecraft using Minecraft Forge.
 * https://github.com/RouQingNeko1024/NekoBounce
 * Code By GoldBounce,Lizz,NightSky,FDP
 * https://github.com/SkidderMC/FDPClient
 * https://github.com/qm123pz/NightSky-Client
 * https://github.com/bzym2/GoldBounce/
 */
//SKID SuperBounce
//By NekoBanka
package net.naste.features.module.modules.naste

import net.naste.utils.inventory.durability
import net.naste.event.ClickWindowEvent
import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.minecraft.item.Item
import net.minecraft.item.ItemArmor
import net.minecraft.item.ItemStack
import net.minecraft.enchantment.Enchantment
import net.minecraft.enchantment.EnchantmentHelper

object SaveArmor : Module("SaveArmor", Category.NASTE) {

    /**
     * 每类护甲最多保留几套(头盔/胸甲/护腿/靴子各算一类)
     * 默认 2 套:一套战斗中穿,一套备用替换     */
    val maxStore by int("MaxStore", 1, 1..5)

    private var pass = false

    /**
     * 统计背包中每类护甲的数量
     * type: 0=头盔, 1=胸甲, 2=护腿, 3=靴子
     */
    private fun countArmorByType(): IntArray {
        val counts = IntArray(4)
        for (i in 9 until 45) {
            val stack = mc.thePlayer?.inventoryContainer?.getSlot(i)?.stack ?: continue
            if (stack.item !is ItemArmor) continue
            val type = Item.getIdFromItem(stack.item) - 310
            if (type in 0..3) counts[type]++
        }
        return counts
    }

    /**
     * 检查是否需要处理:任一类护甲超过 maxStore 才丢多余的     */
    private fun shouldProcess(): Boolean {
        return countArmorByType().any { it > maxStore }
    }

    /**
     * 获取护甲评分(保留更好的,丢更差的)
     * 综合:基础防御 + 耐久 + 保护附魔 + 其他附魔
     */
    private fun getArmorScore(stack: ItemStack): Double {
        val armor = stack.item as ItemArmor
        var score = armor.damageReduceAmount.toDouble()  // 基础防御值
        // 耐久度
        score += stack.durability * 0.01

        // 保护附魔等级
        val protection = EnchantmentHelper.getEnchantmentLevel(
            Enchantment.protection.effectId, stack
        )
        score += protection * 2.0

        for (enchantId in intArrayOf(0, 1, 2, 3, 4, 5, 6, 7)) {
            val level = EnchantmentHelper.getEnchantmentLevel(enchantId, stack)
            score += level * 0.5
        }

        return score
    }

    val onUpdate = handler<UpdateEvent> {
        if (!shouldProcess()) return@handler

        val counts = countArmorByType()
        val targetType = (0..3).firstOrNull { counts[it] > maxStore } ?: return@handler

        // 收集该类型所有护甲及其评分
        val armorList = mutableListOf<Pair<Int, Double>>()  // (slotId, score)
        for (i in 9 until 45) {
            val stack = mc.thePlayer?.inventoryContainer?.getSlot(i)?.stack ?: continue
            if (stack.item !is ItemArmor) continue
            val type = Item.getIdFromItem(stack.item) - 310
            if (type == targetType) {
                armorList.add(i to getArmorScore(stack))
            }
        }

        // 按评分从高到低排序,保留前 maxStore 个,丢掉其余
        val toKeep = armorList.sortedByDescending { it.second }.take(maxStore).map { it.first }.toSet()

        // 丢掉评分最低的护甲(超过 maxStore 的部分)
        for ((slotId, _) in armorList) {
            if (slotId !in toKeep && counts[targetType] > maxStore) {
                pass = true
                mc.playerController.windowClick(
                    mc.thePlayer?.openContainer?.windowId ?: 0,
                    slotId, 1, 4, mc.thePlayer
                )
                pass = false
                counts[targetType]--
            }
        }
    }

    /**
     * 阻止玩家手动丢弃保留中的护甲(防止误操作)
     */
    val onClickWindow = handler<ClickWindowEvent> { event ->
        if (event.slotId == -999) return@handler
        val stack = mc.thePlayer?.inventoryContainer?.getSlot(event.slotId)?.stack ?: return@handler
        val id = Item.getIdFromItem(stack.item)
        if (event.mode == 4 && stack.item is ItemArmor && id in 310..313) {
            if (!pass) event.cancelEvent()
        }
    }

    /**
     * 兼容 InventoryCleaner:开启时让 InventoryCleaner 保留所有护甲
     * 和 ArmorBreak 的剑一样,防止被自动整理丢掉
     */
    fun isArmorWorthKeeping(stack: ItemStack, stacks: List<ItemStack?>): Boolean {
        if (!state) return false
        val type = Item.getIdFromItem(stack.item) - 310
        if (type !in 0..3) return false

        val sameTypeArmors = stacks.filter {
            it != null && it!!.item is ItemArmor && Item.getIdFromItem(it!!.item) - 310 == type
        }

        val topArmors = sameTypeArmors
            .sortedByDescending { getArmorScore(it!!) }
            .take(maxStore)

        return stack in topArmors
    }
}