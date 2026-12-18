package dev.cobbleroulette

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.pokemon.Species
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import kotlin.random.Random

object Roulette {
    /** Todos os Pokémon registrados no Cobblemon atual (inclui o que o Cobbleverse adicionar), menos a blacklist. */
    private fun pool(): List<Species> {
        val bl = Config.data.blacklist.map { it.lowercase() }.toSet()
        return PokemonSpecies.implementedSpecies.filter { it.resourceIdentifier.path !in bl }
    }

    fun open(player: ServerPlayer) {
        val rem = Cooldowns.remaining(player.uuid, System.currentTimeMillis())
        ServerPlayNetworking.send(player, StateS2C(rem, pool().map { it.resourceIdentifier.path }))
    }

    fun roll(player: ServerPlayer) {
        val now = System.currentTimeMillis()
        val rem = Cooldowns.remaining(player.uuid, now)
        if (rem > 0) {
            ServerPlayNetworking.send(player, ResultS2C(false, "", false, false, rem))
            return
        }

        val candidates = pool()
        if (candidates.isEmpty()) return
        val species = candidates.random()
        val shiny = Random.nextDouble() * 100.0 < Config.data.shinyChancePercent

        val pokemon = species.create(Config.data.level)
        pokemon.shiny = shiny

        val storage = Cobblemon.storage
        var toPc = false
        if (!storage.getParty(player).add(pokemon)) {
            if (!storage.getPC(player).add(pokemon)) {
                // Party e PC cheios: não consome a roletada.
                ServerPlayNetworking.send(player, ResultS2C(false, "", false, false, 0L))
                return
            }
            toPc = true
        }

        Cooldowns.stamp(player.uuid, now) // o timer só começa a contar a partir da roletada
        ServerPlayNetworking.send(
            player,
            ResultS2C(true, species.resourceIdentifier.path, shiny, toPc, Config.cooldownMs)
        )
    }
}
