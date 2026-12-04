package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// Controla a guarda ativa ao segurar o botão direito, bloqueando se o item já tiver uso próprio
@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.GAME)
public class GuardStateHandler {

    // Variáveis centralizadas para ajuste rápido
    private static final int HOLD_TIMEOUT_TICKS = 4;
    private static final boolean CHECK_OFFHAND_TOO = true;

    // Opcional: adicione aqui itens específicos que não devem permitir defesa no botão direito
    private static final Set<Item> BLOCKED_GUARD_ITEMS = new HashSet<>();

    private static final Map<UUID, Integer> LAST_HOLD_TICK = new HashMap<>();

    public static boolean hasOwnRightClickUse(Player player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        if (BLOCKED_GUARD_ITEMS.contains(stack.getItem())) {
            return true;
        }

        // Itens que têm duração de uso (comer, beber, arco, besta, escudo, etc.)
        if (stack.getUseDuration(player) > 0 || stack.getUseAnimation() != UseAnim.NONE) {
            return true;
        }

        return false;
    }

    public static boolean canGuardWithCurrentItems(Player player) {
        if (player == null) {
            return false;
        }

        // Se já está usando algum item (ex.: comendo, carregando ou usando jutsu/item)
        if (player.isUsingItem()) {
            return false;
        }

        if (hasOwnRightClickUse(player, player.getMainHandItem())) {
            return false;
        }

        if (CHECK_OFFHAND_TOO && hasOwnRightClickUse(player, player.getOffhandItem())) {
            return false;
        }

        return true;
    }

    public static boolean isGuarding(Player player) {
        if (player == null || player.level().isClientSide) {
            return false;
        }

        if (!canGuardWithCurrentItems(player)) {
            LAST_HOLD_TICK.remove(player.getUUID());
            return false;
        }

        Integer lastTick = LAST_HOLD_TICK.get(player.getUUID());
        if (lastTick == null) {
            return false;
        }

        return (player.tickCount - lastTick) <= HOLD_TIMEOUT_TICKS;
    }

    private static void markHoldingIfAllowed(Player player, ItemStack clickedStack) {
        if (player == null || player.level().isClientSide) {
            return;
        }

        if (hasOwnRightClickUse(player, clickedStack) || !canGuardWithCurrentItems(player)) {
            LAST_HOLD_TICK.remove(player.getUUID());
            return;
        }

        LAST_HOLD_TICK.put(player.getUUID(), player.tickCount);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!canGuardWithCurrentItems(event.getEntity()) || hasOwnRightClickUse(event.getEntity(), event.getItemStack())) {
            return;
        }
        markHoldingIfAllowed(event.getEntity(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!canGuardWithCurrentItems(event.getEntity()) || hasOwnRightClickUse(event.getEntity(), stack)) {
            return;
        }
        markHoldingIfAllowed(event.getEntity(), stack);
    }

    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide) {
            markHoldingIfAllowed(player, event.getItemStack());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!canGuardWithCurrentItems(player)) {
            LAST_HOLD_TICK.remove(player.getUUID());
            return;
        }

        Integer lastTick = LAST_HOLD_TICK.get(player.getUUID());
        if (lastTick != null && (player.tickCount - lastTick) > HOLD_TIMEOUT_TICKS) {
            LAST_HOLD_TICK.remove(player.getUUID());
        }
    }
}