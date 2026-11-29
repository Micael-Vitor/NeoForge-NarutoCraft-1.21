package net.lycans.narutocraft.item;

import net.lycans.narutocraft.util.ModTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class ModToollTiers {
    public static final Tier CHAKRA_METAL = new SimpleTier(ModTags.Blocks.INCORRECT_FOR_CHAKRA_METAL_TOOL,
            1400, 4f, 3f, 10, ()-> Ingredient.of(ModItens.CHAKRA_METAL));

}
