/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste

import com.formdev.flatlaf.themes.FlatMacLightLaf
import kotlinx.coroutines.launch
import net.naste.api.ClientUpdate
import net.naste.api.ClientUpdate.gitInfo
import net.naste.api.loadSettings
import net.naste.cape.CapeService
import net.naste.event.ClientShutdownEvent
import net.naste.event.EventManager
import net.naste.event.StartupEvent
import net.naste.features.command.CommandManager
import net.naste.features.command.CommandManager.registerCommands
import net.naste.features.module.ModuleManager
import net.naste.features.module.ModuleManager.registerModules
import net.naste.features.special.BungeeCordSpoof
import net.naste.features.special.ClientFixes
import net.naste.features.special.ClientRichPresence
import net.naste.features.special.ClientRichPresence.showRPCValue
import net.naste.file.FileManager
import net.naste.file.FileManager.loadAllConfigs
import net.naste.file.FileManager.saveAllConfigs
import net.naste.file.configs.models.ClientConfiguration.updateClientWindow
import net.naste.lang.LanguageManager.loadLanguages
import net.naste.script.ScriptManager
import net.naste.script.ScriptManager.enableScripts
import net.naste.script.ScriptManager.loadScripts
import net.naste.script.remapper.Remapper
import net.naste.script.remapper.Remapper.loadSrg
import net.naste.tabs.BlocksTab
import net.naste.tabs.ExploitsTab
import net.naste.tabs.HeadsTab
import net.naste.ui.client.altmanager.GuiAltManager.Companion.loadActiveGenerators
import net.naste.ui.client.clickgui.ClickGui
import net.naste.ui.client.hud.HUD
import net.naste.ui.font.Fonts
import net.naste.utils.client.BlinkUtils
import net.naste.utils.client.ClassUtils.hasForge
import net.naste.utils.client.ClientUtils.LOGGER
import net.naste.utils.client.ClientUtils.disableFastRender
import net.naste.utils.client.PacketUtils
import net.naste.utils.inventory.InventoryManager
import net.naste.utils.inventory.InventoryUtils
import net.naste.utils.inventory.SilentHotbar
import net.naste.utils.io.MiscUtils
import net.naste.utils.io.MiscUtils.showErrorPopup
import net.naste.utils.kotlin.SharedScopes
import net.naste.utils.movement.BPSUtils
import net.naste.utils.movement.MovementUtils
import net.naste.utils.movement.TimerBalanceUtils
import net.naste.utils.render.MiniMapRegister
import net.naste.utils.render.shader.Background
import net.naste.utils.rotation.RotationUtils
import net.naste.utils.timing.TickedActions
import net.naste.utils.timing.WaitTickUtils
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Future
import javax.swing.UIManager

object Naste {

    /**
     * Client Information
     *
     * This has all the basic information.
     */
    const val CLIENT_NAME = "Naste"
    const val CLIENT_AUTHOR = "Naste"
    const val CLIENT_CLOUD = "https://cloud.liquidbounce.net/LiquidBounce"
    const val CLIENT_WEBSITE = "liquidbounce.net"
    const val CLIENT_GITHUB = "https://github.com/CCBlueX/LiquidBounce"

    const val MINECRAFT_VERSION = "1.8.9"
    
    val clientVersionText = gitInfo["git.build.version"]?.toString() ?: "unknown"
    val clientVersionNumber = clientVersionText.substring(1).toIntOrNull() ?: 0 // version format: "b<VERSION>" on legacy
    val clientCommit = gitInfo["git.commit.id.abbrev"]?.let { "git-$it" } ?: "unknown"
    val clientBranch = gitInfo["git.branch"]?.toString() ?: "unknown"

    /**
     * Defines if the client is in development mode.
     * This will enable update checking on commit time instead of regular legacy versioning.
     */
    const val IN_DEV = false

    val clientTitle = "Naste"

    var isStarting = true

    // Managers
    val moduleManager = ModuleManager
    val commandManager = CommandManager
    val eventManager = EventManager
    val fileManager = FileManager
    val scriptManager = ScriptManager

