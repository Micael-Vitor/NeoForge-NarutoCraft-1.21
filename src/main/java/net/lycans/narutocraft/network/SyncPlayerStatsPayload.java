package net.lycans.narutocraft.network;

import io.netty.buffer.ByteBuf;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.PlayerStats;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Pacote enviado do Servidor para o Cliente contendo o PlayerStats atualizado
public record SyncPlayerStatsPayload(PlayerStats stats) implements CustomPacketPayload {

    // Identificador único deste pacote na rede
    public static final Type<SyncPlayerStatsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "sync_player_stats"));

    // Ensina ao NeoForge como transformar este pacote em bytes e vice-versa
    public static final StreamCodec<ByteBuf, SyncPlayerStatsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    PlayerStats.STREAM_CODEC, SyncPlayerStatsPayload::stats,
                    SyncPlayerStatsPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Executado no CLIENTE assim que o pacote chega do servidor
    public static void handleOnClient(SyncPlayerStatsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Atualiza a cópia local do cliente com os dados reais enviados pelo servidor
            ClientStatsData.set(payload.stats());
        });
    }
}