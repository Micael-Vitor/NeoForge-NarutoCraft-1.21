package net.lycans.narutocraft.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Armazena o progresso da História Principal no save do jogador e sincroniza com o cliente.
 */
public record StoryProgressData(
        int currentChapterIndex,      // Índice do capítulo atual em StoryChapter
        int highestCompletedIndex,    // Índice do último capítulo concluído (-1 = nenhum)
        int mobsDefeated,             // Total de entidades derrotadas pelo jogador
        int combatHitsLanded,         // Total de golpes acertados pelo jogador
        boolean currentChapterReady,  // true quando os requisitos do capítulo atual foram batidos
        int dummyHits,                // Golpes no boneco de treinamento (missão atual)
        int blocksWalked,             // Blocos percorridos (missão atual)
        int blockedHits,              // Golpes defendidos (missão atual)
        boolean mizukiDefeated        // Se o Mizuki foi derrotado (missão atual)
) {
    public static final StoryProgressData DEFAULT =
            new StoryProgressData(0, -1, 0, 0, false, 0, 0, 0, false);

    public static final Codec<StoryProgressData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("current_chapter", 0).forGetter(StoryProgressData::currentChapterIndex),
                    Codec.INT.optionalFieldOf("highest_completed", -1).forGetter(StoryProgressData::highestCompletedIndex),
                    Codec.INT.optionalFieldOf("mobs_defeated", 0).forGetter(StoryProgressData::mobsDefeated),
                    Codec.INT.optionalFieldOf("combat_hits", 0).forGetter(StoryProgressData::combatHitsLanded),
                    Codec.BOOL.optionalFieldOf("chapter_ready", false).forGetter(StoryProgressData::currentChapterReady),
                    Codec.INT.optionalFieldOf("dummy_hits", 0).forGetter(StoryProgressData::dummyHits),
                    Codec.INT.optionalFieldOf("blocks_walked", 0).forGetter(StoryProgressData::blocksWalked),
                    Codec.INT.optionalFieldOf("blocked_hits", 0).forGetter(StoryProgressData::blockedHits),
                    Codec.BOOL.optionalFieldOf("mizuki_defeated", false).forGetter(StoryProgressData::mizukiDefeated)
            ).apply(instance, StoryProgressData::new)
    );

    public static final StreamCodec<ByteBuf, StoryProgressData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public StoryProgressData decode(ByteBuf buf) {
            int currentChapter = ByteBufCodecs.VAR_INT.decode(buf);
            int highestCompleted = ByteBufCodecs.VAR_INT.decode(buf);
            int mobsDefeated = ByteBufCodecs.VAR_INT.decode(buf);
            int combatHits = ByteBufCodecs.VAR_INT.decode(buf);
            boolean chapterReady = ByteBufCodecs.BOOL.decode(buf);
            int dummyHits = ByteBufCodecs.VAR_INT.decode(buf);
            int blocksWalked = ByteBufCodecs.VAR_INT.decode(buf);
            int blockedHits = ByteBufCodecs.VAR_INT.decode(buf);
            boolean mizukiDefeated = ByteBufCodecs.BOOL.decode(buf);
            return new StoryProgressData(
                    currentChapter, highestCompleted, mobsDefeated, combatHits,
                    chapterReady, dummyHits, blocksWalked, blockedHits, mizukiDefeated
            );
        }

        @Override
        public void encode(ByteBuf buf, StoryProgressData data) {
            ByteBufCodecs.VAR_INT.encode(buf, data.currentChapterIndex());
            ByteBufCodecs.VAR_INT.encode(buf, data.highestCompletedIndex());
            ByteBufCodecs.VAR_INT.encode(buf, data.mobsDefeated());
            ByteBufCodecs.VAR_INT.encode(buf, data.combatHitsLanded());
            ByteBufCodecs.BOOL.encode(buf, data.currentChapterReady());
            ByteBufCodecs.VAR_INT.encode(buf, data.dummyHits());
            ByteBufCodecs.VAR_INT.encode(buf, data.blocksWalked());
            ByteBufCodecs.VAR_INT.encode(buf, data.blockedHits());
            ByteBufCodecs.BOOL.encode(buf, data.mizukiDefeated());
        }
    };

    public StoryChapter getCurrentChapter() {
        return StoryChapter.byIndex(this.currentChapterIndex);
    }

    public boolean isAllCompleted() {
        return this.highestCompletedIndex >= StoryChapter.values().length - 1;
    }

    public StoryProgressData withIncrementedHit() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded + 1, currentChapterReady,
                dummyHits, blocksWalked, blockedHits, mizukiDefeated
        );
    }

    public StoryProgressData withIncrementedKill() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated + 1, combatHitsLanded, currentChapterReady,
                dummyHits, blocksWalked, blockedHits, mizukiDefeated
        );
    }

    public StoryProgressData withReady(boolean ready) {
        if (this.currentChapterReady == ready) {
            return this;
        }
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, ready,
                dummyHits, blocksWalked, blockedHits, mizukiDefeated
        );
    }

    public StoryProgressData withIncrementedDummyHit() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded + 1, currentChapterReady,
                dummyHits + 1, blocksWalked, blockedHits, mizukiDefeated
        );
    }

    public StoryProgressData withAddedBlocksWalked(int deltaBlocks) {
        if (deltaBlocks <= 0) {
            return this;
        }
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, currentChapterReady,
                dummyHits, blocksWalked + deltaBlocks, blockedHits, mizukiDefeated
        );
    }

    public StoryProgressData withIncrementedBlockedHit() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, currentChapterReady,
                dummyHits, blocksWalked, blockedHits + 1, mizukiDefeated
        );
    }

    public StoryProgressData withMizukiDefeated(boolean defeated) {
        if (this.mizukiDefeated == defeated) {
            return this;
        }
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, currentChapterReady,
                dummyHits, blocksWalked, blockedHits, defeated
        );
    }

    public StoryProgressData forNextChapter(int nextIndex, int newHighest) {
        return new StoryProgressData(
                nextIndex, newHighest,
                mobsDefeated, combatHitsLanded, false,
                0, 0, 0, false
        );
    }

    public StoryProgressData resetMissionCounters() {
        return new StoryProgressData(
                currentChapterIndex, highestCompletedIndex,
                mobsDefeated, combatHitsLanded, false,
                0, 0, 0, false
        );
    }
}