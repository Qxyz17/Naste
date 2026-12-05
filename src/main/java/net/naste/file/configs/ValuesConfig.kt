/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.file.configs

import com.google.gson.JsonObject
import net.naste.Naste
import net.naste.Naste.commandManager
import net.naste.Naste.moduleManager
import net.naste.cape.CapeService
import net.naste.features.module.modules.misc.NasteChat.jwtToken
import net.naste.features.special.ClientFixes
import net.naste.features.special.ClientRichPresence
import net.naste.file.FileConfig
import net.naste.file.FileManager
import net.naste.file.FileManager.PRETTY_GSON
import net.naste.file.configs.models.ClientConfiguration
import net.naste.ui.client.GuiMainMenu
import net.naste.ui.client.altmanager.menus.altgenerator.GuiTheAltening.Companion.apiKey
import net.naste.utils.attack.EntityUtils.Targets
import net.naste.utils.io.readJson
import java.io.*

class ValuesConfig(file: File) : FileConfig(file) {

    /**
     * Load config from file
     *
     * @throws IOException
     */
    @Throws(IOException::class)
    override fun loadConfig() {
        val json = file.readJson() as? JsonObject ?: return

        val prevVersion = json["ClientVersion"]?.asString ?: "unknown"
        // Compare the versions
        if (prevVersion != Naste.clientVersionText) {
            // Run backup
            FileManager.backupAllConfigs(prevVersion, Naste.clientVersionText)
        }

        for ((key, value) in json.entrySet()) {
            when {
                key.equals("CommandPrefix", true) -> {
                    commandManager.prefix = value.asString
                }

                key.equals(ClientRichPresence.name, true) -> {
                    ClientRichPresence.fromJson(value)
                }

                key.equals(Targets.name, true) -> {
                    Targets.fromJson(value)
                }

                key.equals(ClientFixes.name, true) -> {
                    ClientFixes.fromJson(value)
                }

                key.equals("thealtening", true) -> {
                    val jsonValue = value as JsonObject
                    if (jsonValue.has("API-Key")) apiKey = jsonValue["API-Key"].asString
                }

                key.equals("nastechat", true) -> {
                    val jsonValue = value as JsonObject
                    if (jsonValue.has("token")) jwtToken = jsonValue["token"].asString
                }

                key.equals("DonatorCape", true) -> {
                    val jsonValue = value as JsonObject
                    if (jsonValue.has("TransferCode")) {
                        CapeService.knownToken = jsonValue["TransferCode"].asString
                    }
                }

                key.equals(ClientConfiguration.name, true) -> {
                    ClientConfiguration.fromJson(value)
                }

                // Deprecated
                // Compatibility with old versions
                key.equals("background", true) -> {
                    val jsonValue = value as JsonObject
                    if (jsonValue.has("Enabled")) ClientConfiguration.customBackground = jsonValue["Enabled"].asBoolean
                    if (jsonValue.has("Particles")) ClientConfiguration.particles = jsonValue["Particles"].asBoolean
                }

                key.equals("popup", true) -> {
                    val jsonValue = value as JsonObject
                    if (jsonValue.has("lastWarningTime")) GuiMainMenu.lastWarningTime = jsonValue["lastWarningTime"].asLong
                }

                else -> {
                    val module = moduleManager[key] ?: continue

                    val jsonModule = value as JsonObject
                    for (moduleValue in module.values) {
                        val element = jsonModule[moduleValue.name]
                        if (element != null) moduleValue.fromJson(element)
                    }
                }
            }
        }
    }

    /**
     * Save config to file
     *
     * @throws IOException
     */
    @Throws(IOException::class)
    override fun saveConfig() {
        val jsonObject = JsonObject()
        jsonObject.run {
            addProperty("CommandPrefix", commandManager.prefix)
            addProperty("ClientVersion", Naste.clientVersionText)
        }

        jsonObject.add(ClientRichPresence.name, ClientRichPresence.toJson())

        jsonObject.add(Targets.name, Targets.toJson())

        jsonObject.add(ClientFixes.name, ClientFixes.toJson())

        val theAlteningObject = JsonObject()
        theAlteningObject.addProperty("API-Key", apiKey)
        jsonObject.add("thealtening", theAlteningObject)

        val nasteChatObject = JsonObject()
        nasteChatObject.addProperty("token", jwtToken)
        jsonObject.add("nastechat", nasteChatObject)

        val capeObject = JsonObject()
        capeObject.addProperty("TransferCode", CapeService.knownToken)
        jsonObject.add("DonatorCape", capeObject)

        jsonObject.add(ClientConfiguration.name, ClientConfiguration.toJson())

        for (module in moduleManager) {
            if (module.values.isEmpty()) continue

            val jsonModule = JsonObject()
            for (value in module.values) jsonModule.add(value.name, value.toJson())
            jsonObject.add(module.name, jsonModule)
        }

        val popupData = JsonObject()
        GuiMainMenu.lastWarningTime?.let { popupData.addProperty("lastWarningTime", it) }
        jsonObject.add("popup", popupData)

        file.writeText(PRETTY_GSON.toJson(jsonObject))
    }
}
