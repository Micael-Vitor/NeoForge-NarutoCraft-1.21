package net.lycans.narutocraft.event;



import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.client.TrainingDummyRenderer;
import net.lycans.narutocraft.entity.custom.BombKunaiEntity;
import net.lycans.narutocraft.item.ModItens;
import net.lycans.narutocraft.potion.ModPotion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;


@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModEvents {

    @SubscribeEvent
    public static void onBrewingRecipeRegister(RegisterBrewingRecipesEvent event){
        PotionBrewing.Builder builder = event.getBuilder();

        builder.addMix(Potions.AWKWARD, ModItens.CHAKRA_METAL.get(), ModPotion.CHAKRA_POTION);
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (BombKunaiEntity.isExplodingWithoutDrops) {
            event.getDrops().clear();
            event.setCanceled(true);
        }
    }
}