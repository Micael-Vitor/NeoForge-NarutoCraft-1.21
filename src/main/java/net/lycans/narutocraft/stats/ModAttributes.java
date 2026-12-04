package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// Atributo percentual próprio do mod (ex.: 0.25 = 25% de redução de dano)
public class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, NarutoCraft.MODID);

    // Variáveis centralizadas de balanceamento do atributo
    public static final double DEFAULT_DEFENSE_PERCENT = 0.0D; // 0% inicial
    public static final double MIN_DEFENSE_PERCENT = 0.0D;     // 0% mínimo
    public static final double MAX_DEFENSE_PERCENT = 0.85D;    // 85% teto padrão (ajuste conforme suas classes)

    public static final DeferredHolder<Attribute, Attribute> DEFENSE_PERCENT = ATTRIBUTES.register(
            "defense_percent",
            () -> new RangedAttribute(
                    "attribute." + NarutoCraft.MODID + ".defense_percent",
                    DEFAULT_DEFENSE_PERCENT,
                    MIN_DEFENSE_PERCENT,
                    MAX_DEFENSE_PERCENT
            ).setSyncable(true)
    );

    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
    }
}