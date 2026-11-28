package net.lycans.narutocraft.datagen;

import com.ibm.icu.impl.CurrencyData;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

import static com.ibm.icu.impl.CurrencyData.provider;

public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, NarutoCraft.MODID, existingFileHelper);

    }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .add(ModBlocks.CHAKRA_METAL_DEEPSLATE_ORE.get())
                    .add(ModBlocks.CHAKRA_METAL_BLOCK.get());

            tag(BlockTags.NEEDS_IRON_TOOL)
                    .add(ModBlocks.CHAKRA_METAL_DEEPSLATE_ORE.get())
                    .add(ModBlocks.CHAKRA_METAL_BLOCK.get());

        }
}
