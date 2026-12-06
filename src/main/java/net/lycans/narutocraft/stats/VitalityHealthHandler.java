package net.lycans.narutocraft.stats;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.event.ModAttributeCapEvents;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class VitalityHealthHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: VIDA POR VITALIDADE (Ajuste fácil)
    // =========================================================
    public static final double HEALTH_PER_VITALITY = 2.0D;

    // Vida atual real armazenada por jogador (permite passar de 1024)
    private static final Map<UUID, Double> REAL_CURRENT_HEALTH = new ConcurrentHashMap<>();

    public static double calculateMaxHealth(PlayerStats stats, double vanillaMaxHealth) {
        int safeVitality = stats != null ? Math.max(1, stats.vitality()) : 1;
        double baseMax = Math.max(1.0D, vanillaMaxHealth);
        double bonusHealth = Math.max(0, safeVitality - 1) * HEALTH_PER_VITALITY;
        double total = baseMax + bonusHealth;
        return Math.max(1.0D, Math.min(ModAttributeCapEvents.PLAYER_MAX_HEALTH_CAP, total));
    }

    public static double getRealMaxHealth(Player player) {
        if (player == null) {
            return 20.0D;
        }
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        return calculateMaxHealth(stats, player.getMaxHealth());
    }

    public static double getCurrentHealth(Player player, PlayerStats stats) {
        if (player == null) {
            return 0.0D;
        }
        double maxReal = calculateMaxHealth(stats, player.getMaxHealth());
        double vanillaHp = Math.max(0.0D, player.getHealth());
        Double tracked = REAL_CURRENT_HEALTH.get(player.getUUID());

        double current = tracked != null ? tracked : vanillaHp;
        // Se a vida vanilla subiu além do rastreado (ex.: comando vanilla /effect ou /heal), acompanha
        if (vanillaHp > current) {
            current = vanillaHp;
        }
        return Math.max(0.0D, Math.min(maxReal, current));
    }

    public static void setCurrentHealth(Player player, double targetHealth) {
        if (player == null) {
            return;
        }
        double maxReal = getRealMaxHealth(player);
        double clamped = Math.max(0.0D, Math.min(maxReal, targetHealth));

        REAL_CURRENT_HEALTH.put(player.getUUID(), clamped);

        float vanillaCap = player.getMaxHealth();
        float vanillaPart = (float) Math.min(vanillaCap, clamped);
        if (Math.abs(player.getHealth() - vanillaPart) > 0.001F) {
            player.setHealth(vanillaPart);
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        double maxReal = calculateMaxHealth(stats, player.getMaxHealth());
        double currentReal = getCurrentHealth(player, stats);
        double desired = Math.min(maxReal, currentReal + event.getAmount());

        event.setCanceled(true);
        setCurrentHealth(player, desired);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        float incoming = event.getNewDamage();
        if (incoming <= 0.0F) {
            return;
        }

        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        double currentReal = getCurrentHealth(player, stats);
        double afterDamage = Math.max(0.0D, currentReal - incoming);

        REAL_CURRENT_HEALTH.put(player.getUUID(), afterDamage);

        // Mantém a barra vanilla sincronizada com o restante até o limite vanilla
        float vanillaCap = player.getMaxHealth();
        player.setHealth((float) Math.min(vanillaCap, afterDamage));

        // Se ainda houver vida acima do limite vanilla, anula o dano no atributo vanilla
        // para ele não matar o jogador enquanto ainda há HP real acima de 1024
        if (afterDamage > vanillaCap) {
            event.setNewDamage(0.0F);
        } else {
            event.setNewDamage((float) Math.max(0.0D, player.getHealth() - afterDamage));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide() || !player.isAlive()) {
            return;
        }
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        double maxAllowed = calculateMaxHealth(stats, player.getMaxHealth());
        double currentReal = getCurrentHealth(player, stats);

        if (currentReal > maxAllowed) {
            setCurrentHealth(player, maxAllowed);
        } else if (!REAL_CURRENT_HEALTH.containsKey(player.getUUID())) {
            REAL_CURRENT_HEALTH.put(player.getUUID(), currentReal);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            REAL_CURRENT_HEALTH.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        REAL_CURRENT_HEALTH.remove(event.getEntity().getUUID());
    }
}