package net.naste.features.module.modules.render

import net.naste.event.AttackEvent
import net.naste.event.Render2DEvent
import net.naste.event.Render3DEvent
import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.features.module.modules.render.ClickGUI.guiColor
import net.naste.utils.render.WorldToScreen
import net.naste.utils.timing.MSTimer
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.WorldRenderer
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MathHelper
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11
import org.lwjgl.util.vector.Vector3f
import java.awt.Color
import kotlin.math.cos
import kotlin.math.sin

/**
 * MoonLight TargetESP 移植
 * 攻击目标时显示标记，5 种模式：Points / Ghost / Image / Exhi / Circle
 */
object TargetESP : Module("TargetESP", Category.RENDER) {

    private val mode by choices(
        "MarkMode",
        arrayOf("Points", "Ghost", "Image", "Exhi", "Circle"),
        "Points"
    )
    private val imageMode by choices(
        "ImageMode",
        arrayOf("Rectangle", "QuadStapple", "TriangleStapple", "TriangleStipple"),
        "Rectangle"
    ) { mode == "Image" }
    private val circleSpeed by float("CircleSpeed", 2f, 1f..5f) { mode == "Circle" }
    private val onlyPlayer by boolean("OnlyPlayer", true)

    private var target: EntityLivingBase? = null
    private val timer = MSTimer()
    private val startTime = System.currentTimeMillis()

    private var alphaValue = 0f
    private var fadeDir = 0

    private var prevCircleStep = 0.0
    private var circleStep = 0.0

    // Image 模式：在 onRender3D（3D 矩阵正确时）计算屏幕坐标缓存，onRender2D 直接用
    private var cachedScreenX = 0f
    private var cachedScreenY = 0f
    private var hasCachedPos = false

    private val glowCircle = ResourceLocation("naste/targetesp/glow_circle.png")
    private val rectangleTex = ResourceLocation("naste/targetesp/rectangle.png")
    private val quadstapple = ResourceLocation("naste/targetesp/quadstapple.png")
    private val trianglestapple = ResourceLocation("naste/targetesp/trianglestapple.png")
    private val trianglestipple = ResourceLocation("naste/targetesp/trianglestipple.png")

    // ==================== 事件 ====================

    val onAttack = handler<AttackEvent> { event ->
        val entity = event.targetEntity
        if (entity is EntityLivingBase && (!onlyPlayer || entity is EntityPlayer)) {
            target = entity
            fadeDir = 1
            timer.reset()
        }
    }

    val onUpdate = handler<UpdateEvent> {
        when {
            fadeDir == 1 -> {
                alphaValue += 0.08f
                if (alphaValue >= 1f) { alphaValue = 1f; fadeDir = 0 }
            }
            fadeDir == -1 -> {
                alphaValue -= 0.04f
                if (alphaValue <= 0f) { alphaValue = 0f; target = null; fadeDir = 0 }
            }
        }
        if (target != null && timer.hasTimePassed(100) && fadeDir != -1) {
            fadeDir = -1
        }
    }

    val onRender3D = handler<Render3DEvent> {
        val t = target ?: return@handler
        if (alphaValue <= 0.01f) return@handler

        // Image 模式：在 3D 阶段计算屏幕坐标缓存（此时矩阵是 3D 透视+相机旋转，不含 -renderPos 平移）
        if (mode.lowercase() == "image") {
            hasCachedPos = false
            val pos = projectTargetTop(t)
            if (pos != null) {
                cachedScreenX = pos[0]
                cachedScreenY = pos[1]
                hasCachedPos = true
            }
            return@handler
        }

        GlStateManager.pushMatrix()
        try {
            when (mode.lowercase()) {
                "points" -> renderPoints(t)
                "exhi" -> renderExhi(t)
                "ghost" -> renderGhost(t)
                "circle" -> renderCircle(t)
            }
        } finally {
            GlStateManager.popMatrix()
            GlStateManager.color(1f, 1f, 1f, 1f)
        }
    }

    val onRender2D = handler<Render2DEvent> {
        val t = target ?: return@handler
        if (mode.lowercase() != "image") return@handler
        if (alphaValue <= 0.01f) return@handler
        if (!hasCachedPos) return@handler

        val dst = mc.thePlayer?.getDistanceToEntity(t) ?: 0f
        val scale = (1f - MathHelper.clamp_float(kotlin.math.abs(dst - 6f) / 60f, 0f, 0.75f))
        drawTargetESP2D(cachedScreenX, cachedScreenY, scale)
    }