    // HUD & ClickGUI
    val hud = HUD

    val clickGui = ClickGui

    // Menu Background
    var background: Background? = null

    // Discord RPC
    val clientRichPresence = ClientRichPresence

    /**
     * Start IO tasks
     */
    fun preload(): Future<*> {

        net.naste.utils.client.javaVersion

        // Change theme of Swing
        UIManager.setLookAndFeel(FlatMacLightLaf())

        val future = CompletableFuture<Unit>()

        SharedScopes.IO.launch {
            try {
                LOGGER.info("Starting preload tasks of $CLIENT_NAME")

                // Download and extract fonts
                Fonts.downloadFonts()

                // Check update
                ClientUpdate.reloadNewestVersion()

                // Load languages
                loadLanguages()

                // Load alt generators
                loadActiveGenerators()

                // Load SRG file
                loadSrg()

                LOGGER.info("Preload tasks of $CLIENT_NAME are completed!")

                future.complete(Unit)
            } catch (e: Exception) {
                future.completeExceptionally(e)
            }
        }

        return future
    }

    /**
     * Execute if client will be started
     */
    fun startClient() {
        isStarting = true

        LOGGER.info("Starting $CLIENT_NAME $clientVersionText $clientCommit, by $CLIENT_AUTHOR")

        try {
            // Load client fonts
            Fonts.loadFonts()

            // Register listeners
            RotationUtils
            ClientFixes
            BungeeCordSpoof
            CapeService
            InventoryUtils
            InventoryManager
            MiniMapRegister
            TickedActions
            MovementUtils
            PacketUtils
            TimerBalanceUtils
            BPSUtils
            WaitTickUtils
            SilentHotbar
            BlinkUtils

            // Load settings
            loadSettings(false) {
                LOGGER.info("Successfully loaded ${it.size} settings.")
            }

            // Register commands
            registerCommands()

            // Setup module manager and register modules
            registerModules()

            runCatching {
                // Remapper
                loadSrg()

                if (!Remapper.mappingsLoaded) {
                    error("Failed to load SRG mappings.")
                }

                // ScriptManager
                loadScripts()
                enableScripts()
            }.onFailure {
                LOGGER.error("Failed to load scripts.", it)
            }

            // Load configs
            loadAllConfigs()

            // Update client window
            updateClientWindow()

            // Tabs (Only for Forge!)
            if (hasForge()) {
                BlocksTab()
                ExploitsTab()
                HeadsTab()
            }

            // Disable Optifine FastRender
            disableFastRender()

            // Setup Discord RPC
            if (showRPCValue) {
                SharedScopes.IO.launch {
                    try {
                        clientRichPresence.setup()
                    } catch (throwable: Throwable) {
                        LOGGER.error("Failed to setup Discord RPC.", throwable)
                    }
                }
            }

            // Login into known token if not empty
            if (CapeService.knownToken.isNotBlank()) {
                SharedScopes.IO.launch {
                    runCatching {
                        CapeService.login(CapeService.knownToken)
                    }.onFailure {
                        LOGGER.error("Failed to login into known cape token.", it)
                    }.onSuccess {
                        LOGGER.info("Successfully logged in into known cape token.")
                    }
                }
            }

            // Refresh cape service
            CapeService.refreshCapeCarriers {
                LOGGER.info("Successfully loaded ${it.size} cape carriers.")
            }

            // Load background
            FileManager.loadBackground()
        } catch (e: Exception) {
            LOGGER.error("Failed to start client: ${e.message}")
            e.showErrorPopup()
        } finally {
            // Set is starting status
            isStarting = false

            // 已移除客户端更新备份提示弹窗

            EventManager.call(StartupEvent)
            LOGGER.info("Successfully started client")
        }
    }

    /**
     * Execute if client will be stopped
     */
    fun stopClient() {
        // Call client shutdown
        EventManager.call(ClientShutdownEvent)

        // Stop all CoroutineScopes
        SharedScopes.stop()

        // Save all available configs
        saveAllConfigs()
    }

}
