package dev.cobbleroulette

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import net.minecraft.server.MinecraftServer
import net.minecraft.world.level.storage.LevelResource
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/** Guarda o instante da última roletada de cada jogador (persiste no mundo). */
object Cooldowns {
    private val gson = Gson()
    private val map = HashMap<UUID, Long>()
    private var file: Path? = null

    fun load(server: MinecraftServer) {
        map.clear()
        val f = server.getWorldPath(LevelResource.ROOT).resolve("cobbleroulette_cooldowns.json")
        file = f
        try {
            if (Files.exists(f)) {
                val type = object : TypeToken<Map<String, Long>>() {}.type
                val raw: Map<String, Long> = gson.fromJson(Files.readString(f), type) ?: emptyMap()
                raw.forEach { (k, v) -> map[UUID.fromString(k)] = v }
            }
        } catch (e: Exception) {
            CobbleRoulette.LOGGER.error("Falha ao ler cooldowns", e)
        }
    }

    fun save() {
        val f = file ?: return
        try {
            Files.writeString(f, gson.toJson(map.mapKeys { it.key.toString() }))
        } catch (e: Exception) {
            CobbleRoulette.LOGGER.error("Falha ao salvar cooldowns", e)
        }
    }

    fun remaining(id: UUID, now: Long): Long =
        ((map[id] ?: 0L) + Config.cooldownMs - now).coerceAtLeast(0L)

    /** Reinicia a contagem a partir de AGORA (momento da roletada). */
    fun stamp(id: UUID, now: Long) {
        map[id] = now
        save()
    }
}
