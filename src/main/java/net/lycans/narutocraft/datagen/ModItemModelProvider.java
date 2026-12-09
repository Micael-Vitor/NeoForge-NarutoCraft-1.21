package net.lycans.narutocraft.datagen;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;

public class ModItemModelProvider extends ItemModelProvider {

    private static LinkedHashMap<ResourceKey<TrimMaterial>, Float> trimMaterials = new LinkedHashMap<>();
    static {
        trimMaterials.put(TrimMaterials.QUARTZ, 0.1F);
        trimMaterials.put(TrimMaterials.IRON, 0.2F);
        trimMaterials.put(TrimMaterials.NETHERITE, 0.3F);
        trimMaterials.put(TrimMaterials.REDSTONE, 0.4F);
        trimMaterials.put(TrimMaterials.COPPER, 0.5F);
        trimMaterials.put(TrimMaterials.GOLD, 0.6F);
        trimMaterials.put(TrimMaterials.EMERALD, 0.7F);
        trimMaterials.put(TrimMaterials.DIAMOND, 0.8F);
        trimMaterials.put(TrimMaterials.LAPIS, 0.9F);
        trimMaterials.put(TrimMaterials.AMETHYST, 1.0F);
    }

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, NarutoCraft.MODID, existingFileHelper);
    }

    private void largeHandheldItem(Item item, float scaleX, float scaleY, float translateY) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        withExistingParent(id.getPath(), mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/" + id.getPath()))
                .transforms()
                // Mão direita em 3ª pessoa (onde a espada aparece grande nas costas/mão)
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(0, -90, 55)
                .translation(0, translateY, 1.5f)
                .scale(scaleX, scaleY, 0.85f)
                .end()
                // Mão esquerda em 3ª pessoa
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(0, 90, -55)
                .translation(0, translateY, 1.5f)
                .scale(scaleX, scaleY, 0.85f)
                .end()
                // Mão direita em 1ª pessoa
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, -90, 25)
                .translation(1.13f, 3.2f, 1.13f)
                .scale(scaleX * 0.8f, scaleY * 0.8f, 0.68f)
                .end()
                // Mão esquerda em 1ª pessoa
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, 90, -25)
                .translation(1.13f, 3.2f, 1.13f)
                .scale(scaleX * 0.8f, scaleY * 0.8f, 0.68f)
                .end()
                .end();
    }


    private void handheldItem(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        withExistingParent(id.getPath(), mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/" + id.getPath()));
    }



    @Override
    protected void registerModels() {
        basicItem(ModItens.RAW_CHAKRA_METAL.get());
        basicItem(ModItens.CHAKRA_METAL.get());


        basicItem(ModItens.BOMB_KUNAI.get());
        basicItem(ModItens.SMOKE_BOMB.get());
        basicItem(ModItens.LIGHT_BOMB.get());
        basicItem(ModItens.PAPER_BOMB.get());
        basicItem(ModItens.SHURIKEN.get());
        basicItem(ModItens.GIANT_SHURIKEN.get());
        basicItem(ModItens.SENBON.get());


        basicItem(ModItens.SCROLL_MISSION_D.get());
//        basicItem(ModItens.NARUTO_SONG_MUSIC_DISC.get());


        basicItem(ModItens.FOOD_PILL.get());
        basicItem(ModItens.BLOOD_PILL.get());
        basicItem(ModItens.CHAKRA_PILL.get());
        basicItem(ModItens.SPINACH_PILL.get());
        basicItem(ModItens.CURRY_PILL.get());
        basicItem(ModItens.PEPER_PILL.get());
        basicItem(ModItens.RAMEN.get());
        basicItem(ModItens.ONIGIRI.get());
        basicItem(ModItens.DANGO.get());
        basicItem(ModItens.BENTO.get());
        basicItem(ModItens.COREAN_BARBECUE.get());


        handheldItem(ModItens.BLADE_CHAKA.get());
        handheldItem(ModItens.KUNAI.get());

        handheldItem(ModItens.TANTO.get());
        handheldItem(ModItens.THREE_POINTS_KUNAI.get());
        handheldItem(ModItens.GUNBAI.get());

        largeHandheldItem(ModItens.HIRAMEKAREI.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.KABUTOWARI_AXE.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.KABUTOWARI_HAMMER.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.RIGHT_KIBA.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.LEFT_KIBA.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.NUIBARI.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.SHIBUKI.get(), 1.7f, 1.7f, 6f);
        largeHandheldItem(ModItens.SAMEHADA.get(), 1.7f, 1.7f, 6f);
        largeHandheldItem(ModItens.KUBIKIRIBOCHO.get(), 1.4f, 1.4f, 5.5f);


        trimmedArmorItem(ModItens.NARUTO_HELMET);
        trimmedArmorItem(ModItens.NARUTO_CHESTPLATE);
        trimmedArmorItem(ModItens.NARUTO_LEGGINGS);
        trimmedArmorItem(ModItens.NARUTO_BOOTS);

    }

    // Shoutout to El_Redstoniano for making this
    private void trimmedArmorItem(DeferredItem<ArmorItem> itemDeferredItem) {
        final String MOD_ID = NarutoCraft.MODID; // Change this to your mod id

        if(itemDeferredItem.get() instanceof ArmorItem armorItem) {
            trimMaterials.forEach((trimMaterial, value) -> {
                float trimValue = value;

                String armorType = switch (armorItem.getEquipmentSlot()) {
                    case HEAD -> "helmet";
                    case CHEST -> "chestplate";
                    case LEGS -> "leggings";
                    case FEET -> "boots";
                    default -> "";
                };

                String armorItemPath = armorItem.toString();
                String trimPath = "trims/items/" + armorType + "_trim_" + trimMaterial.location().getPath();
                String currentTrimName = armorItemPath + "_" + trimMaterial.location().getPath() + "_trim";
                ResourceLocation armorItemResLoc = ResourceLocation.parse(armorItemPath);
                ResourceLocation trimResLoc = ResourceLocation.parse(trimPath); // minecraft namespace
                ResourceLocation trimNameResLoc = ResourceLocation.parse(currentTrimName);

                // This is used for making the ExistingFileHelper acknowledge that this texture exist, so this will
                // avoid an IllegalArgumentException
                existingFileHelper.trackGenerated(trimResLoc, PackType.CLIENT_RESOURCES, ".png", "textures");

                // Trimmed armorItem files
                getBuilder(currentTrimName)
                        .parent(new ModelFile.UncheckedModelFile("item/generated"))
                        .texture("layer0", armorItemResLoc.getNamespace() + ":item/" + armorItemResLoc.getPath())
                        .texture("layer1", trimResLoc);

                // Non-trimmed armorItem file (normal variant)
                this.withExistingParent(itemDeferredItem.getId().getPath(),
                                mcLoc("item/generated"))
                        .override()
                        .model(new ModelFile.UncheckedModelFile(trimNameResLoc.getNamespace()  + ":item/" + trimNameResLoc.getPath()))
                        .predicate(mcLoc("trim_type"), trimValue).end()
                        .texture("layer0",
                                ResourceLocation.fromNamespaceAndPath(MOD_ID,
                                        "item/" + itemDeferredItem.getId().getPath()));
            });
        }
    }
}
