package dev.cobbleroulette

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation

private fun id(path: String) = ResourceLocation.fromNamespaceAndPath("cobbleroulette", path)

/** Cliente -> servidor: apertou Ç. */
object OpenRequestC2S : CustomPacketPayload {
    val TYPE = CustomPacketPayload.Type<OpenRequestC2S>(id("open_request"))
    val CODEC: StreamCodec<RegistryFriendlyByteBuf, OpenRequestC2S> =
        StreamCodec.unit<RegistryFriendlyByteBuf, OpenRequestC2S>(this)
    override fun type() = TYPE
}

/** Cliente -> servidor: clicou em "Roletar". */
object RollRequestC2S : CustomPacketPayload {
    val TYPE = CustomPacketPayload.Type<RollRequestC2S>(id("roll_request"))
    val CODEC: StreamCodec<RegistryFriendlyByteBuf, RollRequestC2S> =
        StreamCodec.unit<RegistryFriendlyByteBuf, RollRequestC2S>(this)
    override fun type() = TYPE
}

/** Servidor -> cliente: abre a tela (tempo restante + lista de espécies para a animação). */
data class StateS2C(val remainingMs: Long, val species: List<String>) : CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        val TYPE = CustomPacketPayload.Type<StateS2C>(id("state"))
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, StateS2C> = StreamCodec.of(
            { buf, v ->
                buf.writeVarLong(v.remainingMs)
                buf.writeVarInt(v.species.size)
                v.species.forEach { buf.writeUtf(it) }
            },
            { buf ->
                val rem = buf.readVarLong()
                val n = buf.readVarInt()
                StateS2C(rem, List(n) { buf.readUtf() })
            }
        )
    }
}

/** Servidor -> cliente: resultado da roletada. */
data class ResultS2C(
    val success: Boolean,
    val species: String,
    val shiny: Boolean,
    val toPc: Boolean,
    val remainingMs: Long
) : CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        val TYPE = CustomPacketPayload.Type<ResultS2C>(id("result"))
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ResultS2C> = StreamCodec.of(
            { buf, v ->
                buf.writeBoolean(v.success)
                buf.writeUtf(v.species)
                buf.writeBoolean(v.shiny)
                buf.writeBoolean(v.toPc)
                buf.writeVarLong(v.remainingMs)
            },
            { buf -> ResultS2C(buf.readBoolean(), buf.readUtf(), buf.readBoolean(), buf.readBoolean(), buf.readVarLong()) }
        )
    }
}
