package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StaminaRegenHandler {

    // =========================================================
    // BALANCEAMENTO RÁPIDO DE REGENERAÇÃO DE ESTAMINA
    // =========================================================
    private static final int REGEN_INTERVAL_TICKS = 10; // A cada 0.5s (10 ticks)
    // Percentual da estamina máxima recuperado por pulso (0.10F = 10%)
    private static final float STAMINA_REGEN_PERCENT = 0.10F;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.level().isClientSide()) {
            return;
        }
        if (player.tickCount % REGEN_INTERVAL_TICKS != 0) {
            return;
        }

        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        int maxStamina = Math.max(1, current.stamina());
        int currentStamina = Math.max(0, current.currentStamina());

        if (currentStamina >= maxStamina) {
            return;
        }

        // 10% da estamina máxima (mínimo de 1 para não travar em valores baixos)
        int regenAmount = Math.max(1, Math.round(maxStamina * STAMINA_REGEN_PERCENT));

        PlayerStats updated = current.restoreStamina(regenAmount);
        if (updated.currentStamina() != currentStamina) {
            player.setData(ModAttachments.PLAYER_STATS, updated);
            ModNetwork.syncToPlayer(player);
        }
    }
}