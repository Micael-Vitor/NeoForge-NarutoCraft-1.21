package net.lycans.narutocraft.network;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.story.StoryProgressData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncStoryPayload(StoryProgressData storyData) implements CustomPacketPayload {

    public static final Type<SyncStoryPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "sync_story"));

    public static final StreamCodec<FriendlyByteBuf, SyncStoryPayload> STREAM_CODEC = StreamCodec.composite(
            StoryProgressData.STREAM_CODEC,
            SyncStoryPayload::storyData,
            SyncStoryPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(SyncStoryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientStoryData.set(payload.storyData()));
    }
}