package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class TpGainHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: VALORES E INTERVALOS DE GANHO DE TP
    // =========================================================
    public static final int TP_PER_HIT = 2;
    public static final float MIN_HIT_DAMAGE = 1.0F;

    public static final double TP_HEALTH_RATIO = 0.25D;
    public static final long MIN_KILL_TP = 0L;
    public static final long MAX_KILL_TP = 1_000_000L;

    public static final int PASSIVE_TP_GAIN = 1;
    public static final int PASSIVE_INTERVAL_TICKS = 100;

    public static final int TP_PER_20_BLOCKS_TRAVELED = 1;
    public static final double BLOCKS_STEP_DISTANCE = 20.0D;

    private static final Map<UUID, Integer> PASSIVE_TICK_COUNTERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> DISTANCE_ACCUMULATORS = new ConcurrentHashMap<>();
    private static final Map<UUID, Vec3> LAST_POSITIONS = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        if (event.getEntity() == attacker || event.getNewDamage() < MIN_HIT_DAMAGE) {
            return;
        }
        grantTp(attacker, TP_PER_HIT);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }
        if (event.getEntity() == killer) {
            return;
        }

        double maxHp = event.getEntity().getMaxHealth();
        long rawReward = Math.round(maxHp * TP_HEALTH_RATIO);
        long clamped = Math.max(MIN_KILL_TP, Math.min(MAX_KILL_TP, rawReward));
        int reward = (int) Math.min(Integer.MAX_VALUE, clamped);

        if (reward > 0) {
            grantTp(killer, reward);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        UUID uuid = player.getUUID();
        int totalToGrant = 0;

        int ticks = PASSIVE_TICK_COUNTERS.getOrDefault(uuid, 0) + 1;
        if (ticks >= PASSIVE_INTERVAL_TICKS) {
            ticks = 0;
            totalToGrant += Math.max(0, PASSIVE_TP_GAIN);
        }
        PASSIVE_TICK_COUNTERS.put(uuid, ticks);

        Vec3 currentPos = player.position();
        Vec3 lastPos = LAST_POSITIONS.put(uuid, currentPos);
        if (lastPos != null && !player.isPassenger()) {
            double stepDist = lastPos.distanceTo(currentPos);
            if (stepDist > 0.0001D && stepDist <= 16.0D) {
                double acc = DISTANCE_ACCUMULATORS.getOrDefault(uuid, 0.0D) + stepDist;
                if (acc >= BLOCKS_STEP_DISTANCE && TP_PER_20_BLOCKS_TRAVELED > 0) {
                    long steps = (long) (acc / BLOCKS_STEP_DISTANCE);
                    acc -= steps * BLOCKS_STEP_DISTANCE;
                    long gainedFromMove = steps * TP_PER_20_BLOCKS_TRAVELED;
                    totalToGrant += (int) Math.min(Integer.MAX_VALUE - (long) totalToGrant, gainedFromMove);
                }
                DISTANCE_ACCUMULATORS.put(uuid, acc);
            }
        }

        if (totalToGrant > 0) {
            grantTp(player, totalToGrant);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        PASSIVE_TICK_COUNTERS.remove(uuid);
        DISTANCE_ACCUMULATORS.remove(uuid);
        LAST_POSITIONS.remove(uuid);
    }

    private static void grantTp(ServerPlayer player, int amount) {
        if (amount <= 0) {
            return;
        }
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats updated = current.withAddedTp(amount);
        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
    }
}