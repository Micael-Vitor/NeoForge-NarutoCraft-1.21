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

    // Variáveis centralizadas para ajuste rápido de balanceamento
    private static final double BASE_GUARD_REDUCTION = 0.0D;   // Redução base só por defender (ex.: 0.10 = 10%)
    private static final float MAX_DAMAGE_REDUCTION = 0.85F;   // Teto máximo de redução (ex.: 0.85 = 85%)
    private static final float MIN_FINAL_DAMAGE = 0.0F;       // Dano mínimo residual após defesa

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof Player player)) {
            return;
        }

        // Só reduz dano se o jogador estiver segurando o botão direito para defender
        if (!GuardStateHandler.isGuarding(player)) {
            return;
        }

        AttributeInstance attr = player.getAttribute(ModAttributes.DEFENSE_PERCENT);
        double attrPercent = (attr != null) ? attr.getValue() : 0.0D;

        double totalPercent = BASE_GUARD_REDUCTION + attrPercent;
        float reduction = (float) Math.max(0.0D, Math.min(MAX_DAMAGE_REDUCTION, totalPercent));

        if (reduction <= 0.0F) {
            return;
        }

        float originalDamage = event.getAmount();
        float finalDamage = originalDamage * (1.0F - reduction);

        if (MIN_FINAL_DAMAGE > 0.0F && originalDamage > 0.0F) {
            finalDamage = Math.max(MIN_FINAL_DAMAGE, finalDamage);
        }

        event.setAmount(finalDamage);

        // Feedback sonoro curto de bloqueio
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