package net.lycans.narutocraft.datagen;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, NarutoCraft.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItens.RAW_CHAKRA_METAL.get());
        basicItem(ModItens.CHAKRA_METAL.get());

        basicItem(ModItens.KUNAI.get());
        basicItem(ModItens.FOOD_PILL.get());

    }
}
