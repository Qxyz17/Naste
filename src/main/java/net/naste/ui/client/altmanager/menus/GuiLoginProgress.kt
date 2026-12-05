/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.ui.client.altmanager.menus

import me.liuli.elixir.account.MinecraftAccount
import net.naste.lang.translationText
import net.naste.ui.client.altmanager.GuiAltManager.Companion.login
import net.naste.ui.font.AWTFontRenderer.Companion.assumeNonVolatile
import net.naste.utils.render.RenderUtils.drawLoadingCircle
import net.naste.utils.ui.AbstractScreen

class GuiLoginProgress(
    minecraftAccount: MinecraftAccount,
    success: () -> Unit,
    error: (Exception) -> Unit,
    done: () -> Unit
) : AbstractScreen() {

    init {
        login(minecraftAccount, success, error, done)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        assumeNonVolatile {
            drawDefaultBackground()
            drawLoadingCircle(width / 2f, height / 4f + 70)
            drawCenteredString(fontRendererObj, translationText(
                "Loggingintoaccount"), width / 2, height / 2 - 60, 16777215)
        }

        super.drawScreen(mouseX, mouseY, partialTicks)
    }

}