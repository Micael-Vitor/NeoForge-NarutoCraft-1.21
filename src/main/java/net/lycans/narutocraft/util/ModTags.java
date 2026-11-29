package net.lycans.narutocraft.util;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static class Blocks{
        public static final TagKey<Block> NEEDS_CHAKRA_METAL_TOOL = createTag("needs_chakra_metal_tool");
        public static final TagKey<Block> INCORRECT_FOR_CHAKRA_METAL_TOOL = createTag("incorrect_for_chakra_metal_tool");



        private static TagKey<Block> createTag(String name){
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, name));
        }

    }
    public static class Items{
        private static TagKey<Item> createTag(String name){
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, name));
        }
    }

}
