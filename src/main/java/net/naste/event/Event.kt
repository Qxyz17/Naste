/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.event

abstract class Event

abstract class CancellableEvent : Event() {

    /**
     * Let you know if the event is cancelled
     *
     * @return state of cancel
     */
    var isCancelled = false
        private set

    /**
     * Allows you to cancel an event
     *
     * Note: It doesn't make sense to cancel a event within async handlers
     */
    fun cancelEvent() {
        isCancelled = true
    }

}

enum class EventState(val stateName: String) {
    PRE("PRE"), POST("POST"), // MotionEvent
    SEND("SEND"), RECEIVE("RECEIVE") // PacketEvent
}