package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.EnumMap;
import java.util.Map;

/**
 * Aplica o Crescimento Dinâmico sem alterar tpBoughtPoints (não encarece upgrades manuais de TP).
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class DynamicGrowthHandler {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ModNetwork.syncGrowthToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ModNetwork.syncGrowthToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ModNetwork.syncGrowthToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }

        float finalDamage = event.getNewDamage();
        if (finalDamage <= 0.0F) {
            return;
        }

        Entity sourceEntity = event.getSource().getEntity();
        LivingEntity victim = event.getEntity();

        // 1) Jogador acertou um golpe em um alvo
        if (sourceEntity instanceof ServerPlayer attacker && victim != attacker) {
            long now = System.currentTimeMillis();
            int hitCount = DynamicGrowthData.registerTargetHitAndGetCount(attacker.getUUID(), victim.getUUID(), now);
            double fatigueMult = DynamicGrowthConfig.getFatigueMultiplier(hitCount);
            double targetMult = DynamicGrowthConfig.getTargetMultiplier(victim, attacker, finalDamage);
            double combinedContextMult = fatigueMult * targetMult * DynamicGrowthConfig.PRACTICE_XP_MULTIPLIER;

            double cappedDamage = computeCappedDamage(victim, finalDamage);
            boolean bareHand = isBareHandAttack(attacker, event);
            boolean chakraWeapon = isChakraInfusedWeapon(attacker.getMainHandItem());

            Map<DynamicGrowthConfig.StatKind, Double> gains = new EnumMap<>(DynamicGrowthConfig.StatKind.class);

            if (bareHand) {
                // Soco / Taijutsu: STR 100% + SPD 50%
                addPairedXp(gains, DynamicGrowthConfig.StatKind.STRENGTH, cappedDamage * combinedContextMult);
            } else if (chakraWeapon) {
                // Arma imbuída em chakra: 50% em STR (com par SPD) e 50% em NIN (com par CHK)
                addPairedXp(gains, DynamicGrowthConfig.StatKind.STRENGTH,
                        cappedDamage * DynamicGrowthConfig.CHAKRA_WEAPON_STR_SHARE * combinedContextMult);
                addPairedXp(gains, DynamicGrowthConfig.StatKind.NINJUTSU,
                        cappedDamage * DynamicGrowthConfig.CHAKRA_WEAPON_NIN_SHARE * combinedContextMult);
            }

            if (!gains.isEmpty()) {
                applyXpGains(attacker, gains);
            }
        }

        // 2) Jogador recebeu dano de um atacante -> treina VIT (com par RES em 50%)
        if (victim instanceof ServerPlayer hurtPlayer && sourceEntity instanceof LivingEntity attacker && attacker != hurtPlayer) {
            double cappedDamage = computeCappedDamage(hurtPlayer, finalDamage);
            double targetMult = DynamicGrowthConfig.getTargetMultiplier(hurtPlayer, attacker, finalDamage);
            double xpAmount = cappedDamage * targetMult * DynamicGrowthConfig.PRACTICE_XP_MULTIPLIER;

            Map<DynamicGrowthConfig.StatKind, Double> gains = new EnumMap<>(DynamicGrowthConfig.StatKind.class);
            addPairedXp(gains, DynamicGrowthConfig.StatKind.VITALITY, xpAmount);
            applyXpGains(hurtPlayer, gains);
        }
    }

    /**
     * Chame este método quando o jogador causar dano com um Jutsu.
     */
    public static void onJutsuDamage(ServerPlayer caster, LivingEntity target, float jutsuDamage) {
        if (caster == null || jutsuDamage <= 0.0F) {
            return;
        }
        double cappedDamage = computeCappedDamage(target, jutsuDamage);
        double targetMult = DynamicGrowthConfig.getTargetMultiplier(target, caster, jutsuDamage);
        double xpAmount = cappedDamage * targetMult * DynamicGrowthConfig.PRACTICE_XP_MULTIPLIER;

        Map<DynamicGrowthConfig.StatKind, Double> gains = new EnumMap<>(DynamicGrowthConfig.StatKind.class);
        addPairedXp(gains, DynamicGrowthConfig.StatKind.NINJUTSU, xpAmount);
        applyXpGains(caster, gains);
    }

    /**
     * Chame este método ao gastar Stamina: treina RES (100%) e VIT (50%). Sem fadiga por alvo.
     */
    public static void onStaminaSpent(ServerPlayer player, double staminaSpent) {
        if (player == null || staminaSpent <= 0.0D) {
            return;
        }
        double raw = Math.max(DynamicGrowthConfig.MIN_RAW_XP_PER_HIT, staminaSpent * 0.1D);
        double xpAmount = raw * DynamicGrowthConfig.PRACTICE_XP_MULTIPLIER;

        Map<DynamicGrowthConfig.StatKind, Double> gains = new EnumMap<>(DynamicGrowthConfig.StatKind.class);
        addPairedXp(gains, DynamicGrowthConfig.StatKind.RESISTANCE, xpAmount);
        applyXpGains(player, gains);
    }

    /**
     * Chame este método ao gastar Chakra: treina CHK (100%) e NIN (50%). Sem fadiga por alvo.
     */
    public static void onChakraSpent(ServerPlayer player, double chakraSpent) {
        if (player == null || chakraSpent <= 0.0D) {
            return;
        }
        double raw = Math.max(DynamicGrowthConfig.MIN_RAW_XP_PER_HIT, chakraSpent * 0.1D);
        double xpAmount = raw * DynamicGrowthConfig.PRACTICE_XP_MULTIPLIER;

        Map<DynamicGrowthConfig.StatKind, Double> gains = new EnumMap<>(DynamicGrowthConfig.StatKind.class);
        addPairedXp(gains, DynamicGrowthConfig.StatKind.CHAKRA, xpAmount);
        applyXpGains(player, gains);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        DynamicGrowthData.clearPlayer(event.getEntity().getUUID());
    }

    private static double computeCappedDamage(LivingEntity target, float damage) {
        double maxHp = (target != null) ? Math.max(1.0D, target.getMaxHealth()) : 20.0D;
        double capByHp = maxHp * DynamicGrowthConfig.MAX_TARGET_HP_RATIO_PER_HIT;
        double bounded = Math.min(damage, capByHp);
        return Math.max(DynamicGrowthConfig.MIN_RAW_XP_PER_HIT, bounded);
    }

    private static boolean isBareHandAttack(ServerPlayer attacker, LivingDamageEvent.Post event) {
        ItemStack weapon = attacker.getMainHandItem();
        return weapon.isEmpty() && event.getSource().getDirectEntity() == attacker;
    }

    private static boolean isChakraInfusedWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getHoverName().getString().toLowerCase().contains("chakra");
    }

    private static void addPairedXp(Map<DynamicGrowthConfig.StatKind, Double> targetMap,
                                    DynamicGrowthConfig.StatKind primary,
                                    double baseXp) {
        if (baseXp <= 0.0D) {
            return;
        }
        targetMap.merge(primary, baseXp * primary.getBaseMultiplier(), Double::sum);

        DynamicGrowthConfig.StatKind pair = primary.getLinkedPair();
        double pairXp = baseXp * DynamicGrowthConfig.LINKED_STAT_XP_SHARE * pair.getBaseMultiplier();
        targetMap.merge(pair, pairXp, Double::sum);
    }

    private static boolean applyXpGains(ServerPlayer player, Map<DynamicGrowthConfig.StatKind, Double> gains) {
        PlayerStats currentStats = player.getData(ModAttachments.PLAYER_STATS);
        DynamicGrowthData currentGrowth = player.getData(ModAttachments.DYNAMIC_GROWTH);

        boolean anyStatLeveled = false;
        boolean anyXpChanged = false;
        int dStr = 0, dSpd = 0, dRes = 0, dVit = 0, dNin = 0, dChk = 0;

        for (Map.Entry<DynamicGrowthConfig.StatKind, Double> entry : gains.entrySet()) {
            DynamicGrowthConfig.StatKind stat = entry.getKey();
            if (!currentGrowth.isEnabled(stat)) {
                continue;
            }

            int currentVal = getStatValue(currentStats, stat) + getDeltaForStat(stat, dStr, dSpd, dRes, dVit, dNin, dChk);
            int maxVal = getMaxStatValue(stat);
            if (currentVal >= maxVal) {
                continue;
            }

            double requiredForNext = DynamicGrowthConfig.getRequiredXpForLevel(stat, currentVal);
            double singleGainCap = requiredForNext * DynamicGrowthConfig.MAX_SINGLE_GAIN_NEXT_LEVEL_RATIO;
            double safeGain = Math.min(entry.getValue(), singleGainCap);

            double newXp = currentGrowth.getXp(stat) + safeGain;
            while (newXp >= requiredForNext && (currentVal + getDeltaForStat(stat, dStr, dSpd, dRes, dVit, dNin, dChk)) < maxVal) {
                newXp -= requiredForNext;
                switch (stat) {
                    case STRENGTH -> dStr++;
                    case SPEED -> dSpd++;
                    case RESISTANCE -> dRes++;
                    case VITALITY -> dVit++;
                    case NINJUTSU -> dNin++;
                    case CHAKRA -> dChk++;
                }
                anyStatLeveled = true;
                int updatedVal = currentVal + getDeltaForStat(stat, dStr, dSpd, dRes, dVit, dNin, dChk);
                requiredForNext = DynamicGrowthConfig.getRequiredXpForLevel(stat, updatedVal);
            }

            currentGrowth = currentGrowth.withXp(stat, newXp);
            anyXpChanged = true;
        }

        if (anyXpChanged) {
            player.setData(ModAttachments.DYNAMIC_GROWTH, currentGrowth);
            ModNetwork.syncGrowthToPlayer(player);
        }

        if (anyStatLeveled) {
            int newRes = Math.min(PlayerStats.MAX_RESISTANCE, currentStats.resistance() + dRes);
            int newMaxStamina = (dRes > 0) ? PlayerStats.calculateMaxStamina(newRes) : currentStats.stamina();
            int newCurrentStamina = (dRes > 0)
                    ? Math.min(newMaxStamina, currentStats.currentStamina() + (dRes * PlayerStats.STAMINA_PER_RESISTANCE))
                    : currentStats.currentStamina();

            int newMaxChakra = Math.min(PlayerStats.MAX_CHAKRA, currentStats.chakra() + dChk);
            int newCurrentChakra = (dChk > 0)
                    ? Math.min(newMaxChakra, currentStats.currentChakra() + dChk)
                    : currentStats.currentChakra();

            PlayerStats updatedStats = new PlayerStats(
                    Math.min(PlayerStats.MAX_STRENGTH, currentStats.strength() + dStr),
                    Math.min(PlayerStats.MAX_VITALITY, currentStats.vitality() + dVit),
                    newRes,
                    Math.min(PlayerStats.MAX_NINJUTSU, currentStats.ninjutsu() + dNin),
                    newMaxChakra,
                    newCurrentChakra,
                    currentStats.tp(),
                    newMaxStamina,
                    newCurrentStamina,
                    Math.min(PlayerStats.MAX_SPEED, currentStats.speed() + dSpd),
                    currentStats.ap(),
                    currentStats.tpBoughtPoints()
            );
            player.setData(ModAttachments.PLAYER_STATS, updatedStats);
            ModNetwork.syncToPlayer(player);
        }

        return anyStatLeveled;
    }

    private static int getStatValue(PlayerStats stats, DynamicGrowthConfig.StatKind kind) {
        return switch (kind) {
            case STRENGTH -> stats.strength();
            case SPEED -> stats.speed();
            case RESISTANCE -> stats.resistance();
            case VITALITY -> stats.vitality();
            case NINJUTSU -> stats.ninjutsu();
            case CHAKRA -> stats.chakra();
        };
    }

    private static int getMaxStatValue(DynamicGrowthConfig.StatKind kind) {
        return switch (kind) {
            case STRENGTH -> PlayerStats.MAX_STRENGTH;
            case SPEED -> PlayerStats.MAX_SPEED;
            case RESISTANCE -> PlayerStats.MAX_RESISTANCE;
            case VITALITY -> PlayerStats.MAX_VITALITY;
            case NINJUTSU -> PlayerStats.MAX_NINJUTSU;
            case CHAKRA -> PlayerStats.MAX_CHAKRA;
        };
    }

    private static int getDeltaForStat(DynamicGrowthConfig.StatKind kind, int dStr, int dSpd, int dRes, int dVit, int dNin, int dChk) {
        return switch (kind) {
            case STRENGTH -> dStr;
            case SPEED -> dSpd;
            case RESISTANCE -> dRes;
            case VITALITY -> dVit;
            case NINJUTSU -> dNin;
            case CHAKRA -> dChk;
        };
    }
}