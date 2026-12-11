package net.lycans.narutocraft.story;

import java.util.ArrayList;
import java.util.List;

/**
 * Calcula as posições dos nós e conexões da árvore de capítulos
 * para serem desenhados sobre o pergaminho na aba Story.
 *
 * Ajuste NODE_SPACING_X, NODE_SPACING_Y e NODE_RADIUS para calibrar o layout rapidamente.
 */
public final class StoryChapterLayoutHelper {

    public static final int NODE_SPACING_X = 56;
    public static final int NODE_SPACING_Y = 30;
    public static final int NODE_RADIUS = 8;

    private StoryChapterLayoutHelper() {}

    public record ChapterNode(
            StoryChapter chapter,
            int gridCol,
            int gridRow,
            int pixelX,
            int pixelY,
            boolean completed,
            boolean current,
            boolean ready
    ) {}

    public record ChapterEdge(ChapterNode from, ChapterNode to) {}

    public record ChapterTreeLayout(
            List<ChapterNode> nodes,
            List<ChapterEdge> edges,
            int totalWidth,
            int totalHeight
    ) {}

    public static ChapterTreeLayout computeLayout(StoryProgressData progress) {
        StoryChapter[] chapters = StoryChapter.values();
        if (chapters.length == 0) {
            return new ChapterTreeLayout(List.of(), List.of(), 0, 0);
        }

        List<ChapterNode> nodes = new ArrayList<>(chapters.length);
        List<ChapterEdge> edges = new ArrayList<>(Math.max(0, chapters.length - 1));

        int currentIdx = progress != null ? progress.currentChapterIndex() : 0;
        int highestCompleted = progress != null ? progress.highestCompletedIndex() : -1;
        boolean currentReady = progress != null && progress.currentChapterReady();

        int maxX = 0;

        for (int i = 0; i < chapters.length; i++) {
            StoryChapter chapter = chapters[i];
            int px = (i * NODE_SPACING_X) + (NODE_SPACING_X / 2);
            int py = NODE_SPACING_Y / 2;

            boolean completed = i <= highestCompleted;
            boolean isCurrent = !completed && i == currentIdx;
            boolean isReady = isCurrent && currentReady;

            ChapterNode node = new ChapterNode(
                    chapter, i, 0, px, py, completed, isCurrent, isReady
            );
            nodes.add(node);

            if (i > 0) {
                edges.add(new ChapterEdge(nodes.get(i - 1), node));
            }

            maxX = Math.max(maxX, px + (NODE_SPACING_X / 2));
        }

        return new ChapterTreeLayout(nodes, edges, maxX, NODE_SPACING_Y);
    }
}