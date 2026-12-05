/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module

import net.naste.Naste.isStarting
import net.naste.config.Configurable
import net.naste.event.Listenable
import net.naste.features.module.modules.misc.GameDetector
import net.naste.file.FileManager.modulesConfig
import net.naste.file.FileManager.saveConfig
import net.naste.file.FileManager.valuesConfig
import net.naste.lang.translation
import net.naste.ui.client.hud.HUD
import net.naste.ui.client.hud.HUD.addNotification
import net.naste.ui.client.hud.element.elements.Arraylist
import net.naste.ui.client.hud.element.elements.Notification
import net.naste.ui.client.hud.element.elements.Notifications
import net.naste.utils.client.ClientUtils.LOGGER
import net.naste.utils.client.MinecraftInstance
import net.naste.utils.client.asResourceLocation
import net.naste.utils.client.chat
import net.naste.utils.client.playSound
import net.naste.utils.extensions.toLowerCamelCase
import net.naste.utils.kotlin.RandomUtils.nextFloat
import net.naste.utils.timing.TickedActions.clearTicked
import org.lwjgl.input.Keyboard

private val SPLIT_REGEX = "(?<=[a-z])(?=[A-Z])".toRegex()

open class Module(
    name: String,
    val category: Category,
    defaultKeyBind: Int = Keyboard.KEY_NONE,
    private val canBeEnabled: Boolean = true,
    private val forcedDescription: String? = null,

    // Adds spaces between lowercase and uppercase letters (KillAura -> Kill Aura)
    val spacedName: String = name.splitToSequence(SPLIT_REGEX).joinToString(separator = " "),
    subjective: Boolean = category == Category.RENDER,
    val gameDetecting: Boolean = canBeEnabled,
    defaultState: Boolean = false,
    defaultHidden: Boolean = false,
) : Configurable(name), MinecraftInstance, Listenable {

    init {
        if (subjective) {
            subjective()
        }
    }

    // Neko 兼容:bool() 转发给 boolean()
    fun bool(name: String, default: Boolean) = boolean(name, default)
    // Value that determines whether the module should depend on GameDetector
    private val onlyInGameValue = boolean("OnlyInGame", true) {
        GameDetector.state
    }.subjective().excludeWhen(!gameDetecting)

    // Module information

    // Get normal or spaced name
    fun getName(spaced: Boolean = Arraylist.spacedModulesValue.get()) = if (spaced) spacedName else name

    var keyBind = defaultKeyBind
        set(keyBind) {
            field = keyBind

            saveConfig(modulesConfig)
        }

    var isHidden: Boolean by boolean("Hide", defaultHidden).subjective().onChanged {
        saveConfig(modulesConfig)
    }

    private val resetValue = boolean("Reset", false).subjective().onChange { _, _ ->
        try {
            values.forEach { if (it !== this) it.resetValue() else return@forEach }
        } catch (any: Exception) {
            LOGGER.error("Failed to reset all values", any)
            chat("Failed to reset all values: ${any.message}")
        } finally {
            addNotification(Notification(this.spacedName, "Successfully reset settings"))
            saveConfig(valuesConfig)
        }
        return@onChange false
    }

    val description
        get() = forcedDescription ?: translation("module.${name.toLowerCamelCase()}.description")

    var slideStep = 0F

    // Current state of module
    var state = defaultState
        set(value) {
            if (field == value) return

            // Call toggle
            onToggle(value)

            // Clear ticked actions
            clearTicked()

            // Play sound and add notification
            if (!isStarting) {
                try {
                    val state = if (value) {
                        "Enabled" to Notifications.SeverityType.SUCCESS
                    } else {
                        "Disabled" to Notifications.SeverityType.RED_SUCCESS
                    }

                    val texts = translation("notification.module${state.first}", getName()).split(" ")
                    val (title, description) = texts[0] to texts[1]

                    mc.playSound("random.click".asResourceLocation())
                    HUD.notifications.find { it.title != title && it.description == description }.let {
                        if (it == null || it.fadeState.ordinal > 1) {
                            addNotification(Notification(title, description, severityType = state.second))
                            return@let
                        }

                        it.replaceModuleNotification(title, description, state.second)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Call on enabled or disabled
            if (value) {
                onEnable()

                if (canBeEnabled) field = true
            } else {
                onDisable()
                field = false
            }

            // Save module state
            saveConfig(modulesConfig)
        }

    // HUD
    val hue = nextFloat()
    var slide = 0F
    var yAnim = 0f

    // Tag
    open val tag: String?
        get() = null

    /**
     * Toggle module
     */
    fun toggle() {
        state = !state
    }

    /**
     * Called when module toggled
     */
    open fun onToggle(state: Boolean) {}

    /**
     * Called when module enabled
     */
    open fun onEnable() {}

    /**
     * Called when module disabled
     */
    open fun onDisable() {}

    /**
     * Called when module unregistered (for scripts)
     */
    open fun onUnregister() {}

    /**
     * Get value by [valueName]
     */
    fun getValue(valueName: String) = values.find { it.name.equals(valueName, ignoreCase = true) }

    /**
     * Get value via `module[valueName]`
     */
    operator fun get(valueName: String) = getValue(valueName)

    val isActive
        get() = !gameDetecting || !onlyInGameValue.get() || GameDetector.isInGame()

    /**
     * Events should be handled when module is enabled
     */
    override fun handleEvents() = state && isActive
}