    // ==================== Points: 三层旋转光点 ====================

    private fun renderPoints(t: EntityLivingBase) {
        val pt = mc.timer.renderPartialTicks
        val mx = interp(t.lastTickPosX, t.posX, pt) - mc.renderManager.renderPosX
        val my = interp(t.lastTickPosY, t.posY, pt) - mc.renderManager.renderPosY + t.height / 1.6f
        val mz = interp(t.lastTickPosZ, t.posZ, pt) - mc.renderManager.renderPosZ

        var time = (((System.currentTimeMillis() - startTime) / 1500f) +
                (sin(((System.currentTimeMillis() - startTime) / 1500f).toDouble()) / 10.0)).toFloat()

        var pl = 0f
        var fa = false

        GlStateManager.disableLighting()
        GlStateManager.enableBlend()
        GlStateManager.depthMask(false)
        GlStateManager.disableCull()
        GlStateManager.shadeModel(7425)
        GlStateManager.tryBlendFuncSeparate(770, 1, 0, 1)

        for (iter in 0 until 3) {
            var i = time * 360f
            while (i < time * 360f + 90f) {
                val max = time * 360f + 90f
                val dc = (i - (time * 360f - 45f)) / (max - (time * 360f - 45f))
                val rf = 0.6f
                val rad = Math.toRadians(i.toDouble())
                val plY = pl + sin(rad * 1.2) * 0.1

                val c1 = applyOpacity(color(0), alphaValue).rgb
                val c2 = applyOpacity(color(90), alphaValue).rgb

                GlStateManager.pushMatrix()
                GlStateManager.translate(mx, my, mz)
                GlStateManager.rotate(-mc.renderManager.playerViewY, 0f, 1f, 0f)
                GlStateManager.rotate(mc.renderManager.playerViewX, 1f, 0f, 0f)

                val q = (if (fa) 0.15f else 0.25f) *
                        (kotlin.math.max(if (fa) 0.15f else 0.25f, if (fa) dc else (1f + (0.4f - dc)) / 2f) + 0.45f)
                val size = q * 2f

                drawQuad3D(
                    glowCircle,
                    (cos(rad) * rf - size / 2f).toFloat(),
                    (plY - 0.7).toFloat(),
                    (sin(rad) * rf - size / 2f).toFloat(),
                    size, size, c1, c2, c2, c1
                )

                GlStateManager.popMatrix()
                i += 2f
            }
            time *= -1.025f
            fa = !fa
            pl += 0.45f
        }

        // 恢复状态
        GlStateManager.shadeModel(7424)
        GlStateManager.depthMask(true)
        GlStateManager.enableCull()
        GlStateManager.disableBlend()
        GlStateManager.enableLighting()
    }

    // ==================== Exhi: 发光包围盒 ====================

    private fun renderExhi(t: EntityLivingBase) {
        val pt = mc.timer.renderPartialTicks
        val x = interp(t.prevPosX, t.posX, pt) - mc.renderManager.renderPosX
        val y = interp(t.prevPosY, t.posY, pt) - mc.renderManager.renderPosY
        val z = interp(t.prevPosZ, t.posZ, pt) - mc.renderManager.renderPosZ

        val color = when {
            t.hurtTime > 3 -> Color(200, 255, 100, (75 * alphaValue).toInt().coerceIn(0, 255))
            t.hurtTime < 3 -> Color(235, 40, 40, (75 * alphaValue).toInt().coerceIn(0, 255))
            else -> Color(255, 255, 255, (75 * alphaValue).toInt().coerceIn(0, 255))
        }

        GlStateManager.translate(x, y, z)
        GlStateManager.enableBlend()
        GlStateManager.disableTexture2D()
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
        GlStateManager.shadeModel(7425)
        GlStateManager.depthMask(false)

        val bb = t.entityBoundingBox
        val ex = AxisAlignedBB(
            bb.minX - 0.1 - t.posX, bb.minY - 0.1 - t.posY, bb.minZ - 0.1 - t.posZ,
            bb.maxX + 0.1 - t.posX, bb.maxY + 0.2 - t.posY, bb.maxZ + 0.1 - t.posZ
        )
        drawFilledBox(ex, color)

        GlStateManager.shadeModel(7424)
        GlStateManager.depthMask(true)
        GlStateManager.enableTexture2D()
        GlStateManager.disableBlend()
    }

    // ==================== Ghost: 三圈旋转光环 ====================

