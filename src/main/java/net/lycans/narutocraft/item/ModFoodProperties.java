package net.lycans.narutocraft.item;

import net.lycans.narutocraft.effect.ModEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public class ModFoodProperties {

    public static final FoodProperties ramen = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .build();

    public static final FoodProperties dango = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .build();

    public static final FoodProperties onigiri = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .build();

    public static final FoodProperties bento = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .build();

    public static final FoodProperties corean_barbecue = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .build();




    public static final FoodProperties blood_pill = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120, 5), 1.0f).build();

    public static final FoodProperties chakra_pill = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(ModEffects.CHAKRA_REGEN, 300, 0), 1.0f).build();

    public static final FoodProperties spinach_pill = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120, 5), 1.0f).build();

    public static final FoodProperties curry_pill = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120, 5), 1.0f).build();

    public static final FoodProperties peper_pill = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120, 5), 1.0f).build();

}