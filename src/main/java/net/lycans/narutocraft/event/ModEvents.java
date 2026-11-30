package net.lycans.narutocraft.event;



import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.item.ModItens;
import net.lycans.narutocraft.potion.ModPotion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;


@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModEvents {

    @SubscribeEvent
    public static void onBrewingRecipeRegister(RegisterBrewingRecipesEvent event){
        PotionBrewing.Builder builder = event.getBuilder();

        builder.addMix(Potions.AWKWARD, ModItens.CHAKRA_METAL.get(), ModPotion.CHAKRA_POTION);
    }

}