    private fun renderGhost(t: EntityLivingBase) {
        val pt = mc.timer.renderPartialTicks
        val ix = interp(t.lastTickPosX, t.posX, pt) - mc.renderManager.renderPosX
        val iy = interp(t.lastTickPosY, t.posY, pt) - mc.renderManager.renderPosY + 0.75f
        val iz = interp(t.lastTickPosZ, t.posZ, pt) - mc.renderManager.renderPosZ

        val radius = 0.67
        val speed = 45f
        val size = 0.4f
        val dist = 19.0
        val len = 20

        GlStateManager.disableLighting()
        GlStateManager.depthMask(false)
        GlStateManager.enableBlend()
        GlStateManager.shadeModel(7425)
        GlStateManager.disableCull()
        GlStateManager.disableAlpha()
        GlStateManager.tryBlendFuncSeparate(770, 1, 0, 1)

        val baseColor = applyOpacity(color(0), alphaValue).rgb

        val offsets = arrayOf(
            doubleArrayOf(1.0, 1.0, -1.0),
            doubleArrayOf(-1.0, 1.0, -1.0),
            doubleArrayOf(-1.0, -1.0, 1.0)
        )

        for (off in offsets) {
            for (i in 0 until len) {
                val angle = 0.15f * (System.currentTimeMillis() - startTime - (i * dist)) / speed
                val s = sin(angle) * radius
                val c = cos(angle) * radius
                GlStateManager.pushMatrix()
                GlStateManager.translate(ix + s * off[0], iy + c * off[1], iz + (-c) * off[2])
                GlStateManager.rotate(-mc.renderManager.playerViewY, 0f, 1f, 0f)
                GlStateManager.rotate(mc.renderManager.playerViewX, 1f, 0f, 0f)
                drawQuad3D(glowCircle, -size / 2f, -size / 2f, 0f, size, size,
                    baseColor, baseColor, baseColor, baseColor)
                GlStateManager.popMatrix()
            }
        }

        GlStateManager.shadeModel(7424)
        GlStateManager.depthMask(true)
        GlStateManager.enableCull()
        GlStateManager.enableAlpha()
        GlStateManager.disableBlend()
        GlStateManager.enableLighting()
    }

    // ==================== Circle: 浮动圆环 ====================

    private fun renderCircle(t: EntityLivingBase) {
        prevCircleStep = circleStep
        circleStep += circleSpeed * 0.05

        var eyeH = t.eyeHeight
        if (t.isSneaking) eyeH -= 0.2f

        val pt = mc.timer.renderPartialTicks
        val cs = prevCircleStep + (circleStep - prevCircleStep) * pt
        val prevSin = kotlin.math.abs(1.0 + sin(cs - 0.5)) / 2.0
        val curSin = kotlin.math.abs(1.0 + sin(cs)) / 2.0

        val x = interp(t.lastTickPosX, t.posX, pt) - mc.renderManager.renderPosX
        val y = interp(t.lastTickPosY, t.posY, pt) - mc.renderManager.renderPosY + prevSin * eyeH
        val z = interp(t.lastTickPosZ, t.posZ, pt) - mc.renderManager.renderPosZ
        val ny = interp(t.lastTickPosY, t.posY, pt) - mc.renderManager.renderPosY + curSin * eyeH

        val c = Color(guiColor)
        val r = c.red / 255f
        val g = c.green / 255f
        val b = c.blue / 255f

        GL11.glDisable(2884)
        GL11.glDisable(3553)
        GL11.glEnable(3042)
        GL11.glDisable(2929)
        GL11.glDisable(3008)
        GL11.glShadeModel(7425)
        GL11.glBlendFunc(770, 771)

        GL11.glBegin(8)
        for (i in 0..360) {
            val ang = Math.toRadians(i.toDouble())
            val cx = x + cos(ang) * t.width * 0.8
            val cz = z + sin(ang) * t.width * 0.8
            GL11.glColor4f(r, g, b, 0.6f * alphaValue)
            GL11.glVertex3d(cx, ny, cz)
            GL11.glColor4f(r, g, b, 0.01f * alphaValue)
            GL11.glVertex3d(cx, y, cz)
        }
        GL11.glEnd()

        GL11.glEnable(2848)
        GL11.glBegin(2)
        for (i in 0..360) {
            val ang = Math.toRadians(i.toDouble())
            GL11.glColor4f(r, g, b, 0.8f * alphaValue)
            GL11.glVertex3d(x + cos(ang) * t.width * 0.8, ny, z + sin(ang) * t.width * 0.8)
        }
        GL11.glEnd()
        GL11.glDisable(2848)

        // 恢复所有 GL 状态
        GL11.glEnable(2884)
        GL11.glEnable(3553)
        GL11.glDisable(3042)
        GL11.glEnable(2929)
        GL11.glEnable(3008)
        GL11.glShadeModel(7424)
        GL11.glColor4f(1f, 1f, 1f, 1f)
    }

