package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModDefenseHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO (altere apenas estes valores)
    // =========================================================

    // Defesa normal (sem segurar o botão de defender)
    private static final double NORMAL_ATTRIBUTE_SCALE = 1.0D;     // Parcela do atributo usada sem guarda
    private static final double MAX_NORMAL_REDUCTION = 0.50D;     // Teto normal (ex.: 0.50 = 50%)

    // Defesa ativa (segurando o botão de defender)
    private static final double GUARD_ATTRIBUTE_MULTIPLIER = 1.5D; // Multiplicador sobre o atributo ao defender
    private static final double GUARD_FLAT_BONUS = 0.10D;           // Bônus percentual extra ao defender (ex.: +10%)
    private static final double MAX_GUARD_REDUCTION = 0.85D;      // Teto defendendo (ex.: 0.85 = 85%)

    // Dano mínimo residual (0.0F = sem piso forçado além do teto)
    private static final float MIN_FINAL_DAMAGE = 0.0F;

    // =========================================================

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }

        AttributeInstance attr = entity.getAttribute(ModAttributes.DEFENSE_PERCENT);
        double attrValue = (attr != null) ? Math.max(0.0D, attr.getValue()) : 0.0D;

        boolean isGuarding = (entity instanceof Player player) && GuardStateHandler.isGuarding(player);

        double reductionDouble = 0.0D;
        if (isGuarding) {
            reductionDouble = (attrValue * GUARD_ATTRIBUTE_MULTIPLIER) + GUARD_FLAT_BONUS;
            reductionDouble = Math.max(0.0D, Math.min(MAX_GUARD_REDUCTION, reductionDouble));
        } else {
            reductionDouble = attrValue * NORMAL_ATTRIBUTE_SCALE;
            reductionDouble = Math.max(0.0D, Math.min(MAX_NORMAL_REDUCTION, reductionDouble));
        }

        float reduction = (float) reductionDouble;
        if (reduction <= 0.0F) {
            return;
        }

        float originalDamage = event.getAmount();
        float finalDamage = originalDamage * (1.0F - reduction);

        if (MIN_FINAL_DAMAGE > 0.0F && originalDamage > 0.0F) {
            finalDamage = Math.max(MIN_FINAL_DAMAGE, finalDamage);
        }

        event.setAmount(finalDamage);

        if (isGuarding && entity instanceof Player player) {
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.SHIELD_BLOCK,
                    SoundSource.PLAYERS,
                    0.7F,
                    1.1F
            );
        }
    }
}