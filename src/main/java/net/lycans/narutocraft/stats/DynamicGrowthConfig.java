package net.lycans.narutocraft.stats;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

/**
 * Balanceamento centralizado do Crescimento Dinâmico (Dynamic Growth).
 */
public final class DynamicGrowthConfig {

    private DynamicGrowthConfig() {}

    // =========================================================================
    // 1. BALANCEAMENTO RÁPIDO: XP INICIAL NECESSÁRIO POR ATRIBUTO
    // =========================================================================
    public static final double INITIAL_XP_STR = 80.0D;
    public static final double INITIAL_XP_SPD = 107.0D;
    public static final double INITIAL_XP_RES = 73.0D;
    public static final double INITIAL_XP_VIT = 70.0D;
    public static final double INITIAL_XP_NIN = 88.0D;
    public static final double INITIAL_XP_CHK = 97.0D;

    // =========================================================================
    // 2. MULTIPLICADORES GLOBAIS, PARES E VELOCIDADE POR ATRIBUTO
    // =========================================================================
    public static final double PRACTICE_XP_MULTIPLIER = 2.0D;       // Multiplicador global (x2.0)
    public static final double LINKED_STAT_XP_SHARE = 0.5D;         // Atributo pareado ganha 50%

    public static final double MULT_STRENGTH = 1.0D;
    public static final double MULT_SPEED = 1.0D;
    public static final double MULT_NINJUTSU = 1.0D;
    public static final double MULT_RESISTANCE = 1.5D;
    public static final double MULT_CHAKRA = 1.5D;
    public static final double MULT_VITALITY = 0.5D;

    public static final double CHAKRA_WEAPON_STR_SHARE = 0.5D;
    public static final double CHAKRA_WEAPON_NIN_SHARE = 0.5D;

    // =========================================================================
    // 3. REGRAS DE SEGURANÇA NO CÁLCULO DE DANO E XP
    // =========================================================================
    public static final double MAX_TARGET_HP_RATIO_PER_HIT = 0.20D;
    public static final double MIN_RAW_XP_PER_HIT = 1.0D;
    public static final double MAX_SINGLE_GAIN_NEXT_LEVEL_RATIO = 0.10D;

    // =========================================================================
    // 4. ANTI-FARM: CAMADA A (TIPO DE ALVO) E CAMADA B (FADIGA 30s)
    // =========================================================================
    public static final double MULT_PASSIVE_ANIMAL = 0.5D;
    public static final double MULT_NO_RISK_TARGET = 0.5D;
    public static final double MULT_SHADOW_DUMMY = 0.35D;
    public static final double MULT_LOW_DAMAGE = 0.2D;
    public static final float LOW_DAMAGE_THRESHOLD = 0.5F;
    public static final double MULT_PROTECTED_NPC = 0.1D;

    public static final long TARGET_FATIGUE_WINDOW_MS = 30_000L;
    public static final int FATIGUE_TIER_1_MAX_HITS = 8;
    public static final double FATIGUE_TIER_1_MULT = 1.0D;
    public static final int FATIGUE_TIER_2_MAX_HITS = 24;
    public static final double FATIGUE_TIER_2_MULT = 0.5D;
    public static final double FATIGUE_TIER_3_MULT = 0.15D;

    public enum StatKind {
        STRENGTH,
        SPEED,
        RESISTANCE,
        VITALITY,
        NINJUTSU,
        CHAKRA;

        public StatKind getLinkedPair() {
            return switch (this) {
                case STRENGTH -> SPEED;
                case SPEED -> STRENGTH;
                case RESISTANCE -> VITALITY;
                case VITALITY -> RESISTANCE;
                case NINJUTSU -> CHAKRA;
                case CHAKRA -> NINJUTSU;
            };
        }

        public double getBaseMultiplier() {
            return switch (this) {
                case STRENGTH -> MULT_STRENGTH;
                case SPEED -> MULT_SPEED;
                case NINJUTSU -> MULT_NINJUTSU;
                case RESISTANCE -> MULT_RESISTANCE;
                case CHAKRA -> MULT_CHAKRA;
                case VITALITY -> MULT_VITALITY;
            };
        }

        public double getInitialRequiredXp() {
            return switch (this) {
                case STRENGTH -> INITIAL_XP_STR;
                case SPEED -> INITIAL_XP_SPD;
                case RESISTANCE -> INITIAL_XP_RES;
                case VITALITY -> INITIAL_XP_VIT;
                case NINJUTSU -> INITIAL_XP_NIN;
                case CHAKRA -> INITIAL_XP_CHK;
            };
        }

        public int getInitialStatValue() {
            return switch (this) {
                case STRENGTH -> PlayerStats.STRENGTH;
                case SPEED -> PlayerStats.SPEED;
                case RESISTANCE -> PlayerStats.RESISTENCE;
                case VITALITY -> PlayerStats.VITALITY;
                case NINJUTSU -> PlayerStats.NINJUTSU;
                case CHAKRA -> PlayerStats.CHAKRA;
            };
        }
    }

    public static double getRequiredXpForLevel(StatKind stat, int currentStatValue) {
        int delta = Math.max(0, currentStatValue - stat.getInitialStatValue());
        double base = stat.getInitialRequiredXp();
        double linear = 2.0D * delta;
        double curve = Math.floor(Math.pow(delta, 1.35D));
        return Math.max(1.0D, base + linear + curve);
    }

    public static double getTargetMultiplier(Entity target, LivingEntity attacker, float damageDealt) {
        double mult = 1.0D;

        if (damageDealt < LOW_DAMAGE_THRESHOLD) {
            mult *= MULT_LOW_DAMAGE;
        }

        if (target == null) {
            return mult;
        }

        String typePath = target.getType().builtInRegistryHolder().key().location().getPath().toLowerCase();
        String className = target.getClass().getSimpleName().toLowerCase();
        boolean isShadowDummy = typePath.contains("dummy") || className.contains("dummy");
        if (isShadowDummy) {
            mult *= MULT_SHADOW_DUMMY;
        }

        if (target instanceof Villager) {
            mult *= MULT_PROTECTED_NPC;
        }

        if (target instanceof Animal) {
            mult *= MULT_PASSIVE_ANIMAL;
        }

        boolean isMonsterOrPlayer = (target instanceof Player)
                || (target.getType().getCategory() == MobCategory.MONSTER);
        boolean retaliatesAgainstAttacker = false;
        if (target instanceof LivingEntity livingTarget && attacker != null) {
            retaliatesAgainstAttacker = livingTarget.getLastHurtByMob() == attacker
                    || (target instanceof Mob mob && mob.getTarget() == attacker);
        }

        if (!isMonsterOrPlayer && !retaliatesAgainstAttacker && !isShadowDummy) {
            mult *= MULT_NO_RISK_TARGET;
        }

        return mult;
    }

    public static double getFatigueMultiplier(int hitCountInWindow) {
        if (hitCountInWindow <= FATIGUE_TIER_1_MAX_HITS) {
            return FATIGUE_TIER_1_MULT;
        }
        if (hitCountInWindow <= FATIGUE_TIER_2_MAX_HITS) {
            return FATIGUE_TIER_2_MULT;
        }
        return FATIGUE_TIER_3_MULT;
    }
}