    // ==================== Image: 2D 贴图标记（对齐 Moonlight drawTargetESP2D） ====================

    private fun drawTargetESP2D(x: Float, y: Float, scale: Float) {
        val millis = System.currentTimeMillis()
        val angle = MathHelper.clamp_double((sin(millis / 150.0) + 1.0) / 2.0 * 30.0, 0.0, 30.0)
        val scaled = MathHelper.clamp_double((sin(millis / 500.0) + 1.0) / 2.0, 0.8, 1.0)
        var rotate = MathHelper.clamp_double((sin(millis / 1000.0) + 1.0) / 2.0 * 360.0, 0.0, 360.0)
        rotate = (if (imageMode == "QuadStapple") 45.0 else 0.0) - (angle - 15.0) + rotate
        rotate = 45.0 - (angle - 15.0) + rotate

        val c1 = applyOpacity(color(0), alphaValue).rgb
        val c2 = applyOpacity(color(90), alphaValue).rgb
        val c3 = applyOpacity(color(180), alphaValue).rgb
        val c4 = applyOpacity(color(270), alphaValue).rgb

        val size = 128f * scale * scaled.toFloat()
        val x1 = x - size / 2f
        val y1 = y - size / 2f
        val x2 = x1 + size
        val y2 = y1 + size

        // 对齐 Moonlight：外层 pushMatrix + 旋转 + 绘制 + popMatrix
        GlStateManager.pushMatrix()
        GlStateManager.translate(x, y, 0f)
        GL11.glRotated(rotate, 0.0, 0.0, -1.0)
        GlStateManager.translate(-x, -y, 0f)

        GL11.glDisable(3008)
        GlStateManager.depthMask(false)
        GlStateManager.enableBlend()
        GlStateManager.shadeModel(7425)
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0)

        val tex = when (imageMode) {
            "Rectangle" -> rectangleTex
            "QuadStapple" -> quadstapple
            "TriangleStapple" -> trianglestapple
            "TriangleStipple" -> trianglestipple
            else -> rectangleTex
        }

