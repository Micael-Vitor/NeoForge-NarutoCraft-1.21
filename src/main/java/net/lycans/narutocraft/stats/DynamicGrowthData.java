package net.lycans.narutocraft.stats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Armazena o XP de treino acumulado de cada atributo e o estado de ativação individual.
 */
public record DynamicGrowthData(
        double strXp,
        double spdXp,
        double resXp,
        double vitXp,
        double ninXp,
        double chkXp,
        boolean strEnabled,
        boolean spdEnabled,
        boolean resEnabled,
        boolean vitEnabled,
        boolean ninEnabled,
        boolean chkEnabled
) {
    public static final DynamicGrowthData DEFAULT = new DynamicGrowthData(
            0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D,
            true, true, true, true, true, true
    );

    public static final Codec<DynamicGrowthData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("str_xp", 0.0D).forGetter(DynamicGrowthData::strXp),
                    Codec.DOUBLE.optionalFieldOf("spd_xp", 0.0D).forGetter(DynamicGrowthData::spdXp),
                    Codec.DOUBLE.optionalFieldOf("res_xp", 0.0D).forGetter(DynamicGrowthData::resXp),
                    Codec.DOUBLE.optionalFieldOf("vit_xp", 0.0D).forGetter(DynamicGrowthData::vitXp),
                    Codec.DOUBLE.optionalFieldOf("nin_xp", 0.0D).forGetter(DynamicGrowthData::ninXp),
                    Codec.DOUBLE.optionalFieldOf("chk_xp", 0.0D).forGetter(DynamicGrowthData::chkXp),
                    Codec.BOOL.optionalFieldOf("str_enabled", true).forGetter(DynamicGrowthData::strEnabled),
                    Codec.BOOL.optionalFieldOf("spd_enabled", true).forGetter(DynamicGrowthData::spdEnabled),
                    Codec.BOOL.optionalFieldOf("res_enabled", true).forGetter(DynamicGrowthData::resEnabled),
                    Codec.BOOL.optionalFieldOf("vit_enabled", true).forGetter(DynamicGrowthData::vitEnabled),
                    Codec.BOOL.optionalFieldOf("nin_enabled", true).forGetter(DynamicGrowthData::ninEnabled),
                    Codec.BOOL.optionalFieldOf("chk_enabled", true).forGetter(DynamicGrowthData::chkEnabled)
            ).apply(instance, DynamicGrowthData::new)
    );

    private record XpPack(double strXp, double spdXp, double resXp, double vitXp, double ninXp, double chkXp) {}
    private record TogglePack(boolean strEnabled, boolean spdEnabled, boolean resEnabled,
                              boolean vitEnabled, boolean ninEnabled, boolean chkEnabled) {}

    private static final StreamCodec<ByteBuf, XpPack> XP_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, XpPack::strXp,
            ByteBufCodecs.DOUBLE, XpPack::spdXp,
            ByteBufCodecs.DOUBLE, XpPack::resXp,
            ByteBufCodecs.DOUBLE, XpPack::vitXp,
            ByteBufCodecs.DOUBLE, XpPack::ninXp,
            ByteBufCodecs.DOUBLE, XpPack::chkXp,
            XpPack::new
    );

    private static final StreamCodec<ByteBuf, TogglePack> TOGGLE_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, TogglePack::strEnabled,
            ByteBufCodecs.BOOL, TogglePack::spdEnabled,
            ByteBufCodecs.BOOL, TogglePack::resEnabled,
            ByteBufCodecs.BOOL, TogglePack::vitEnabled,
            ByteBufCodecs.BOOL, TogglePack::ninEnabled,
            ByteBufCodecs.BOOL, TogglePack::chkEnabled,
            TogglePack::new
    );

    public static final StreamCodec<ByteBuf, DynamicGrowthData> STREAM_CODEC = StreamCodec.composite(
            XP_CODEC,
            d -> new XpPack(d.strXp(), d.spdXp(), d.resXp(), d.vitXp(), d.ninXp(), d.chkXp()),
            TOGGLE_CODEC,
            d -> new TogglePack(d.strEnabled(), d.spdEnabled(), d.resEnabled(), d.vitEnabled(), d.ninEnabled(), d.chkEnabled()),
            (xp, tg) -> new DynamicGrowthData(
                    xp.strXp(), xp.spdXp(), xp.resXp(), xp.vitXp(), xp.ninXp(), xp.chkXp(),
                    tg.strEnabled(), tg.spdEnabled(), tg.resEnabled(), tg.vitEnabled(), tg.ninEnabled(), tg.chkEnabled()
            )
    );

    private record TargetHitWindow(long windowStartMs, int hits) {}
    private static final Map<UUID, Map<UUID, TargetHitWindow>> PLAYER_TARGET_WINDOWS = new ConcurrentHashMap<>();

    public static int registerTargetHitAndGetCount(UUID playerId, UUID targetId, long nowMs) {
        Map<UUID, TargetHitWindow> targets = PLAYER_TARGET_WINDOWS.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());
        TargetHitWindow current = targets.get(targetId);

        if (current == null || (nowMs - current.windowStartMs()) > DynamicGrowthConfig.TARGET_FATIGUE_WINDOW_MS) {
            TargetHitWindow fresh = new TargetHitWindow(nowMs, 1);
            targets.put(targetId, fresh);
            return 1;
        }

        TargetHitWindow updated = new TargetHitWindow(current.windowStartMs(), current.hits() + 1);
        targets.put(targetId, updated);
        return updated.hits();
    }

    public static void clearPlayer(UUID playerId) {
        PLAYER_TARGET_WINDOWS.remove(playerId);
    }

    public boolean isEnabled(DynamicGrowthConfig.StatKind stat) {
        return switch (stat) {
            case STRENGTH -> strEnabled;
            case SPEED -> spdEnabled;
            case RESISTANCE -> resEnabled;
            case VITALITY -> vitEnabled;
            case NINJUTSU -> ninEnabled;
            case CHAKRA -> chkEnabled;
        };
    }

    public double getXp(DynamicGrowthConfig.StatKind stat) {
        return switch (stat) {
            case STRENGTH -> strXp;
            case SPEED -> spdXp;
            case RESISTANCE -> resXp;
            case VITALITY -> vitXp;
            case NINJUTSU -> ninXp;
            case CHAKRA -> chkXp;
        };
    }

    public DynamicGrowthData withXp(DynamicGrowthConfig.StatKind stat, double newXp) {
        double safeXp = Math.max(0.0D, newXp);
        return switch (stat) {
            case STRENGTH -> new DynamicGrowthData(safeXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case SPEED -> new DynamicGrowthData(strXp, safeXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case RESISTANCE -> new DynamicGrowthData(strXp, spdXp, safeXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case VITALITY -> new DynamicGrowthData(strXp, spdXp, resXp, safeXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case NINJUTSU -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, safeXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case CHAKRA -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, safeXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
        };
    }

    public DynamicGrowthData withToggled(DynamicGrowthConfig.StatKind stat) {
        return switch (stat) {
            case STRENGTH -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, !strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case SPEED -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, !spdEnabled, resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case RESISTANCE -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, !resEnabled, vitEnabled, ninEnabled, chkEnabled);
            case VITALITY -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, !vitEnabled, ninEnabled, chkEnabled);
            case NINJUTSU -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, !ninEnabled, chkEnabled);
            case CHAKRA -> new DynamicGrowthData(strXp, spdXp, resXp, vitXp, ninXp, chkXp, strEnabled, spdEnabled, resEnabled, vitEnabled, ninEnabled, !chkEnabled);
        };
    }

    public Map<DynamicGrowthConfig.StatKind, Double> asXpMap() {
        EnumMap<DynamicGrowthConfig.StatKind, Double> map = new EnumMap<>(DynamicGrowthConfig.StatKind.class);
        for (DynamicGrowthConfig.StatKind kind : DynamicGrowthConfig.StatKind.values()) {
            map.put(kind, getXp(kind));
        }
        return map;
    }
}