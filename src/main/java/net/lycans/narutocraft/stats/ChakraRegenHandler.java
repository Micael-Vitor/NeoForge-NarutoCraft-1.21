package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.effect.ModEffects;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class ChakraRegenHandler {

    // Regeneração base: +1 de Chakra por segundo (a cada 20 ticks)
    private static final int BASE_REGEN_PER_SECOND = 1;

    // Bônus por nível do efeito CHAKRA_REGEN (ex: nível I = +4/s, nível II = +8/s)
    private static final int PILL_BONUS_PER_AMPLIFIER = 4;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        // Executa apenas no servidor e apenas para ServerPlayer
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // Roda 1 vez por segundo (20 ticks) para não sobrecarregar a rede com pacotes
        if (player.tickCount % 20 != 0) return;

        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);

        // Se o Chakra já está cheio, não precisa recalcular nem enviar pacote
        if (stats.currentChakra() >= stats.chakra()) return;

        int regenAmount = BASE_REGEN_PER_SECOND;

        // Verifica se o jogador tomou a chakra_pill (efeito CHAKRA_REGEN ativo)
        MobEffectInstance effect = player.getEffect(ModEffects.CHAKRA_REGEN);
        if (effect != null) {
            int level = effect.getAmplifier() + 1; // amplifier 0 = nível 1
            regenAmount += level * PILL_BONUS_PER_AMPLIFIER;
        }

        // Restaura e sincroniza com o cliente
        PlayerStats updated = stats.restoreChakra(regenAmount);
        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
    }
}