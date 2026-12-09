package net.lycans.narutocraft.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PlayerStats(
        int strength,       // Força: escala dano corpo a corpo e custo de estamina por hit
        int vitality,       // Vitalidade: escala vida máxima
        int resistance,     // Resistência: escala armadura e estamina máxima
        int ninjutsu,       // Ninjutsu: escala dano e consumo de chakra em jutsus carregados
        int chakra,         // Chakra máximo
        int currentChakra,  // Chakra atual disponível
        int tp,             // Pontos livres para gastar nos atributos
        int stamina,        // Estamina máxima
        int currentStamina, // Estamina atual disponível
        int speed           // Velocidade: escala velocidade de corrida (limitada a 400%) e andando (limitada a 100%)
) {
    // =========================================================
    // BALANCEAMENTO RÁPIDO: TETOS MÁXIMOS E ESCALAS (Ajuste fácil)
    // =========================================================
    public static final int MAX_STRENGTH = 100000;
    public static final int MAX_VITALITY = 100000;
    public static final int MAX_RESISTANCE = 100000;
    public static final int MAX_NINJUTSU = 100000;
    public static final int MAX_CHAKRA = 100000;
    public static final int MAX_STAMINA = 1000000;
    public static final int MAX_SPEED = 100000;

    // Limite máximo da velocidade de corrida (sprint): 400% (4.0x) da velocidade base do Minecraft
    public static final double MAX_SPEED_MULTIPLIER = 4.0D;
    // Ganho percentual por ponto de velocidade correndo (ex.: 0.01 = +1% por ponto)
    public static final double SPEED_BONUS_PER_POINT = 0.01D;

    // Limite máximo da velocidade ANDANDO (sem sprint): 100% (1.0x) da velocidade base
    public static final double MAX_WALK_SPEED_MULTIPLIER = 1.0D;
    // Ganho percentual por ponto de velocidade andando (travado no teto de 100%)
    public static final double WALK_SPEED_BONUS_PER_POINT = 0.01D;

    // VALORES INICIAIS
    public static final int STRENGTH = 1;
    public static final int VITALITY = 1;
    public static final int RESISTENCE = 1;
    public static final int NINJUTSU = 1;
    public static final int CHAKRA = 10;
    public static final int CURRENTCHAKRA = 100;
    public static final int TP = 5;
    public static final int BASE_STAMINA = 100;
    public static final int STAMINA_PER_RESISTANCE = 15;
    public static final int SPEED = 1;

    public static final PlayerStats DEFAULT = new PlayerStats(
            STRENGTH, VITALITY, RESISTENCE, NINJUTSU, CHAKRA, CURRENTCHAKRA, TP, BASE_STAMINA, BASE_STAMINA, SPEED
    );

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
                    Codec.INT.optionalFieldOf("speed", SPEED).forGetter(PlayerStats::speed)
            ).apply(instance, PlayerStats::new)
    );

    private record FirstFourStats(
            int strength,
            int vitality,
            int resistance,
            int ninjutsu
    ) {}

    private record MiddleThreeStats(
            int chakra,
            int currentChakra,
            int tp
    ) {}

    private record TailStats(
            int stamina,
            int currentStamina,
            int speed
    ) {}

    private static final StreamCodec<ByteBuf, FirstFourStats> FIRST_FOUR_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, FirstFourStats::strength,
                    ByteBufCodecs.INT, FirstFourStats::vitality,
                    ByteBufCodecs.INT, FirstFourStats::resistance,
                    ByteBufCodecs.INT, FirstFourStats::ninjutsu,
                    FirstFourStats::new
            );

    private static final StreamCodec<ByteBuf, MiddleThreeStats> MIDDLE_THREE_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, MiddleThreeStats::chakra,
                    ByteBufCodecs.INT, MiddleThreeStats::currentChakra,
                    ByteBufCodecs.INT, MiddleThreeStats::tp,
                    MiddleThreeStats::new
            );

    private static final StreamCodec<ByteBuf, TailStats> TAIL_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, TailStats::stamina,
                    ByteBufCodecs.INT, TailStats::currentStamina,
                    ByteBufCodecs.INT, TailStats::speed,
                    TailStats::new
            );

    public static final StreamCodec<ByteBuf, PlayerStats> STREAM_CODEC = StreamCodec.composite(
            FIRST_FOUR_CODEC,
            s -> new FirstFourStats(s.strength(), s.vitality(), s.resistance(), s.ninjutsu()),
            MIDDLE_THREE_CODEC,
            s -> new MiddleThreeStats(s.chakra(), s.currentChakra(), s.tp()),
            TAIL_CODEC,
            s -> new TailStats(s.stamina(), s.currentStamina(), s.speed()),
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
                    tail.speed()
            )
    );

    public static int calculateMaxStamina(int resistanceValue) {
        int bonusSteps = Math.max(0, resistanceValue - 1);
        int raw = BASE_STAMINA + (bonusSteps * STAMINA_PER_RESISTANCE);
        return Math.max(1, Math.min(MAX_STAMINA, raw));
    }

    /**
     * Multiplicador de velocidade CORRENDO (sprint), limitado a no máximo 400% (4.0x).
     */
    public static double calculateSpeedMultiplier(int speedValue) {
        int safeSpeed = Math.max(1, speedValue);
        double desired = 1.0D + (Math.max(0, safeSpeed - 1) * SPEED_BONUS_PER_POINT);
        return Math.max(1.0D, Math.min(MAX_SPEED_MULTIPLIER, desired));
    }

    /**
     * Multiplicador de velocidade ANDANDO (sem sprint), limitado a no máximo 100% (1.0x).
     */
    public static double calculateWalkSpeedMultiplier(int speedValue) {
        int safeSpeed = Math.max(1, speedValue);
        double desired = 1.0D + (Math.max(0, safeSpeed - 1) * WALK_SPEED_BONUS_PER_POINT);
        return Math.max(1.0D, Math.min(MAX_WALK_SPEED_MULTIPLIER, desired));
    }

    public PlayerStats withAddedPoints(int points) {
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp + points, stamina, currentStamina, speed
        );
    }

    public PlayerStats upgradeStrength(int amount) {
        int room = Math.max(0, MAX_STRENGTH - strength);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(
                strength + spent, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp - spent, stamina, currentStamina, speed
        );
    }

    public PlayerStats upgradeVitality(int amount) {
        int room = Math.max(0, MAX_VITALITY - vitality);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(
                strength, vitality + spent, resistance, ninjutsu,
                chakra, currentChakra, tp - spent, stamina, currentStamina, speed
        );
    }

    public PlayerStats upgradeResistance(int amount) {
        int room = Math.max(0, MAX_RESISTANCE - resistance);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));

        int newResistance = resistance + spent;
        int staminaGain = spent * STAMINA_PER_RESISTANCE;
        int newMaxStamina = calculateMaxStamina(newResistance);
        int newCurrentStamina = Math.min(newMaxStamina, Math.max(0, currentStamina + staminaGain));

        return new PlayerStats(
                strength,
                vitality,
                newResistance,
                ninjutsu,
                chakra,
                currentChakra,
                tp - spent,
                newMaxStamina,
                newCurrentStamina,
                speed
        );
    }

    public PlayerStats upgradeNinjutsu(int amount) {
        int room = Math.max(0, MAX_NINJUTSU - ninjutsu);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu + spent,
                chakra, currentChakra, tp - spent, stamina, currentStamina, speed
        );
    }

    public PlayerStats upgradeChakra(int amount) {
        int room = Math.max(0, MAX_CHAKRA - chakra);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        int newMax = chakra + spent;
        int newCurrent = Math.min(newMax, currentChakra + spent);

        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                newMax, newCurrent, tp - spent, stamina, currentStamina, speed
        );
    }

    public PlayerStats upgradeSpeed(int amount) {
        int room = Math.max(0, MAX_SPEED - speed);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp - spent, stamina, currentStamina, speed + spent
        );
    }

    public PlayerStats restoreChakra(int amount) {
        int updated = Math.min(chakra, currentChakra + Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, updated, tp, stamina, currentStamina, speed
        );
    }

    public PlayerStats consumeChakra(int amount) {
        int updated = Math.max(0, currentChakra - Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, updated, tp, stamina, currentStamina, speed
        );
    }

    public PlayerStats withCurrentChakra(int value) {
        int clamped = Math.max(0, Math.min(chakra, value));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, clamped, tp, stamina, currentStamina, speed
        );
    }

    public PlayerStats restoreStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.min(max, currentStamina + Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, updated, speed
        );
    }

    public PlayerStats consumeStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.max(0, currentStamina - Math.max(0, amount));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, updated, speed
        );
    }

    public PlayerStats withCurrentStamina(int value) {
        int max = Math.max(1, stamina);
        int clamped = Math.max(0, Math.min(max, value));
        return new PlayerStats(
                strength, vitality, resistance, ninjutsu,
                chakra, currentChakra, tp, max, clamped, speed
        );
    }
}