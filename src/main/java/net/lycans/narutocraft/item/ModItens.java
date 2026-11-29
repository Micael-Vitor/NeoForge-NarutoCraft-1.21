package net.lycans.narutocraft.item;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.item.custom.Food_Pill;
import net.lycans.narutocraft.item.custom.ModTwoHands;
import net.lycans.narutocraft.item.custom.ScrollMissionItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItens {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NarutoCraft.MODID);


    public static final DeferredItem<Item> SHURIKEN = ITEMS.register("shuriken",
            ()-> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GIANT_SHURIKEN = ITEMS.register("giant_shuriken",
            ()-> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SENBON = ITEMS.register("senbon",
            ()-> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BOMB_KUNAI = ITEMS.register("bomb_kunai",
            ()-> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PAPER_BOMB = ITEMS.register("paper_bomb",
            ()-> new Item(new Item.Properties()));


    public static final DeferredItem<SwordItem> BLADE_CHAKA = ITEMS.register("blade_chakra",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> TANTO = ITEMS.register("tanto",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> KUNAI = ITEMS.register("kunai",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> THREE_POINTS_KUNAI = ITEMS.register("three_points_kunai",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));



    public static final DeferredItem<SwordItem> HIRAMEKAREI = ITEMS.register("hiramekarei",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<Item> KABUTOWARI_AXE = ITEMS.register("kabutowari_axe",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<Item> KABUTOWARI_HAMMER = ITEMS.register("kabutowari_hammer",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<Item> RIGHT_KIBA = ITEMS.register("right_kiba",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<Item> LEFT_KIBA = ITEMS.register("left_kiba",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<SwordItem> KUBIKIRIBOCHO = ITEMS.register("kubikiribocho",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> NUIBARI = ITEMS.register("nuibari",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> SAMEHADA = ITEMS.register("samehada",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));






    public static final DeferredItem<Item> RAW_CHAKRA_METAL = ITEMS.register("raw_chakra_metal",
            ()-> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CHAKRA_METAL = ITEMS.register("chakra_metal",
            ()-> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SCROLL_MISSION_D = ITEMS.register("scroll_mission_d",
            ()-> new ScrollMissionItem(new Item.Properties()));

    public static final DeferredItem<Food_Pill> FOOD_PILL = ITEMS.register("food_pill",
            () -> new Food_Pill(Food_Pill.FOOD_PILL, Food_Pill.DEFAULT_COOLDOWN_TICKS));



    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
