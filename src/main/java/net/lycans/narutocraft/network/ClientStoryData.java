package net.lycans.narutocraft.network;

import net.lycans.narutocraft.story.StoryProgressData;

/**
 * Guarda no cliente o progresso atual da História sincronizado pelo servidor.
 */
public final class ClientStoryData {

    private static StoryProgressData cached = StoryProgressData.DEFAULT;

    private ClientStoryData() {}

    public static StoryProgressData get() {
        return cached != null ? cached : StoryProgressData.DEFAULT;
    }

    public static void set(StoryProgressData data) {
        cached = (data != null) ? data : StoryProgressData.DEFAULT;
    }
}