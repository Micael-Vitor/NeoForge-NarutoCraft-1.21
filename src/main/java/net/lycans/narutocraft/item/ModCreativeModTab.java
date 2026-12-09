package net.lycans.narutocraft.item;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NarutoCraft.MODID);

    public static final Supplier<CreativeModeTab> NINJA_ITEMS_TAB = CREATIVE_MODE_TAB.register("ninja_items_tab",
            ()-> CreativeModeTab.builder().icon(() -> new ItemStack((ModItens.KUNAI.get())))
                    .title(Component.translatable("creativetab.narutocraft.ninja_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept((ModItens.CHAKRA_METAL));
                        output.accept((ModItens.RAW_CHAKRA_METAL));
                        output.accept(ModItens.SCROLL_MISSION_D);
                        output.accept(ModItens.BLADE_CHAKA);
                        output.accept(ModItens.BOMB_KUNAI);
                        output.accept(ModItens.SMOKE_BOMB);
                        output.accept(ModItens.LIGHT_BOMB);
                        output.accept(ModItens.GIANT_SHURIKEN);
                        output.accept(ModItens.GUNBAI);
                        output.accept(ModItens.HIRAMEKAREI);
                        output.accept(ModItens.KABUTOWARI_AXE);
                        output.accept(ModItens.KABUTOWARI_HAMMER);
                        output.accept(ModItens.RIGHT_KIBA);
                        output.accept(ModItens.LEFT_KIBA);
                        output.accept(ModItens.KUBIKIRIBOCHO);
                        output.accept(ModItens.KUNAI);
                        output.accept(ModItens.NUIBARI);
                        output.accept(ModItens.PAPER_BOMB);
                        output.accept(ModItens.SHIBUKI);
                        output.accept(ModItens.SAMEHADA);
                        output.accept(ModItens.SENBON);
                        output.accept(ModItens.SHURIKEN);
                        output.accept(ModItens.THREE_POINTS_KUNAI);
//                        output.accept(ModItens.NARUTO_SONG_MUSIC_DISC);


                        output.accept((ModItens.NARUTO_HELMET));
                        output.accept((ModItens.NARUTO_CHESTPLATE));
                        output.accept((ModItens.NARUTO_LEGGINGS));
                        output.accept((ModItens.NARUTO_BOOTS));

                    }).build());

    public static final Supplier<CreativeModeTab> NINJA_BLOCK_TAB = CREATIVE_MODE_TAB.register("ninja_blocks_tab",
            ()-> CreativeModeTab.builder().icon(() -> new ItemStack((ModBlocks.CHAKRA_METAL_BLOCK)))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "ninja_items_tab"))
                    .title(Component.translatable("creativetab.narutocraft.ninja_blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.CHAKRA_METAL_BLOCK);
                        output.accept(ModBlocks.CHAKRA_METAL_DEEPSLATE_ORE);
                    }).build());

    public static final Supplier<CreativeModeTab> NARUTO_FOODS = CREATIVE_MODE_TAB.register("naruto_foods_tab",
            ()-> CreativeModeTab.builder().icon(() -> new ItemStack((ModItens.RAMEN.get())))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "ninja_blocks_tab"))
                    .title(Component.translatable("creativetab.narutocraft.naruto_foods"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept((ModItens.FOOD_PILL));
                        output.accept((ModItens.CHAKRA_PILL));
                        output.accept((ModItens.BLOOD_PILL));
                        output.accept((ModItens.SPINACH_PILL));
                        output.accept((ModItens.CURRY_PILL));
                        output.accept((ModItens.PEPER_PILL));
                        output.accept((ModItens.RAMEN));
                        output.accept((ModItens.DANGO));
                        output.accept((ModItens.ONIGIRI));
                        output.accept((ModItens.BENTO));
                        output.accept((ModItens.COREAN_BARBECUE));

                    }).build());


    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }


}
