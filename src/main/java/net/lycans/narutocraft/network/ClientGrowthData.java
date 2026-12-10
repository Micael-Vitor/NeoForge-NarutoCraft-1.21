package net.lycans.narutocraft.network;

import net.lycans.narutocraft.stats.DynamicGrowthData;

public final class ClientGrowthData {

    private static DynamicGrowthData cached = DynamicGrowthData.DEFAULT;

    private ClientGrowthData() {}

    public static DynamicGrowthData get() {
        return cached != null ? cached : DynamicGrowthData.DEFAULT;
    }

    public static void set(DynamicGrowthData data) {
        cached = (data != null) ? data : DynamicGrowthData.DEFAULT;
    }
}