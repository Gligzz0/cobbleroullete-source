package dev.cobbleroulette

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import org.slf4j.LoggerFactory

class CobbleRoulette : ModInitializer {
    companion object {
        val LOGGER = LoggerFactory.getLogger("cobbleroulette")
    }

    override fun onInitialize() {
        Config.load()

        PayloadTypeRegistry.playC2S().register(OpenRequestC2S.TYPE, OpenRequestC2S.CODEC)
        PayloadTypeRegistry.playC2S().register(RollRequestC2S.TYPE, RollRequestC2S.CODEC)
        PayloadTypeRegistry.playS2C().register(StateS2C.TYPE, StateS2C.CODEC)
        PayloadTypeRegistry.playS2C().register(ResultS2C.TYPE, ResultS2C.CODEC)

        ServerPlayNetworking.registerGlobalReceiver(OpenRequestC2S.TYPE) { _, ctx -> Roulette.open(ctx.player()) }
        ServerPlayNetworking.registerGlobalReceiver(RollRequestC2S.TYPE) { _, ctx -> Roulette.roll(ctx.player()) }

        ServerLifecycleEvents.SERVER_STARTED.register { Cooldowns.load(it) }
        ServerLifecycleEvents.SERVER_STOPPING.register { Cooldowns.save() }
    }
}
