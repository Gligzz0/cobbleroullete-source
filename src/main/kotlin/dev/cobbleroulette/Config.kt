package dev.cobbleroulette

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files

data class RouletteConfig(
    var cooldownSeconds: Int = 120,
    var shinyChancePercent: Double = 1.0,
    var level: Int = 5,
    var blacklist: List<String> = emptyList() // ex.: ["mewtwo", "arceus"]
)

object Config {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    var data = RouletteConfig()

    fun load() {
        val path = FabricLoader.getInstance().configDir.resolve("cobbleroulette.json")
        try {
            if (Files.exists(path)) {
                data = gson.fromJson(Files.readString(path), RouletteConfig::class.java) ?: RouletteConfig()
            } else {
                Files.writeString(path, gson.toJson(data))
            }
        } catch (e: Exception) {
            CobbleRoulette.LOGGER.error("Falha ao ler config, usando padrão", e)
        }
    }

    val cooldownMs get() = data.cooldownSeconds.coerceAtLeast(1) * 1000L
}
