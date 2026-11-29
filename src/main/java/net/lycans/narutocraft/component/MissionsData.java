package net.lycans.narutocraft.component;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// Guarda o estado atual de uma missão dentro do ItemStack do pergaminho.
// Qualquer alteração no progresso devolve uma nova instância (imutável).
public record MissionsData(String missionId, String missionName, int current, int target, boolean completed) {

    // Salva e carrega os dados no disco (save do mundo).
    // Mantém sempre a mesma ordem dos campos do record.
    public static final Codec<MissionsData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("mission_id").forGetter(MissionsData::missionId),
                    Codec.STRING.fieldOf("mission_name").forGetter(MissionsData::missionName),
                    Codec.INT.fieldOf("current").forGetter(MissionsData::current),
                    Codec.INT.fieldOf("target").forGetter(MissionsData::target),
                    Codec.BOOL.fieldOf("completed").forGetter(MissionsData::completed)
            ).apply(instance, MissionsData::new)
    );

    // Sincroniza os dados entre o servidor e o cliente (tooltip / inventário).
    // Mantém sempre a mesma ordem dos campos do record.
    public static final StreamCodec<ByteBuf, MissionsData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MissionsData::missionId,
            ByteBufCodecs.STRING_UTF8, MissionsData::missionName,
            ByteBufCodecs.VAR_INT, MissionsData::current,
            ByteBufCodecs.VAR_INT, MissionsData::target,
            ByteBufCodecs.BOOL, MissionsData::completed,
            MissionsData::new
    );

    // Atualiza a contagem atual, limita ao objetivo (target) e marca concluída quando atinge a meta
    public MissionsData withCount(int count) {
        int clamped = Math.max(0, Math.min(count, this.target));
        boolean isDone = clamped >= this.target;
        return new MissionsData(this.missionId, this.missionName, clamped, this.target, isDone);
    }

    // Troca o pergaminho para outra missão do catálogo, reiniciando o progresso do zero
    public MissionsData switchTo(ModMissions nextMission) {
        return nextMission.createInitialData();
    }
}