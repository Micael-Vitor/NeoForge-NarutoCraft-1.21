package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Concede TP (Training Points) ao jogador quando ele acerta um hit válido no servidor.
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class TpOnHitHandler {

    // Balanceamento rápido: TP base por hit e dano mínimo exigido
    public static final int TP_PER_HIT = 2;
    public static final float MIN_DAMAGE_FOR_TP = 1.0F;

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }

        if (event.getEntity() == attacker || event.getNewDamage() < MIN_DAMAGE_FOR_TP) {
            return;
        }

        PlayerStats current = attacker.getData(ModAttachments.PLAYER_STATS);
        if (current == null || TP_PER_HIT <= 0) {
            return;
        }

        PlayerStats updated = current.withAddedTp(TP_PER_HIT);
        attacker.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(attacker);
    }
}