package net.lycans.narutocraft.story;

import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/**
 * Catálogo da História Principal com objetivos estruturados para exibição em formato atual/meta.
 */
public enum StoryChapter {

    CHAPTER_1(
            0,
            "Capítulo 1: Pequena travessura.",
            "Treinamento Genin",
            "Ajude naruto a conseguir tintas.",
            List.of(
                    ChapterObjective.item("Tintas vermelhas", () -> Items.RED_DYE, 3),
                    ChapterObjective.item("Tintas amarelas", () -> Items.YELLOW_DYE, 3),
                    ChapterObjective.item("Tintas azuis", () -> Items.BLUE_DYE, 3),
                    ChapterObjective.npcDelivery("Tintas entregues ao Naruto")
            ),
            3,
            50
    ),

    CHAPTER_2(
            1,
            "Capítulo 2: Primeiras Ferramentas",
            "Treinamento Genin",
            "Reúna suas ferramentas ninja básicas para se preparar para o exame genin",
            List.of(
                    ChapterObjective.item("Kunai", ModItens.KUNAI, 1),
                    ChapterObjective.item("Shurikens", ModItens.SHURIKEN, 5),
                    ChapterObjective.item("Shurikens Gigantes", ModItens.GIANT_SHURIKEN, 3)
            ),
            2,
            100
    ),

    CHAPTER_3(
            2,
            "Capítulo 4: Exame Genin",
            "Treinamento Genin",
            "Como parte do treinamento, Iruka-sensei passou nosso exercicios diarios",
            List.of(
                    ChapterObjective.dummyHits("Golpes no boneco", 100),
                    ChapterObjective.blocksWalked("Blocos percorridos", 1000),
                    ChapterObjective.blockedHits("Golpes defendidos", 20)
            ),
            2,
            100
    ),

    CHAPTER_4(
            3,
            "Capitulo 3: Pergaminho Secreto",
            "Treinamento Genin",
            "Consiga o pergaminho secreto para ajudar a melhorar suas habilidades",
            List.of(
                    ChapterObjective.item("Pergaminho secreto (clones)", ModItens.KUNAI, 1) // Troque ModItens.KUNAI pelo item do pergaminho quando existir
            ),
            5,
            100
    ),

    CHAPTER_5(
            4,
            "Capitulo 3: Derrotando Mizuki",
            "Treinamento Genin",
            "Mizuki enganou Naruto, agora precisa da minha ajuda para derrota-lo.",
            List.of(
                    ChapterObjective.enemyDefeated("Mizuki derrotado", "mizuki")
            ),
            5,
            100
    );

    public enum ObjectiveKind {
        ITEM_COUNT,
        NPC_DELIVERY,
        DUMMY_HITS,
        BLOCKS_WALKED,
        BLOCKED_HITS,
        ENEMY_DEFEATED
    }

    public record ChapterObjective(
            String label,
            ObjectiveKind kind,
            Supplier<? extends Item> itemSupplier,
            String targetId,
            int target
    ) {
        public static ChapterObjective item(String label, Supplier<? extends Item> itemSupplier, int target) {
            return new ChapterObjective(label, ObjectiveKind.ITEM_COUNT, itemSupplier, "", Math.max(1, target));
        }

        public static ChapterObjective npcDelivery(String label) {
            return new ChapterObjective(label, ObjectiveKind.NPC_DELIVERY, null, "", 1);
        }

        public static ChapterObjective dummyHits(String label, int target) {
            return new ChapterObjective(label, ObjectiveKind.DUMMY_HITS, null, "", Math.max(1, target));
        }

        public static ChapterObjective blocksWalked(String label, int target) {
            return new ChapterObjective(label, ObjectiveKind.BLOCKS_WALKED, null, "", Math.max(1, target));
        }

        public static ChapterObjective blockedHits(String label, int target) {
            return new ChapterObjective(label, ObjectiveKind.BLOCKED_HITS, null, "", Math.max(1, target));
        }

        public static ChapterObjective enemyDefeated(String label, String enemyId) {
            return new ChapterObjective(label, ObjectiveKind.ENEMY_DEFEATED, null, enemyId, 1);
        }
    }

    public record ObjectiveProgress(String label, int current, int target) {
        public int clampedCurrent() {
            return Math.max(0, Math.min(this.current, this.target));
        }

        public boolean isCompleted() {
            return this.current >= this.target;
        }

        public String formatLine() {
            return this.label + ": " + clampedCurrent() + "/" + this.target;
        }
    }

    public final int index;
    public final String title;
    public final String arc;
    public final String summary;
    public final List<ChapterObjective> objectiveDefs;
    public final List<String> objectives;
    public final int rewardAp;
    public final int rewardTp;

    StoryChapter(
            int index,
            String title,
            String arc,
            String summary,
            List<ChapterObjective> objectiveDefs,
            int rewardAp,
            int rewardTp
    ) {
        this.index = index;
        this.title = title;
        this.arc = arc;
        this.summary = summary;
        this.objectiveDefs = objectiveDefs;
        this.objectives = objectiveDefs.stream().map(ChapterObjective::label).toList();
        this.rewardAp = Math.max(0, rewardAp);
        this.rewardTp = Math.max(0, rewardTp);
    }

    public static StoryChapter byIndex(int idx) {
        StoryChapter[] all = values();
        if (all.length == 0) {
            throw new IllegalStateException("StoryChapter precisa ter pelo menos 1 capítulo.");
        }
        if (idx < 0) return all[0];
        if (idx >= all.length) return all[all.length - 1];
        return all[idx];
    }

    public boolean hasNext() {
        return this.index + 1 < values().length;
    }

    public StoryChapter next() {
        return byIndex(this.index + 1);
    }
}