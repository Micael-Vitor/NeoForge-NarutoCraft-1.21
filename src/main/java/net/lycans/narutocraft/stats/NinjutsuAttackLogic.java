package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;

public final class NinjutsuAttackLogic {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: ESTILO KI ATTACK (DMZ)
    // =========================================================
    // Tempo máximo segurando para atingir 100% de carga (20 ticks = 1s)
    public static final int MAX_CHARGE_TICKS = 40;

    // Dano base do jutsu antes de somar Ninjutsu e carga
    public static final float BASE_JUTSU_DAMAGE = 6.0F;

    // Quanto cada ponto de Ninjutsu (acima de 1) adiciona de poder base
    public static final double DAMAGE_PER_NINJUTSU = 1.5D;

    // Multiplicador da carga: em 0% de carga usa MIN_POWER_FACTOR; em 100% usa MAX_POWER_FACTOR
    public static final float MIN_CHARGE_POWER = 0.25F;
    public static final float MAX_CHARGE_POWER = 2.50F;

    // Consumo de Chakra estilo DMZ:
    // Percentual mínimo do Chakra máximo gasto com carga mínima (ex.: 0.05 = 5%)
    public static final float MIN_CHAKRA_MAX_PERCENT = 0.05F;

    // Percentual adicional do Chakra máximo gasto quando a carga chega a 100% (ex.: 0.35 = +35%, total 40%)
    public static final float EXTRA_CHAKRA_MAX_PERCENT_AT_FULL = 0.35F;

    // Peso extra do atributo Ninjutsu no custo de Chakra (0.0 para depender só da carga e Chakra máx)
    public static final double CHAKRA_COST_PER_NINJUTSU = 0.25D;

    private NinjutsuAttackLogic() {}

    public record CastCalculation(
            float chargeProgress,
            int chakraCost,
            float finalDamage,
            boolean canAfford
    ) {}

    /**
     * Converte ticks segurados em progresso de carga de 0.0F a 1.0F.
     */
    public static float getChargeProgress(int heldTicks) {
        if (heldTicks <= 0 || MAX_CHARGE_TICKS <= 0) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (float) heldTicks / (float) MAX_CHARGE_TICKS));
    }

    /**
     * Calcula o dano no estilo DMZ: base + bônus de Ninjutsu, escalado pela carga.
     */
    public static float calculateDamage(PlayerStats stats, float baseDamage, float chargeProgress) {
        float clampedCharge = Math.max(0.0F, Math.min(1.0F, chargeProgress));
        int bonusNinjutsu = Math.max(0, stats.ninjutsu() - 1);

        float chargeMultiplier = MIN_CHARGE_POWER + ((MAX_CHARGE_POWER - MIN_CHARGE_POWER) * clampedCharge);
        double rawDamage = (Math.max(0.0F, baseDamage) + (bonusNinjutsu * DAMAGE_PER_NINJUTSU)) * chargeMultiplier;
        return (float) Math.max(0.0D, rawDamage);
    }

    /**
     * Calcula o consumo de Chakra estilo DMZ: cresce conforme a carga aumenta.
     */
    public static int calculateChakraCost(PlayerStats stats, float chargeProgress) {
        float clampedCharge = Math.max(0.0F, Math.min(1.0F, chargeProgress));
        int maxChakra = Math.max(1, stats.chakra());
        int bonusNinjutsu = Math.max(0, stats.ninjutsu() - 1);

        float percentOfMaxChakra = MIN_CHAKRA_MAX_PERCENT + (EXTRA_CHAKRA_MAX_PERCENT_AT_FULL * clampedCharge);
        double fromMaxChakra = maxChakra * percentOfMaxChakra;
        double fromNinjutsu = bonusNinjutsu * CHAKRA_COST_PER_NINJUTSU * (0.25D + (0.75D * clampedCharge));

        return Math.max(1, (int) Math.round(fromMaxChakra + fromNinjutsu));
    }

    /**
     * Avalia um disparo com o estado atual do jogador e os ticks segurados.
     */
    public static CastCalculation evaluate(PlayerStats stats, float baseDamage, int heldTicks) {
        float progress = getChargeProgress(heldTicks);
        int cost = calculateChakraCost(stats, progress);
        float damage = calculateDamage(stats, baseDamage, progress);
        boolean canAfford = stats.currentChakra() >= cost;
        return new CastCalculation(progress, cost, damage, canAfford);
    }

    /**
     * Consome o Chakra no servidor e sincroniza com o cliente se houver Chakra suficiente.
     */
    public static CastCalculation executeCast(ServerPlayer player, float baseDamage, int heldTicks) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        CastCalculation calc = evaluate(current, baseDamage, heldTicks);

        if (!calc.canAfford() || player.level().isClientSide()) {
            return calc;
        }

        PlayerStats updated = current.consumeChakra(calc.chakraCost());
        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
        return calc;
    }
}