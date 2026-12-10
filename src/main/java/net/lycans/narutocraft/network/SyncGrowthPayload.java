package net.lycans.narutocraft.network;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.DynamicGrowthData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncGrowthPayload(DynamicGrowthData growthData) implements CustomPacketPayload {

    public static final Type<SyncGrowthPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "sync_growth"));

    public static final StreamCodec<FriendlyByteBuf, SyncGrowthPayload> STREAM_CODEC = StreamCodec.composite(
            DynamicGrowthData.STREAM_CODEC,
            SyncGrowthPayload::growthData,
            SyncGrowthPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(SyncGrowthPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientGrowthData.set(payload.growthData()));
    }
}