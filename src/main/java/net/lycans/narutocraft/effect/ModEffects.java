package net.lycans.narutocraft.effect;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, NarutoCraft.MODID);

    // Efeito benéfico (azul) usado pela chakra_pill para acelerar apenas a regeneração de Chakra
    public static final Holder<MobEffect> CHAKRA_REGEN =
            MOB_EFFECTS.register("chakra_regen", () -> new ChakraRegenEffect(MobEffectCategory.BENEFICIAL, 0x1E90FF));

    // Classe interna simples para instanciar o MobEffect (construtor de MobEffect é protected no 1.21)
    private static class ChakraRegenEffect extends MobEffect {
        public ChakraRegenEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }

    // Chame no construtor de NarutoCraft.java: ModEffects.register(modEventBus);
    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}