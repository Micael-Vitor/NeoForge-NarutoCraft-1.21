package net.lycans.narutocraft.item;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.custom.*;
import net.lycans.narutocraft.item.custom.*;
import net.lycans.narutocraft.sound.ModSounds;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItens {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NarutoCraft.MODID);


    public static final DeferredItem<ModThrowableItem> SHURIKEN = ITEMS.register(
            "shuriken",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(32), ShurikenEntityMod::new, 1.5F, 10));

    public static final DeferredItem<ModThrowableItem> GIANT_SHURIKEN = ITEMS.register(
            "giant_shuriken",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(16), GiantShurikenEntityMod::new, 1.0F, 20));

    public static final DeferredItem<ModThrowableItem> SENBON = ITEMS.register(
            "senbon",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(64), SenbonEntityMod::new, 2F, 5));



    public static final DeferredItem<ModThrowableItem> BOMB_KUNAI = ITEMS.register(
            "bomb_kunai",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(16), BombKunaiEntity::new, 1.5F, 50));

    public static final DeferredItem<ModThrowableItem> SMOKE_BOMB = ITEMS.register(
            "smoke_bomb",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(16), SmokeBombEntity::new, 1.3F, 50));

    public static final DeferredItem<PaperBombItem> PAPER_BOMB = ITEMS.register(
            "paper_bomb",
            () -> new PaperBombItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<ModThrowableItem> LIGHT_BOMB = ITEMS.register(
            "light_bomb",
            () -> new ModThrowableItem(new Item.Properties().stacksTo(16), LightBombEntity::new, 1.4F, 20));


    public static final DeferredItem<SwordItem> BLADE_CHAKA = ITEMS.register("blade_chakra",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> TANTO = ITEMS.register("tanto",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<ModThrowableSwordItem> KUNAI = ITEMS.register(
            "kunai",
            () -> new ModThrowableSwordItem(
                    ModToollTiers.CHAKRA_METAL,
                    new Item.Properties().attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5F)),
                    1.6F, 20));



    public static final DeferredItem<SwordItem> THREE_POINTS_KUNAI = ITEMS.register("three_points_kunai",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> GUNBAI = ITEMS.register("gunbai",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));



    public static final DeferredItem<SwordItem> HIRAMEKAREI = ITEMS.register("hiramekarei",
            ()-> new SwordItem(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f ))));

    public static final DeferredItem<SwordItem> KABUTOWARI_AXE = ITEMS.register("kabutowari_axe",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<SwordItem> KABUTOWARI_HAMMER = ITEMS.register("kabutowari_hammer",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<SwordItem> RIGHT_KIBA = ITEMS.register("right_kiba",
            () -> new ModTwoHands(ModToollTiers.CHAKRA_METAL, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ModToollTiers.CHAKRA_METAL, 11, -1.5f))));

    public static final DeferredItem<SwordItem> LEFT_KIBA = ITEMS.register("left_kiba",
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

    public static final DeferredItem<SwordItem> SHIBUKI = ITEMS.register("shibuki",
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

    public static final DeferredItem<Item> BLOOD_PILL = ITEMS.register("blood_pill",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.blood_pill)));

    public static final DeferredItem<Item> CHAKRA_PILL = ITEMS.register("chakra_pill",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.chakra_pill)));

    public static final DeferredItem<Item> SPINACH_PILL = ITEMS.register("spinach_pill",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.spinach_pill)));

    public static final DeferredItem<Item> CURRY_PILL = ITEMS.register("curry_pill",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.curry_pill)));

    public static final DeferredItem<Item> PEPER_PILL = ITEMS.register("peper_pill",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.peper_pill)));

    public static final DeferredItem<Item> RAMEN = ITEMS.register("ramen",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.ramen)));

    public static final DeferredItem<Item> DANGO = ITEMS.register("dango",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.dango)));

    public static final DeferredItem<Item> ONIGIRI = ITEMS.register("onigiri",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.onigiri)));

    public static final DeferredItem<Item> BENTO = ITEMS.register("bento",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.bento)));

    public static final DeferredItem<Item> COREAN_BARBECUE = ITEMS.register("corean_barbecue",
            ()-> new Item(new Item.Properties().food(ModFoodProperties.corean_barbecue)));




    public static final DeferredItem<ArmorItem> NARUTO_HELMET = ITEMS.register("naruto_helmet",
            ()-> new ArmorItem(ModArmorMaterials.NARUTO_CLOTHES, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(19))));

    public static final DeferredItem<ArmorItem> NARUTO_CHESTPLATE = ITEMS.register("naruto_chestplate",
            ()-> new ArmorItem(ModArmorMaterials.NARUTO_CLOTHES, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(19))));

    public static final DeferredItem<ArmorItem> NARUTO_LEGGINGS = ITEMS.register("naruto_leggings",
            ()-> new ArmorItem(ModArmorMaterials.NARUTO_CLOTHES, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(19))));

    public static final DeferredItem<ArmorItem> NARUTO_BOOTS = ITEMS.register("naruto_boots",
            ()-> new ArmorItem(ModArmorMaterials.NARUTO_CLOTHES, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(19))));


//    public static final DeferredItem<Item> NARUTO_SONG_MUSIC_DISC = ITEMS.register("naruto_song_music_disc",
//            ()-> new Item(new Item.Properties().jukeboxPlayable(ModSounds.NARUTO_SONG_KEY).stacksTo(1)));



    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
