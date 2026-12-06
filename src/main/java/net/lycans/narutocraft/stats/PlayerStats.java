package net.lycans.narutocraft.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PlayerStats(
        int strength,       // Força: escala dano corpo a corpo
        int vitality,       // Vitalidade: escala vida máxima
        int resistance,     // Resistência: escala armadura e estamina máxima
        int chakra,         // Chakra máximo
        int currentChakra,  // Chakra atual disponível
        int tp,             // Pontos livres para gastar nos atributos
        int stamina,        // Estamina máxima
        int currentStamina  // Estamina atual disponível
) {
    // =========================================================
    // BALANCEAMENTO RÁPIDO: TETOS MÁXIMOS E ESCALAS (Ajuste fácil)
    // =========================================================
    public static final int MAX_STRENGTH = 100000;
    public static final int MAX_VITALITY = 100000;
    public static final int MAX_RESISTANCE = 100000;
    public static final int MAX_CHAKRA = 100000;
    public static final int MAX_STAMINA = 1000000;

    public static final int STRENGTH= 1;
    public static final int VITALITY = 1;
    public static final int RESISTENCE = 1;
    public static final int CHAKRA = 10;
    public static final int CURRENTCHAKRA = 100;
    public static final int TP = 5;
    public static final int BASE_STAMINA = 100;
    public static final int STAMINA_PER_RESISTANCE = 15;

    // Valores padrão iniciais ao criar um personagem novo (resistência = 1 -> 100/100 estamina)
    public static final PlayerStats DEFAULT = new PlayerStats(
            STRENGTH, VITALITY, RESISTENCE, CHAKRA, CURRENTCHAKRA, TP, BASE_STAMINA, BASE_STAMINA
    );

    // CODEC: define como salvar/carregar no disco (NBT/JSON) junto ao save do mundo
    public static final Codec<PlayerStats> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("strength").forGetter(PlayerStats::strength),
                    Codec.INT.fieldOf("vitality").forGetter(PlayerStats::vitality),
                    Codec.INT.fieldOf("resistance").forGetter(PlayerStats::resistance),
                    Codec.INT.fieldOf("chakra").forGetter(PlayerStats::chakra),
                    Codec.INT.fieldOf("current_chakra").forGetter(PlayerStats::currentChakra),
                    Codec.INT.fieldOf("unspent_points").forGetter(PlayerStats::tp),
                    Codec.INT.optionalFieldOf("stamina", BASE_STAMINA).forGetter(PlayerStats::stamina),
                    Codec.INT.optionalFieldOf("current_stamina", BASE_STAMINA).forGetter(PlayerStats::currentStamina)
            ).apply(instance, PlayerStats::new)
    );

    private record BaseAndChakraStats(
            int strength,
            int vitality,
            int resistance,
            int chakra,
            int currentChakra,
            int tp
    ) {}

    private static final StreamCodec<ByteBuf, BaseAndChakraStats> BASE_AND_CHAKRA_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, BaseAndChakraStats::strength,
                    ByteBufCodecs.INT, BaseAndChakraStats::vitality,
                    ByteBufCodecs.INT, BaseAndChakraStats::resistance,
                    ByteBufCodecs.INT, BaseAndChakraStats::chakra,
                    ByteBufCodecs.INT, BaseAndChakraStats::currentChakra,
                    ByteBufCodecs.INT, BaseAndChakraStats::tp,
                    BaseAndChakraStats::new
            );

    // STREAM_CODEC: encadeia 6 campos base + 2 campos de estamina
    public static final StreamCodec<ByteBuf, PlayerStats> STREAM_CODEC = StreamCodec.composite(
            BASE_AND_CHAKRA_CODEC,
            s -> new BaseAndChakraStats(s.strength(), s.vitality(), s.resistance(), s.chakra(), s.currentChakra(), s.tp()),
            ByteBufCodecs.INT,
            PlayerStats::stamina,
            ByteBufCodecs.INT,
            PlayerStats::currentStamina,
            (base, maxStam, currStam) -> new PlayerStats(
                    base.strength(),
                    base.vitality(),
                    base.resistance(),
                    base.chakra(),
                    base.currentChakra(),
                    base.tp(),
                    maxStam,
                    currStam
            )
    );

    public static int calculateMaxStamina(int resistanceValue) {
        int bonusSteps = Math.max(0, resistanceValue - 1);
        int raw = BASE_STAMINA + (bonusSteps * STAMINA_PER_RESISTANCE);
        return Math.max(1, Math.min(MAX_STAMINA, raw));
    }

    public PlayerStats withAddedPoints(int points) {
        return new PlayerStats(strength, vitality, resistance, chakra, currentChakra, tp + points, stamina, currentStamina);
    }

    public PlayerStats upgradeStrength(int amount) {
        int room = Math.max(0, MAX_STRENGTH - strength);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(strength + spent, vitality, resistance, chakra, currentChakra, tp - spent, stamina, currentStamina);
    }

    public PlayerStats upgradeVitality(int amount) {
        int room = Math.max(0, MAX_VITALITY - vitality);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        return new PlayerStats(strength, vitality + spent, resistance, chakra, currentChakra, tp - spent, stamina, currentStamina);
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
                chakra,
                currentChakra,
                tp - spent,
                newMaxStamina,
                newCurrentStamina
        );
    }

    public PlayerStats upgradeChakra(int amount) {
        int room = Math.max(0, MAX_CHAKRA - chakra);
        int spent = Math.max(0, Math.min(Math.min(amount, tp), room));
        int newMax = chakra + spent;
        int newCurrent = Math.min(newMax, currentChakra + spent);

        return new PlayerStats(strength, vitality, resistance, newMax, newCurrent, tp - spent, stamina, currentStamina);
    }

    public PlayerStats restoreChakra(int amount) {
        int updated = Math.min(chakra, currentChakra + Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, updated, tp, stamina, currentStamina);
    }

    public PlayerStats consumeChakra(int amount) {
        int updated = Math.max(0, currentChakra - Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, updated, tp, stamina, currentStamina);
    }

    public PlayerStats withCurrentChakra(int value) {
        int clamped = Math.max(0, Math.min(chakra, value));
        return new PlayerStats(strength, vitality, resistance, chakra, clamped, tp, stamina, currentStamina);
    }

    public PlayerStats restoreStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.min(max, currentStamina + Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, currentChakra, tp, max, updated);
    }

    public PlayerStats consumeStamina(int amount) {
        int max = Math.max(1, stamina);
        int updated = Math.max(0, currentStamina - Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, currentChakra, tp, max, updated);
    }

    public PlayerStats withCurrentStamina(int value) {
        int max = Math.max(1, stamina);
        int clamped = Math.max(0, Math.min(max, value));
        return new PlayerStats(strength, vitality, resistance, chakra, currentChakra, tp, max, clamped);
    }
}