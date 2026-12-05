package net.naste.utils.render

import org.lwjgl.opengl.GL11
import java.awt.Color

// 顶层函数(不是 RenderUtils 扩展),匹配 import net.naste.utils.render.drawRoundedGradientRectCorner
// 真实渐变实现,移植自 NekoBounce RenderUtils.kt:2142
fun drawRoundedGradientRectCorner(
    x: Float, y: Float, x1: Float, y1: Float, radius: Float, color: Int, color2: Int
) {
    var x = x
    var y = y
    var x1 = x1
    var y1 = y1

    fun setColour(c: Int) {
        val col = Color(c, true)
        GL11.glColor4f(col.red / 255f, col.green / 255f, col.blue / 255f, col.alpha / 255f)
    }

    setColour(-1)
    GL11.glEnable(GL11.GL_BLEND)
    GL11.glDisable(GL11.GL_TEXTURE_2D)
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
    GL11.glEnable(GL11.GL_LINE_SMOOTH)
    GL11.glShadeModel(GL11.GL_SMOOTH)

    GL11.glPushAttrib(0)
    GL11.glScaled(0.5, 0.5, 0.5)
    x *= 2f
    y *= 2f
    x1 *= 2f
    y1 *= 2f
    GL11.glEnable(GL11.GL_BLEND)
    GL11.glDisable(GL11.GL_TEXTURE_2D)
    setColour(color)
    GL11.glEnable(GL11.GL_LINE_SMOOTH)
    GL11.glShadeModel(GL11.GL_SMOOTH)
    GL11.glBegin(6)
    var i = 0
    while (i <= 90) {
        GL11.glVertex2d(
            (x + radius + Math.sin(i * Math.PI / 180.0) * radius * -1.0),
            (y + radius + Math.cos(i * Math.PI / 180.0) * radius * -1.0)
        )
        i += 3
    }
    setColour(color)
    i = 90
    while (i <= 180) {
        GL11.glVertex2d(
            (x + radius + Math.sin(i * Math.PI / 180.0) * radius * -1.0),
            (y1 - radius + Math.cos(i * Math.PI / 180.0) * radius * -1.0)
        )
        i += 3
    }
    setColour(color2)
    i = 0
    while (i <= 90) {
        GL11.glVertex2d(
            (x1 - radius + Math.sin(i * Math.PI / 180.0) * radius),
            (y1 - radius + Math.cos(i * Math.PI / 180.0) * radius)
        )
        i += 3
    }
    setColour(color2)
    i = 90
    while (i <= 180) {
        GL11.glVertex2d(
            (x1 - radius + Math.sin(i * Math.PI / 180.0) * radius),
            (y + radius + Math.cos(i * Math.PI / 180.0) * radius)
        )
        i += 3
    }
    GL11.glEnd()
    GL11.glEnable(GL11.GL_TEXTURE_2D)
    GL11.glDisable(GL11.GL_BLEND)
    GL11.glDisable(GL11.GL_LINE_SMOOTH)
    GL11.glDisable(GL11.GL_BLEND)
    GL11.glEnable(GL11.GL_TEXTURE_2D)
    GL11.glScaled(2.0, 2.0, 2.0)
    GL11.glPopAttrib()
}