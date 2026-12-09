package net.lycans.narutocraft.network;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.PlayerStats;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Pacote Client -> Server enviado quando o jogador clica no botão "+"
 * para evoluir um atributo ("strength", "vitality", "resistance", "ninjutsu", "chakra", "speed")
 * gastando "amount" pontos de TP (ex.: 1 ou 10).
 */
public record UpgradeStatPayload(String statKey, int amount) implements CustomPacketPayload {

    public static final Type<UpgradeStatPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "upgrade_stat"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeStatPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    UpgradeStatPayload::statKey,
                    ByteBufCodecs.VAR_INT,
                    UpgradeStatPayload::amount,
                    UpgradeStatPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Executado no lado do SERVIDOR quando o pacote chega do cliente.
     */
    public static void handleServer(UpgradeStatPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }

            int amount = payload.amount();
            String key = payload.statKey();

            // 1) Valida quantidade mínima e chave permitida
            if (amount <= 0 || !isValidStatKey(key)) {
                return;
            }

            // 2) Lê os stats atuais do jogador no servidor
            PlayerStats current = serverPlayer.getData(ModAttachments.PLAYER_STATS);
            if (current == null || current.tp() <= 0) {
                return;
            }

            // 3) Aplica o upgrade usando os métodos já prontos do PlayerStats
            PlayerStats updated = switch (key) {
                case "strength" -> current.upgradeStrength(amount);
                case "vitality" -> current.upgradeVitality(amount);
                case "resistance" -> current.upgradeResistance(amount);
                case "ninjutsu" -> current.upgradeNinjutsu(amount);
                case "chakra" -> current.upgradeChakra(amount);
                case "speed" -> current.upgradeSpeed(amount);
                default -> current;
            };

            // Se não houve mudança (ex.: já atingiu o teto MAX_*), não precisa sincronizar
            if (updated.equals(current)) {
                return;
            }

            // 4) Salva o novo PlayerStats no attachment do jogador
            serverPlayer.setData(ModAttachments.PLAYER_STATS, updated);

            // 5) Sincroniza o PlayerStats atualizado de volta para o cliente (atualiza HUD e NarutoStatsScreen na hora)
            ModNetwork.syncToPlayer(serverPlayer);
        });
    }

    /**
     * Garante que apenas as chaves esperadas de atributos sejam aceitas pelo servidor.
     */
    public static boolean isValidStatKey(String key) {
        return switch (key) {
            case "strength", "vitality", "resistance", "ninjutsu", "chakra", "speed" -> true;
            default -> false;
        };
    }
}