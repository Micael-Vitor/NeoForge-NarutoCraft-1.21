package net.lycans.narutocraft.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// 'record' representa um pacote imutável com os stats básicos do jogador.
// Sempre que algo muda, criamos uma nova instância em vez de mutar campos soltos.
public record PlayerStats(
        int strength,      // Força: escala dano corpo a corpo
        int vitality,      // Vitalidade: escala vida máxima
        int resistance,    // Resistência: escala armadura
        int chakra,        // Chakra máximo
        int currentChakra, // Chakra atual disponível
        int tp  // Pontos livres para gastar nos atributos
) {
    // Valores padrão iniciais ao criar um personagem novo
    public static final PlayerStats DEFAULT = new PlayerStats(1, 1, 1, 10, 10, 5);

    // CODEC: define como salvar/carregar no disco (NBT/JSON) junto ao save do mundo
    public static final Codec<PlayerStats> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("strength").forGetter(PlayerStats::strength),
                    Codec.INT.fieldOf("vitality").forGetter(PlayerStats::vitality),
                    Codec.INT.fieldOf("resistance").forGetter(PlayerStats::resistance),
                    Codec.INT.fieldOf("chakra").forGetter(PlayerStats::chakra),
                    Codec.INT.fieldOf("current_chakra").forGetter(PlayerStats::currentChakra),
                    Codec.INT.fieldOf("unspent_points").forGetter(PlayerStats::tp)
            ).apply(instance, PlayerStats::new)
    );

    // STREAM_CODEC: define como serializar em pacotes de rede (quando formos sincronizar servidor <-> cliente)
    public static final StreamCodec<ByteBuf, PlayerStats> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PlayerStats::strength,
            ByteBufCodecs.INT, PlayerStats::vitality,
            ByteBufCodecs.INT, PlayerStats::resistance,
            ByteBufCodecs.INT, PlayerStats::chakra,
            ByteBufCodecs.INT, PlayerStats::currentChakra,
            ByteBufCodecs.INT, PlayerStats::tp,
            PlayerStats::new
    );

    // Adiciona pontos livres disponíveis para o jogador gastar
    public PlayerStats withAddedPoints(int points) {
        return new PlayerStats(strength, vitality, resistance, chakra, currentChakra, tp + points);
    }

    // Gasta 'amount' de pontos livres para aumentar Força
    public PlayerStats upgradeStrength(int amount) {
        return new PlayerStats(strength + amount, vitality, resistance, chakra, currentChakra, tp - amount);
    }

    // Gasta 'amount' de pontos livres para aumentar Vitalidade
    public PlayerStats upgradeVitality(int amount) {
        return new PlayerStats(strength, vitality + amount, resistance, chakra, currentChakra, tp - amount);
    }

    // Gasta 'amount' de pontos livres para aumentar Resistência
    public PlayerStats upgradeResistance(int amount) {
        return new PlayerStats(strength, vitality, resistance + amount, chakra, currentChakra, tp - amount);
    }

    // Gasta 'amount' de pontos livres para aumentar Chakra máximo e atual
    public PlayerStats upgradeChakra(int amount) {
        int newMax = chakra + amount;
        return new PlayerStats(strength, vitality, resistance, newMax, currentChakra + amount, tp - amount);
    }

    // Restaura Chakra instantaneamente (ex: food_pill), travando no valor máximo
    public PlayerStats restoreChakra(int amount) {
        int updated = Math.min(chakra, currentChakra + Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, updated, tp);
    }

    // Consome Chakra (ex: jutsus), travando em 0
    public PlayerStats consumeChakra(int amount) {
        int updated = Math.max(0, currentChakra - Math.max(0, amount));
        return new PlayerStats(strength, vitality, resistance, chakra, updated, tp);
    }

    // Define um valor exato de Chakra atual (útil para comandos de teste)
    public PlayerStats withCurrentChakra(int value) {
        int clamped = Math.max(0, Math.min(chakra, value));
        return new PlayerStats(strength, vitality, resistance, chakra, clamped, tp);
    }
}