        mc.textureManager.bindTexture(tex)
        val tess = Tessellator.getInstance()
        val wr: WorldRenderer = tess.worldRenderer
        wr.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR)
        wr.pos(x1.toDouble(), y2.toDouble(), 0.0).tex(0.0, 1.0).color(red(c1), green(c1), blue(c1), alpha(c1)).endVertex()
        wr.pos(x2.toDouble(), y2.toDouble(), 0.0).tex(1.0, 1.0).color(red(c2), green(c2), blue(c2), alpha(c2)).endVertex()
        wr.pos(x2.toDouble(), y1.toDouble(), 0.0).tex(1.0, 0.0).color(red(c3), green(c3), blue(c3), alpha(c3)).endVertex()
        wr.pos(x1.toDouble(), y1.toDouble(), 0.0).tex(0.0, 0.0).color(red(c4), green(c4), blue(c4), alpha(c4)).endVertex()
        tess.draw()

        // 对齐 Moonlight 恢复顺序
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
        GlStateManager.resetColor()
        GlStateManager.shadeModel(7424)
        GlStateManager.depthMask(true)
        GL11.glEnable(3008)
        GlStateManager.disableBlend()
        GlStateManager.popMatrix()
    }

    // ==================== 投影（用 Naste 内置 WorldToScreen，ESP 模块同款） ====================
    // onRender3D 在 hand section 触发，MODELVIEW 只有相机旋转，不含 -renderPos 平移。
    // 必须传相机空间坐标（世界坐标 - renderPos），参考 ESP.kt 的做法。

    private fun projectTargetTop(entity: EntityLivingBase): FloatArray? {
        val pt = mc.timer.renderPartialTicks
        val x = interp(entity.prevPosX, entity.posX, pt)
        val y = interp(entity.prevPosY, entity.posY, pt)
        val z = interp(entity.prevPosZ, entity.posZ, pt)
        val h = entity.height / (if (entity.isChild) 1.75f else 1f) / 2f

        val bb = AxisAlignedBB(x, y, z, x, y + h, z)
        val vectors = arrayOf(
            doubleArrayOf(bb.minX, bb.minY, bb.minZ),
            doubleArrayOf(bb.minX, bb.maxY, bb.minZ),
            doubleArrayOf(bb.minX, bb.maxY, bb.maxZ),
            doubleArrayOf(bb.minX, bb.minY, bb.maxZ),
            doubleArrayOf(bb.maxX, bb.minY, bb.minZ),
            doubleArrayOf(bb.maxX, bb.maxY, bb.minZ),
            doubleArrayOf(bb.maxX, bb.maxY, bb.maxZ),
            doubleArrayOf(bb.maxX, bb.minY, bb.maxZ)
        )

        val sf = ScaledResolution(mc).scaleFactor
        val rpx = mc.renderManager.renderPosX
        val rpy = mc.renderManager.renderPosY
        val rpz = mc.renderManager.renderPosZ

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE

        for (vec in vectors) {
            // 相机空间坐标 = 世界坐标 - renderPos
            val screenPos = WorldToScreen.worldToScreen(
                Vector3f((vec[0] - rpx).toFloat(), (vec[1] - rpy).toFloat(), (vec[2] - rpz).toFloat())
            ) ?: continue
            // WorldToScreen 返回像素坐标，除以 scaleFactor 得到 GUI 坐标
            val sx = screenPos.x / sf
            val sy = screenPos.y / sf
            if (sx < minX) minX = sx
            if (sy < minY) minY = sy
        }

        return if (minX == Float.MAX_VALUE) null else floatArrayOf(minX, minY)
    }

    // ==================== 绘制辅助 ====================

    private fun drawQuad3D(
        tex: ResourceLocation, x: Float, y: Float, z: Float,
        w: Float, h: Float, c1: Int, c2: Int, c3: Int, c4: Int
    ) {
        mc.textureManager.bindTexture(tex)
        val tess = Tessellator.getInstance()
        val wr: WorldRenderer = tess.worldRenderer
        wr.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR)
        wr.pos(x.toDouble(), (y + h).toDouble(), z.toDouble()).tex(0.0, 0.99).color(red(c1), green(c1), blue(c1), alpha(c1)).endVertex()
        wr.pos((x + w).toDouble(), (y + h).toDouble(), z.toDouble()).tex(1.0, 0.99).color(red(c2), green(c2), blue(c2), alpha(c2)).endVertex()
        wr.pos((x + w).toDouble(), y.toDouble(), z.toDouble()).tex(1.0, 0.0).color(red(c3), green(c3), blue(c3), alpha(c3)).endVertex()
        wr.pos(x.toDouble(), y.toDouble(), z.toDouble()).tex(0.0, 0.0).color(red(c4), green(c4), blue(c4), alpha(c4)).endVertex()
        tess.draw()
    }

    private fun drawFilledBox(bb: AxisAlignedBB, color: Color) {
        val tess = Tessellator.getInstance()
        val wr = tess.worldRenderer
        wr.begin(7, DefaultVertexFormats.POSITION)
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex()
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex()
        wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex()
        wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex()
        GlStateManager.color(color.red / 255f, color.green / 255f, color.blue / 255f, color.alpha / 255f)
        tess.draw()
    }

    // ==================== 工具 ====================

    private fun interp(prev: Double, cur: Double, pt: Float): Double = prev + (cur - prev) * pt

    private fun applyOpacity(color: Color, opacity: Float): Color {
        val a = (opacity * 255).toInt().coerceIn(0, 255)
        return Color(color.red, color.green, color.blue, a)
    }

    private fun color(angle: Int): Color {
        val base = Color(guiColor)
        val hsb = Color.RGBtoHSB(base.red, base.green, base.blue, null)
        val hue = (hsb[0] + angle / 360f) % 1f
        return Color(Color.HSBtoRGB(hue, hsb[1], hsb[2]))
    }

    private fun red(argb: Int) = (argb shr 16) and 0xFF
    private fun green(argb: Int) = (argb shr 8) and 0xFF
    private fun blue(argb: Int) = argb and 0xFF
    private fun alpha(argb: Int) = (argb shr 24) and 0xFF

    override fun onDisable() {
        target = null
        alphaValue = 0f
        fadeDir = 0
        hasCachedPos = false
    }
}
