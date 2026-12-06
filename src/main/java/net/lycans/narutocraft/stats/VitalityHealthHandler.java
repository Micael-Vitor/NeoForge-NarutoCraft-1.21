package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.event.ModAttributeCapEvents;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class VitalityHealthHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO DE VIDA POR VITALIDADE
    // =========================================================
    public static final double HEALTH_PER_VITALITY = 2.0D;

    public static double getRealMaxHealth(Player player) {
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        double baseMax = player.getMaxHealth();
        double bonusHealth = Math.max(0, stats.vitality() - 1) * HEALTH_PER_VITALITY;
        double total = baseMax + bonusHealth;
        return Math.max(1.0D, Math.min(ModAttributeCapEvents.PLAYER_MAX_HEALTH_CAP, total));
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        double maxAllowed = getRealMaxHealth(player);
        if (player.getHealth() + event.getAmount() > maxAllowed) {
            event.setAmount((float) Math.max(0.0D, maxAllowed - player.getHealth()));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide() || !player.isAlive()) {
            return;
        }
        double maxAllowed = getRealMaxHealth(player);
        if (player.getHealth() > maxAllowed) {
            player.setHealth((float) maxAllowed);
        }
    }
}