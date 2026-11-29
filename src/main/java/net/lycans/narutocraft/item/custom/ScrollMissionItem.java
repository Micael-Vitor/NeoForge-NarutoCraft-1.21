package net.lycans.narutocraft.item.custom;

import net.lycans.narutocraft.component.MissionsData;
import net.lycans.narutocraft.component.ModDataComponent;
import net.lycans.narutocraft.component.ModMissions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ScrollMissionItem extends Item {

    public ScrollMissionItem(Properties properties) {
        // Cria o MissionsData inicial a partir do enum para bater com o tipo do DataComponentType
        super(properties.stacksTo(1).component(
                ModDataComponent.MISSION_DATA.get(),
                ModMissions.OBTER_3_SHURIKENS.createInitialData()
        ));
    }

    public static void setMission(ItemStack stack, ModMissions mission) {
        // Grava o MissionsData inicial da missão escolhida no ItemStack
        stack.set(ModDataComponent.MISSION_DATA.get(), mission.createInitialData());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity instanceof Player player) {
            MissionsData data = stack.get(ModDataComponent.MISSION_DATA.get());

            if (data != null && !data.completed()) {
                ModMissions mission = ModMissions.byId(data.missionId());
                int newCount = mission.calculateProgress(player);

                if (newCount != data.current()) {
                    MissionsData updated = data.withCount(newCount);
                    stack.set(ModDataComponent.MISSION_DATA.get(), updated);

                    if (updated.completed()) {
                        player.sendSystemMessage(Component.literal("Missão concluída: " + updated.missionName() + "!")
                                .withStyle(ChatFormatting.GREEN));
                    }
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            MissionsData data = stack.get(ModDataComponent.MISSION_DATA.get());
            if (data != null) {
                String status = data.completed() ? "Concluída!" : data.current() + "/" + data.target();
                player.sendSystemMessage(Component.literal(data.missionName() + " - " + status)
                        .withStyle(data.completed() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        MissionsData data = stack.get(ModDataComponent.MISSION_DATA.get());

        if (data != null) {
            tooltip.add(Component.literal("Missão: " + data.missionName()).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Progresso: " + data.current() + "/" + data.target())
                    .withStyle(data.completed() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }

        super.appendHoverText(stack, context, tooltip, flag);
    }
}