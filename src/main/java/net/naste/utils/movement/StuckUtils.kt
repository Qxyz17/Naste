package net.naste.utils.movement

object StuckUtils {
    @Volatile
    var moveTicks: Int = 0
        set(value) { field = value }

    fun stuck() {
        // 兼容空实现:Neko 的 stuck 用于卡住玩家位置
        // 水影没有对应机制,这里只做状态标记
    }

    fun stopStuck() {
        moveTicks = 0
    }
}