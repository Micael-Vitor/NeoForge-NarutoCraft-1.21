package net.lycans.narutocraft.datagen;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.block.ModBlocks;
import net.lycans.narutocraft.component.MissionsData;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, NarutoCraft.MODID, existingFileHelper);
    }


    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.SWORDS)
                .add(ModItens.BLADE_CHAKA.get())
                .add(ModItens.KUNAI.get())
                .add(ModItens.TANTO.get())
                .add(ModItens.THREE_POINTS_KUNAI.get())


                .add(ModItens.HIRAMEKAREI.get())
                .add(ModItens.KABUTOWARI_HAMMER.get())
                .add(ModItens.KABUTOWARI_AXE.get())
                .add(ModItens.KUBIKIRIBOCHO.get())
                .add(ModItens.LEFT_KIBA.get())
                .add(ModItens.RIGHT_KIBA.get())
                .add(ModItens.NUIBARI.get())
                .add(ModItens.SAMEHADA.get())
                .add(ModItens.SHIBUKI.get());


        this.tag(ItemTags.TRIMMABLE_ARMOR)
                .add(ModItens.NARUTO_HELMET.get())
                .add(ModItens.NARUTO_CHESTPLATE.get())
                .add(ModItens.NARUTO_LEGGINGS.get())
                .add(ModItens.NARUTO_BOOTS.get());

    }
}
