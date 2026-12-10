package net.lycans.narutocraft.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PlayerStats(
        int strength,         // Força (STR): escala dano corpo a corpo e custo de estamina por hit
        int vitality,         // Vitalidade (VIT): escala vida máxima
        int resistance,       // Resistência (RES): escala armadura e estamina máxima
        int ninjutsu,         // Ninjutsu (NIN): escala dano e consumo de chakra em jutsus
        int chakra,           // Chakra máximo (CHK)
        int currentChakra,    // Chakra atual disponível
        int tp,               // Training Points: ganhos em combate/treino/passivo/movimento
        int stamina,          // Estamina máxima
        int currentStamina,   // Estamina atual disponível
        int speed,            // Velocidade (SPD): escala corrida (até 400%) e andando (até 170%)
        int ap,               // Attribute Points: pontos livres (1:1) que NÃO encarecem o custo de TP
        int tpBoughtPoints    // Quantidade de pontos comprados com TP (usado na curva de preço do DMZ)
) {
    // =========================================================================
    // 1. BALANCEAMENTO RÁPIDO: TETOS MÁXIMOS DOS ATRIBUTOS
    // =========================================================================
    public static final int MAX_STRENGTH = 100_000;
    public static final int MAX_VITALITY = 100_000;
    public static final int MAX_RESISTANCE = 100_000;
    public static final int MAX_NINJUTSU = 100_000;
    public static final int MAX_CHAKRA = 100_000;
    public static final int MAX_SPEED = 100_000;
    public static final int MAX_STAMINA = 1_000_000;

    public static final long TOTAL_STATS_CAP =
            (long) MAX_STRENGTH + MAX_VITALITY + MAX_RESISTANCE + MAX_NINJUTSU + MAX_CHAKRA + MAX_SPEED;

    // =========================================================================
    // 2. BALANCEAMENTO RÁPIDO: CURVA DE CUSTO DE TP (ESTILO DRAGON MINE Z)
    // =========================================================================
    public static final double TP_LINEAR_MULTIPLIER = 1.25D;
    public static final long MIN_TP_COST = 1L;
    public static final long MAX_TP_COST = 10_000_000_000L;

    public static final long EARLY_GAME_DISCOUNT_END_POINTS = 100L;
    public static final double EARLY_GAME_MAX_DISCOUNT = 0.50D;

    public static final double LATE_GAME_BRAKE_RATIO = 0.05D;
    public static final double LATE_GAME_EXPONENT = 0.7D;

    public static final double DEFAULT_CLASS_COST_MULTIPLIER = 1.0D;

    // =========================================================================
    // 3. BALANCEAMENTO RÁPIDO: VELOCIDADE E ESTAMINA
    // =========================================================================
    public static final double MAX_SPEED_MULTIPLIER = 4.0D;
    public static final double SPEED_BONUS_PER_POINT = 0.01D;

    public static final double MAX_WALK_SPEED_MULTIPLIER = 1.7D;
    public static final double WALK_SPEED_BONUS_PER_POINT = 0.01D;

    public static final int BASE_STAMINA = 100;
    public static final int STAMINA_PER_RESISTANCE = 15;

    // =========================================================================
    // 4. VALORES INICIAIS DO PERSONAGEM NOVO
    // =========================================================================
    public static final int STRENGTH = 1;
    public static final int VITALITY = 1;
    public static final int RESISTENCE = 1;
    public static final int NINJUTSU = 1;
    public static final int CHAKRA = 10;
    public static final int CURRENTCHAKRA = 100;
    public static final int TP = 0;
    public static final int AP = 5;
    public static final int SPEED = 1;

    public static final long INITIAL_STATS_SUM =
            (long) STRENGTH + VITALITY + RESISTENCE + NINJUTSU + CHAKRA + SPEED;

    public static final PlayerStats DEFAULT = new PlayerStats(
            STRENGTH, VITALITY, RESISTENCE, NINJUTSU,
            CHAKRA, CURRENTCHAKRA, TP,
            BASE_STAMINA, BASE_STAMINA, SPEED,
            AP, 0
    );

    // =========================================================================
    // 5. SERIALIZAÇÃO (NBT / SAVE DO MUNDO) E REDE (STREAM_CODEC)
    // =========================================================================
    public static final Codec<PlayerStats> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("strength").forGetter(PlayerStats::strength),
                    Codec.INT.fieldOf("vitality").forGetter(PlayerStats::vitality),
                    Codec.INT.fieldOf("resistance").forGetter(PlayerStats::resistance),
                    Codec.INT.optionalFieldOf("ninjutsu", NINJUTSU).forGetter(PlayerStats::ninjutsu),
                    Codec.INT.fieldOf("chakra").forGetter(PlayerStats::chakra),
                    Codec.INT.fieldOf("current_chakra").forGetter(PlayerStats::currentChakra),
                    Codec.INT.fieldOf("unspent_points").forGetter(PlayerStats::tp),
                    Codec.INT.optionalFieldOf("stamina", BASE_STAMINA).forGetter(PlayerStats::stamina),
                    Codec.INT.optionalFieldOf("current_stamina", BASE_STAMINA).forGetter(PlayerStats::currentStamina),
                    Codec.INT.optionalFieldOf("speed", SPEED).forGetter(PlayerStats::speed),
                    Codec.INT.optionalFieldOf("attribute_points", AP).forGetter(PlayerStats::ap),
                    Codec.INT.optionalFieldOf("tp_bought_points", 0).forGetter(PlayerStats::tpBoughtPoints)
            ).apply(instance, PlayerStats::new)
    );

    private record FirstFourStats(int strength, int vitality, int resistance, int ninjutsu) {}
    private record MiddleFourStats(int chakra, int currentChakra, int tp, int ap) {}
    private record TailFourStats(int stamina, int currentStamina, int speed, int tpBoughtPoints) {}

    private static final StreamCodec<ByteBuf, FirstFourStats> FIRST_FOUR_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, FirstFourStats::strength,
                    ByteBufCodecs.INT, FirstFourStats::vitality,
                    ByteBufCodecs.INT, FirstFourStats::resistance,
                    ByteBufCodecs.INT, FirstFourStats::ninjutsu,
                    FirstFourStats::new
            );

    private static final StreamCodec<ByteBuf, MiddleFourStats> MIDDLE_FOUR_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, MiddleFourStats::chakra,
                    ByteBufCodecs.INT, MiddleFourStats::currentChakra,
                    ByteBufCodecs.INT, MiddleFourStats::tp,
                    ByteBufCodecs.INT, MiddleFourStats::ap,
                    MiddleFourStats::new
            );

    private static final StreamCodec<ByteBuf, TailFourStats> TAIL_FOUR_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, TailFourStats::stamina,
                    ByteBufCodecs.INT, TailFourStats::currentStamina,
                    ByteBufCodecs.INT, TailFourStats::speed,
                    ByteBufCodecs.INT, TailFourStats::tpBoughtPoints,
                    TailFourStats::new
            );

    public static final StreamCodec<ByteBuf, PlayerStats> STREAM_CODEC = StreamCodec.composite(
            FIRST_FOUR_CODEC,
            s -> new FirstFourStats(s.strength(), s.vitality(), s.resistance(), s.ninjutsu()),
            MIDDLE_FOUR_CODEC,
            s -> new MiddleFourStats(s.chakra(), s.currentChakra(), s.tp(), s.ap()),
            TAIL_FOUR_CODEC,
            s -> new TailFourStats(s.stamina(), s.currentStamina(), s.speed(), s.tpBoughtPoints()),
            (first, mid, tail) -> new PlayerStats(
                    first.strength(),
                    first.vitality(),
                    first.resistance(),
                    first.ninjutsu(),
                    mid.chakra(),
                    mid.currentChakra(),
                    mid.tp(),
                    tail.stamina(),
                    tail.currentStamina(),
                    tail.speed(),
                    mid.ap(),
                    tail.tpBoughtPoints()
            )
    );

    // =========================================================================
    // 6. CÁLCULOS DE NÍVEL VISUAL E CURVA DE CUSTO DE TP
    // =========================================================================

    public long getTotalStatsSum() {
        return Math.max(0L, (long) strength + vitality + resistance + ninjutsu + chakra + speed);
    }

    /**
     * Nível visual: começa em 1 e só sobe após a primeira evolução de atributo.
     */
    public long calculateLevel() {
        long gainedPoints = Math.max(0L, getTotalStatsSum() - INITIAL_STATS_SUM);
        return 1L + gainedPoints;
    }

    public static long getLateGameBrakeThreshold() {
        return Math.max(1L, Math.round(TOTAL_STATS_CAP * LATE_GAME_BRAKE_RATIO));
    }

    public static long getSinglePointTpCost(long boughtPointsWithTp, double classMultiplier) {
        long safePoints = Math.max(0L, boughtPointsWithTp);
        long brakeLimit = getLateGameBrakeThreshold();

        double baseCost;
        if (safePoints <= brakeLimit) {
            baseCost = safePoints * TP_LINEAR_MULTIPLIER;
        } else {
            double baseAtBrake = brakeLimit * TP_LINEAR_MULTIPLIER;
            double ratio = (double) safePoints / (double) brakeLimit;
            baseCost = baseAtBrake + (baseAtBrake / LATE_GAME_EXPONENT) * (Math.pow(ratio, LATE_GAME_EXPONENT) - 1.0D);
        }

        if (EARLY_GAME_DISCOUNT_END_POINTS > 0L && safePoints < EARLY_GAME_DISCOUNT_END_POINTS) {
            double progress = (double) safePoints / (double) EARLY_GAME_DISCOUNT_END_POINTS;
            double discountFactor = 1.0D - (EARLY_GAME_MAX_DISCOUNT * (1.0D - progress));
            baseCost *= Math.max(0.0D, discountFactor);
        }

        long finalCost = Math.round(baseCost * Math.max(0.01D, classMultiplier));
        return Math.max(MIN_TP_COST, Math.min(MAX_TP_COST, finalCost));
    }

    public static long getSinglePointTpCost(long boughtPointsWithTp) {
        return getSinglePointTpCost(boughtPointsWithTp, DEFAULT_CLASS_COST_MULTIPLIER);
    }

    public static long[] computeAffordableUpgrade(
            int currentStatValue,
            int maxStatValue,
            long currentTpBoughtPoints,
            int requestedAmount,
            int availableAp,
            long availableTp,
            double classMultiplier
    ) {
        int room = Math.max(0, maxStatValue - currentStatValue);
        long targetSteps = Math.max(0L, Math.min((long) requestedAmount, (long) room));
        if (targetSteps <= 0L) {
            return new long[]{0L, 0L, 0L, 0L};
        }

        long apSpent = Math.min((long) Math.max(0, availableAp), targetSteps);
        long remainingAfterAp = targetSteps - apSpent;

        if (remainingAfterAp <= 0L || availableTp <= 0L) {
            return new long[]{apSpent, apSpent, 0L, 0L};
        }

        long tpBought = 0L;
        long tpSpent = 0L;
        long simBought = Math.max(0L, currentTpBoughtPoints);

        if (remainingAfterAp <= 64L) {
            for (long i = 0L; i < remainingAfterAp; i++) {
                long cost = getSinglePointTpCost(simBought, classMultiplier);
                if (availableTp - tpSpent >= cost) {
                    tpSpent += cost;
                    tpBought++;
                    simBought++;
                } else {
                    break;
                }
            }
        } else {
            int chunks = 32;
            long stepSize = Math.max(1L, remainingAfterAp / chunks);
            long left = remainingAfterAp;

            while (left > 0L) {
                long batch = Math.min(stepSize, left);
                long midPoint = simBought + (batch / 2L);
                long unitCost = getSinglePointTpCost(midPoint, classMultiplier);
                long batchCost = unitCost * batch;

                if (availableTp - tpSpent >= batchCost) {
                    tpSpent += batchCost;
                    tpBought += batch;
                    simBought += batch;
                    left -= batch;
                } else {
                    for (long i = 0L; i < batch; i++) {
                        long cost = getSinglePointTpCost(simBought, classMultiplier);
                        if (availableTp - tpSpent >= cost) {
                            tpSpent += cost;
                            tpBought++;
                            simBought++;
                        } else {
                            left = 0L;
                            break;
                        }
                    }
                    break;
                }
            }
        }

        long totalGained = apSpent + tpBought;
        return new long[]{totalGained, apSpent, tpSpent, tpBought};
    }

    // =========================================================================
    // 7. CÁLCULOS DE ESTAMINA E VELOCIDADE
    // =========================================================================

    public static int calculateMaxStamina(int resistanceValue) {
        int bonusSteps = Math.max(0, resistanceValue - 1);
        int raw = BASE_STAMINA + (bonusSteps * STAMINA_PER_RESISTANCE);
        return Math.max(1, Math.min(MAX_STAMINA, raw));
    }

    public static double calculateSpeedMultiplier(int speedValue) {
        int safeSpeed = Math.max(1, speedValue);
        double desired = 1.0D + (Math.max(0, safeSpeed - 1) * SPEED_BONUS_PER_POINT);
        return Math.max(1.0D, Math.min(MAX_SPEED_MULTIPLIER, desired));
    }

    public static double calculateWalkSpeedMultiplier(int speedValue) {
        int safeSpeed = Math.max(1, speedValue);
        double desired = 1.0D + (Math.max(0, safeSpeed - 1) * WALK_SPEED_BONUS_PER_POINT);
        return Math.max(1.0D, Math.min(MAX_WALK_SPEED_MULTIPLIER, desired));
    }

    // =========================================================================
    // 8. ADIÇÃO DE TP E AP
    // =========================================================================

    public PlayerStats withAddedTp(int points) {
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, Math.max(0, tp + points),
                stamina, currentStamina, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats withAddedPoints(int points) {
        return withAddedTp(points);
    }

    public PlayerStats withAddedAp(int points) {
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp,
                stamina, currentStamina, speed, Math.max(0, ap + points), tpBoughtPoints
        );
    }

    // =========================================================================
    // 9. UPGRADES DE ATRIBUTOS
    // =========================================================================

    public PlayerStats upgradeStrength(int amount) {
        long[] res = computeAffordableUpgrade(
                strength, MAX_STRENGTH, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];
        return new PlayerStats(
                strength + gained, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp - tpSpent,
                stamina, currentStamina, speed, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    public PlayerStats upgradeVitality(int amount) {
        long[] res = computeAffordableUpgrade(
                vitality, MAX_VITALITY, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];
        return new PlayerStats(
                strength, vitality + gained, resistance, ninjutsu,
                chakra, currentChakra, tp - tpSpent,
                stamina, currentStamina, speed, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    public PlayerStats upgradeResistance(int amount) {
        long[] res = computeAffordableUpgrade(
                resistance, MAX_RESISTANCE, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];

        int newResistance = resistance + gained;
        int staminaGain = gained * STAMINA_PER_RESISTANCE;
        int newMaxStamina = calculateMaxStamina(newResistance);
        int newCurrentStamina = Math.min(newMaxStamina, Math.max(0, currentStamina + staminaGain));

        return new PlayerStats(
                strength, vitality, newResistance, ninjutsu,
                chakra, currentChakra, tp - tpSpent,
                newMaxStamina, newCurrentStamina, speed, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    public PlayerStats upgradeNinjutsu(int amount) {
        long[] res = computeAffordableUpgrade(
                ninjutsu, MAX_NINJUTSU, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu + gained,
                chakra, currentChakra, tp - tpSpent,
                stamina, currentStamina, speed, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    public PlayerStats upgradeChakra(int amount) {
        long[] res = computeAffordableUpgrade(
                chakra, MAX_CHAKRA, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];

        int newMax = chakra + gained;
        int newCurrent = Math.min(newMax, currentChakra + gained);

        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                newMax, newCurrent, tp - tpSpent,
                stamina, currentStamina, speed, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    public PlayerStats upgradeSpeed(int amount) {
        long[] res = computeAffordableUpgrade(
                speed, MAX_SPEED, tpBoughtPoints, amount, ap, tp, DEFAULT_CLASS_COST_MULTIPLIER
        );
        if (res[0] <= 0L) return this;
        int gained = (int) res[0];
        int apSpent = (int) res[1];
        int tpSpent = (int) Math.min(Integer.MAX_VALUE, res[2]);
        int boughtWithTp = (int) res[3];
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp - tpSpent,
                stamina, currentStamina, speed + gained, ap - apSpent, tpBoughtPoints + boughtWithTp
        );
    }

    // =========================================================================
    // 10. RECURSOS EM TEMPO REAL (CHAKRA E ESTAMINA)
    // =========================================================================

    public PlayerStats restoreChakra(int amount) {
        int updated = Math.min(chakra, currentChakra + Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, updated, tp, stamina, currentStamina, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats consumeChakra(int amount) {
        int updated = Math.max(0, currentChakra - Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, updated, tp, stamina, currentStamina, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats withCurrentChakra(int value) {
        int clamped = Math.max(0, Math.min(chakra, value));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, clamped, tp, stamina, currentStamina, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats restoreStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.min(max, currentStamina + Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, updated, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats consumeStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.max(0, currentStamina - Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, updated, speed, ap, tpBoughtPoints
        );
    }

    public PlayerStats withCurrentStamina(int value) {
        int max = Math.max(1, stamina);
        int clamped = Math.max(0, Math.min(max, value));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, clamped, speed, ap, tpBoughtPoints
        );
    }
}