package net.lycans.narutocraft.network;

import io.netty.buffer.ByteBuf;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.story.StoryManager;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Pacote Cliente -> Servidor enviado ao clicar em "Concluir Capítulo" na aba Story.
 */
public record ClaimStoryChapterPayload() implements CustomPacketPayload {

    public static final ClaimStoryChapterPayload INSTANCE = new ClaimStoryChapterPayload();

    public static final Type<ClaimStoryChapterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "claim_story_chapter"));

    public static final StreamCodec<ByteBuf, ClaimStoryChapterPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(ClaimStoryChapterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                StoryManager.completeCurrentChapter(serverPlayer);
            }
        });
    }
}