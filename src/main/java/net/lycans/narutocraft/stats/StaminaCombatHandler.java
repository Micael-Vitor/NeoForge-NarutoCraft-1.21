package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StaminaCombatHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO DO GASTO POR HIT (Ajuste fácil)
    // =========================================================
    // Custo mínimo de estamina por golpe (mesmo com Força = 1)
    private static final int BASE_HIT_STAMINA_COST = 4;

    // Custo extra de estamina por ponto de Força acima de 1
    // Ex.: Força 11 (10 pontos extras) -> 4 + (10 * 1.5) = 19 de estamina por hit
    private static final double STAMINA_COST_PER_STRENGTH = 1.5;

    @SubscribeEvent
    public static void onPlayerMeleeHit(LivingIncomingDamageEvent event) {
        // Verifica se quem causou o dano é um ServerPlayer e se foi ataque direto (corpo a corpo)
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }
        // Filtra apenas golpes corpo a corpo do jogador (ignora projéteis, espinhos, fogo, etc.)
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }

        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        int bonusStrength = Math.max(0, stats.strength() - 1);

        int staminaCost = calculateHitStaminaCost(bonusStrength);
        float strengthBonusDamage = (float) (bonusStrength * StatAttributeApplier.DAMAGE_PER_STRENGTH);

        // Verifica se o jogador tem estamina suficiente para desferir o golpe com a Força total
        if (stats.currentStamina() >= staminaCost) {
            PlayerStats updated = stats.consumeStamina(staminaCost);
            player.setData(ModAttachments.PLAYER_STATS, updated);
            ModNetwork.syncToPlayer(player);

            // Aplica o dano bônus da Força em cima do dano padrão do Minecraft
            if (strengthBonusDamage > 0.0F) {
                event.setAmount(event.getAmount() + strengthBonusDamage);
            }
        }
        // Se currentStamina < staminaCost, não gasta estamina e não soma bônus -> sai o dano padrão do Minecraft
    }

    public static int calculateHitStaminaCost(int bonusStrength) {
        return Math.max(1, (int) Math.round(BASE_HIT_STAMINA_COST + (bonusStrength * STAMINA_COST_PER_STRENGTH)));
    }
}