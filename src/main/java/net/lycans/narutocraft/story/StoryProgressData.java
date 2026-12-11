package net.lycans.narutocraft.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Armazena o progresso da História Principal no save do jogador.
 * Se precisar rastrear novos contadores no futuro (ex.: chefes derrotados,
 * itens coletados), basta adicionar um campo aqui, no CODEC e no STREAM_CODEC.
 */
public record StoryProgressData(
        int currentChapterIndex,      // Índice do capítulo atual em StoryChapter
        int highestCompletedIndex,    // Índice do último capítulo concluído (-1 = nenhum)
        int mobsDefeated,             // Total de entidades derrotadas pelo jogador
        int combatHitsLanded,         // Total de golpes acertados pelo jogador
        boolean currentChapterReady   // true quando os requisitos do capítulo atual foram batidos
) {
    public static final StoryProgressData DEFAULT =
            new StoryProgressData(0, -1, 0, 0, false);

    public static final Codec<StoryProgressData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("current_chapter", 0).forGetter(StoryProgressData::currentChapterIndex),
                    Codec.INT.optionalFieldOf("highest_completed", -1).forGetter(StoryProgressData::highestCompletedIndex),
                    Codec.INT.optionalFieldOf("mobs_defeated", 0).forGetter(StoryProgressData::mobsDefeated),
                    Codec.INT.optionalFieldOf("combat_hits", 0).forGetter(StoryProgressData::combatHitsLanded),
                    Codec.BOOL.optionalFieldOf("chapter_ready", false).forGetter(StoryProgressData::currentChapterReady)
            ).apply(instance, StoryProgressData::new)
    );

    public static final StreamCodec<ByteBuf, StoryProgressData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StoryProgressData::currentChapterIndex,
            ByteBufCodecs.VAR_INT, StoryProgressData::highestCompletedIndex,
            ByteBufCodecs.VAR_INT, StoryProgressData::mobsDefeated,
            ByteBufCodecs.VAR_INT, StoryProgressData::combatHitsLanded,
            ByteBufCodecs.BOOL, StoryProgressData::currentChapterReady,
            StoryProgressData::new
    );

    public StoryChapter getCurrentChapter() {
        return StoryChapter.byIndex(this.currentChapterIndex);
    }

    public boolean isAllCompleted() {
        return this.highestCompletedIndex >= StoryChapter.values().length - 1;
    }

    public StoryProgressData withIncrementedHit() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded + 1, currentChapterReady
        );
    }

    public StoryProgressData withIncrementedKill() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated + 1, combatHitsLanded, currentChapterReady
        );
    }

    public StoryProgressData withReady(boolean ready) {
        if (this.currentChapterReady == ready) {
            return this;
        }
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, ready
        );
    }
}