package net.lycans.narutocraft.event;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.ModAttributes;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModAttributeEvents {

    @SubscribeEvent
    public static void modifyAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.DEFENSE_PERCENT);
    }
}