package net.lycans.narutocraft.network;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.story.StoryManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Pacote enviado do cliente para o servidor quando o jogador clica em "Iniciar Missão".
 */
public record StartStoryChapterPayload() implements CustomPacketPayload {

    public static final StartStoryChapterPayload INSTANCE = new StartStoryChapterPayload();

    public static final Type<StartStoryChapterPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "start_story_chapter")
    );

    public static final StreamCodec<FriendlyByteBuf, StartStoryChapterPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StartStoryChapterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                StoryManager.startCurrentChapter(serverPlayer);
            }
        });
    }
}