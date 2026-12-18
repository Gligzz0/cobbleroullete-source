package dev.cobbleroulette.client

import com.mojang.blaze3d.platform.InputConstants
import dev.cobbleroulette.OpenRequestC2S
import dev.cobbleroulette.ResultS2C
import dev.cobbleroulette.StateS2C
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import org.lwjgl.glfw.GLFW

class CobbleRouletteClient : ClientModInitializer {
    companion object {
        lateinit var openKey: KeyMapping
    }

    override fun onInitializeClient() {
        // No teclado ABNT2 a tecla Ç fica na posição física do ";" do layout US,
        // que é o que o GLFW reporta. Dá pra trocar em Opções > Controles.
        openKey = KeyBindingHelper.registerKeyBinding(
            KeyMapping("key.cobbleroulette.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SEMICOLON, "key.categories.cobbleroulette")
        )

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            while (openKey.consumeClick()) {
                if (mc.screen == null && mc.player != null) ClientPlayNetworking.send(OpenRequestC2S)
            }
        }

        ClientPlayNetworking.registerGlobalReceiver(StateS2C.TYPE) { payload, _ ->
            Minecraft.getInstance().setScreen(RouletteScreen(payload.remainingMs, payload.species))
        }

        ClientPlayNetworking.registerGlobalReceiver(ResultS2C.TYPE) { payload, _ ->
            (Minecraft.getInstance().screen as? RouletteScreen)?.onResult(payload)
        }
    }
}
