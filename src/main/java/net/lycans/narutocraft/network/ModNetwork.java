package net.lycans.narutocraft.network;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.DynamicGrowthData;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.story.StoryProgressData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// Registra os pacotes de rede no barramento do mod (bus = MOD)
@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetwork {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Versão "1" do protocolo de rede do mod
        PayloadRegistrar registrar = event.registrar("1");

        // Servidor -> Cliente: envia PlayerStats atualizado para o cliente
        registrar.playToClient(
                SyncPlayerStatsPayload.TYPE,
                SyncPlayerStatsPayload.STREAM_CODEC,
                SyncPlayerStatsPayload::handleOnClient
        );

        // Cliente -> Servidor: solicita gasto de TP para evoluir um atributo
        registrar.playToServer(
                UpgradeStatPayload.TYPE,
                UpgradeStatPayload.STREAM_CODEC,
                UpgradeStatPayload::handleServer
        );

        registrar.playToClient(
                SyncGrowthPayload.TYPE,
                SyncGrowthPayload.STREAM_CODEC,
                SyncGrowthPayload::handleClient
        );

        registrar.playToClient(
                SyncStoryPayload.TYPE,
                SyncStoryPayload.STREAM_CODEC,
                SyncStoryPayload::handleClient
        );

        registrar.playToServer(
                ClaimStoryChapterPayload.TYPE,
                ClaimStoryChapterPayload.STREAM_CODEC,
                ClaimStoryChapterPayload::handleServer
        );
        registrar.playToServer(
                StartStoryChapterPayload.TYPE,
                StartStoryChapterPayload.STREAM_CODEC,
                StartStoryChapterPayload::handle
        );
    }

    // Lê os stats atuais do jogador no servidor e envia para o cliente dele
    public static void syncToPlayer(ServerPlayer player) {
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        PacketDistributor.sendToPlayer(player, new SyncPlayerStatsPayload(stats));
    }

    public static void syncGrowthToPlayer(ServerPlayer player) {
        DynamicGrowthData data = player.getData(ModAttachments.DYNAMIC_GROWTH);
        PacketDistributor.sendToPlayer(player, new SyncGrowthPayload(data));
    }

    public static void syncStoryToPlayer(ServerPlayer player) {
        StoryProgressData data = player.getData(ModAttachments.STORY_PROGRESS);
        PacketDistributor.sendToPlayer(player, new SyncStoryPayload(data));
    }

}