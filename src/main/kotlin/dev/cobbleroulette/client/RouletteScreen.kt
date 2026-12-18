package dev.cobbleroulette.client

import dev.cobbleroulette.ResultS2C
import dev.cobbleroulette.RollRequestC2S
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import kotlin.random.Random

class RouletteScreen(remainingMs: Long, private val speciesIds: List<String>) :
    Screen(Component.translatable("screen.cobbleroulette.title")) {

    private enum class Phase { IDLE, WAITING, SPINNING, RESULT }

    private companion object {
        const val SPIN_MS = 2600L
                fun nameOf(id: String): Component =
            Component.translatableWithFallback("cobblemon.species.${id.lowercase().replace(" ", "")}.name", id)
    }

    private var phase = Phase.IDLE
    private var deadline = System.currentTimeMillis() + remainingMs
    private lateinit var rollButton: Button

    private var shownId: String? = null
    private var finalId = ""
    private var finalShiny = false
    private var toPc = false
    private var spinStart = 0L
    private var nextSwap = 0L
    private var error: Component? = null

    override fun init() {
        rollButton = Button.builder(Component.translatable("screen.cobbleroulette.roll")) { startRoll() }
            .bounds(width / 2 - 60, height / 2 + 45, 120, 20)
            .build()
        addRenderableWidget(rollButton)
    }

    override fun isPauseScreen() = false

    private fun canRoll(now: Long) = (phase == Phase.IDLE || phase == Phase.RESULT) && now >= deadline

    private fun startRoll() {
        val now = System.currentTimeMillis()
        if (!canRoll(now)) return
        error = null
        phase = Phase.WAITING
        spinStart = now
        nextSwap = 0L
        ClientPlayNetworking.send(RollRequestC2S)
    }

    fun onResult(p: ResultS2C) {
        val now = System.currentTimeMillis()
        deadline = now + p.remainingMs
        if (!p.success) {
            phase = Phase.IDLE
            error = if (p.remainingMs <= 0) Component.translatable("screen.cobbleroulette.full") else null
            return
        }
        finalId = p.species
        finalShiny = p.shiny
        toPc = p.toPc
        phase = Phase.SPINNING
        spinStart = now
    }

    private fun updateSpin(now: Long) {
        if (phase != Phase.WAITING && phase != Phase.SPINNING) return
        if (phase == Phase.SPINNING && now - spinStart >= SPIN_MS) {
            phase = Phase.RESULT
            shownId = finalId
            return
        }
        if (now >= nextSwap && speciesIds.isNotEmpty()) {
            shownId = speciesIds[Random.nextInt(speciesIds.size)]
            val t = if (phase == Phase.SPINNING) (now - spinStart).toFloat() / SPIN_MS else 0f
            nextSwap = now + (50 + 250 * t * t).toLong() // desacelera no final
        }
    }

    private fun timerText(now: Long): Component {
        val secs = ((deadline - now).coerceAtLeast(0) + 999) / 1000
        return Component.translatable("screen.cobbleroulette.timer", "%02d:%02d".format(secs / 60, secs % 60))
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (CobbleRouletteClient.openKey.matches(keyCode, scanCode)) {
            onClose()
            return true
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        val now = System.currentTimeMillis()
        updateSpin(now)
        rollButton.active = canRoll(now)
        super.render(g, mouseX, mouseY, partialTick)

        val cx = width / 2
        val cy = height / 2
        val white = 0xFFFFFFFF.toInt()
        val gold = 0xFFFFD700.toInt()
        val gray = 0xFFAAAAAA.toInt()

        g.drawCenteredString(font, title, cx, cy - 85, white)

        // Nome grande no centro
        shownId?.let { id ->
            val scale = 2.5f
            g.pose().pushPose()
            g.pose().scale(scale, scale, 1f)
            val color = if (phase == Phase.RESULT && finalShiny) gold else white
            g.drawCenteredString(font, nameOf(id), (cx / scale).toInt(), ((cy - 40) / scale).toInt(), color)
            g.pose().popPose()
        }

        // Linhas de status
        val l1 = cy + 5
        val l2 = cy + 20
        when (phase) {
            Phase.WAITING, Phase.SPINNING ->
                g.drawCenteredString(font, Component.translatable("screen.cobbleroulette.spinning"), cx, l1, gray)
            Phase.RESULT -> {
                if (finalShiny) g.drawCenteredString(font, Component.translatable("screen.cobbleroulette.shiny"), cx, l1, gold)
                val dest = if (toPc) "screen.cobbleroulette.pc" else "screen.cobbleroulette.party"
                g.drawCenteredString(font, Component.translatable(dest), cx, l2, white)
                if (now < deadline) g.drawCenteredString(font, timerText(now), cx, l2 + 12, gray)
            }
            Phase.IDLE -> {
                error?.let { g.drawCenteredString(font, it, cx, l1, 0xFFFF5555.toInt()) }
                if (now < deadline) g.drawCenteredString(font, timerText(now), cx, l2, gray)
                else if (error == null) g.drawCenteredString(font, Component.translatable("screen.cobbleroulette.ready"), cx, l2, white)
            }
        }
    }
}
