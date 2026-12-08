package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class SpeedAttributeHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: LIMITE DE 400% E ESCALA DA VELOCIDADE
    // =========================================================
    public static final double MAX_RUN_SPEED_MULTIPLIER = 4.0D; // 400% da velocidade base
    public static final double SPEED_STEP_PER_POINT = 0.01D;    // +1% de velocidade por ponto

    private static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_speed_bonus");

    /**
     * Calcula o multiplicador desejado (ex.: 1.0 = 100%, 4.0 = 400% máximo).
     */
    public static double calculateSpeedMultiplier(PlayerStats stats) {
        int safeSpeed = stats != null ? Math.max(1, stats.speed()) : 1;
        double desiredMultiplier = 1.0D + (Math.max(0, safeSpeed - 1) * SPEED_STEP_PER_POINT);
        return Math.max(1.0D, Math.min(MAX_RUN_SPEED_MULTIPLIER, desiredMultiplier));
    }

    /**
     * Retorna a porcentagem atual (de 100% até 400%) para exibir na tela/HUD.
     */
    public static int getSpeedPercent(PlayerStats stats) {
        return (int) Math.round(calculateSpeedMultiplier(stats) * 100.0D);
    }

    public static void applySpeedToPlayer(Player player, PlayerStats stats) {
        if (player == null || player.level().isClientSide()) {
            return;
        }

        AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null) {
            return;
        }

        // Remove modificador anterior antes de calcular com base limpa
        attr.removeModifier(SPEED_MODIFIER_ID);

        double baseSpeed = attr.getBaseValue();
        double targetMultiplier = calculateSpeedMultiplier(stats);

        // Garante que o valor final nunca passe de 400% do valor base do atributo
        double cappedFinalSpeed = Math.min(baseSpeed * MAX_RUN_SPEED_MULTIPLIER, baseSpeed * targetMultiplier);
        double multiplierDelta = Math.max(0.0D, (cappedFinalSpeed / Math.max(0.0001D, baseSpeed)) - 1.0D);

        if (multiplierDelta > 0.0D) {
            attr.addTransientModifier(new AttributeModifier(
                    SPEED_MODIFIER_ID,
                    multiplierDelta,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide() || !player.isAlive()) {
            return;
        }
        if (player.tickCount % 5 != 0) {
            return;
        }
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        applySpeedToPlayer(player, stats);
    }
}