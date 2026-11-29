package net.lycans.narutocraft.datagen;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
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
        basicItem(ModItens.PAPER_BOMB.get());
        basicItem(ModItens.SHURIKEN.get());
        basicItem(ModItens.GIANT_SHURIKEN.get());
        basicItem(ModItens.SENBON.get());


        basicItem(ModItens.SCROLL_MISSION_D.get());


        basicItem(ModItens.FOOD_PILL.get());


        handheldItem(ModItens.BLADE_CHAKA.get());
        handheldItem(ModItens.KUNAI.get());
        handheldItem(ModItens.TANTO.get());
        handheldItem(ModItens.THREE_POINTS_KUNAI.get());

        largeHandheldItem(ModItens.HIRAMEKAREI.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.KABUTOWARI_AXE.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.KABUTOWARI_HAMMER.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.RIGHT_KIBA.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.LEFT_KIBA.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.NUIBARI.get(), 1.4f, 1.4f, 5.5f);
        largeHandheldItem(ModItens.SAMEHADA.get(), 1.7f, 1.7f, 6f);
        largeHandheldItem(ModItens.KUBIKIRIBOCHO.get(), 1.4f, 1.4f, 5.5f);



    }
}
