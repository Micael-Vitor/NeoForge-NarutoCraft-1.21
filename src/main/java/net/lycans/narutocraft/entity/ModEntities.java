package net.lycans.narutocraft.entity;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.custom.Giant_Shuriken_Entity;
import net.lycans.narutocraft.entity.custom.KunaiEntity;
import net.lycans.narutocraft.entity.custom.ShurikenEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPE =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, NarutoCraft.MODID);



    // Exemplo de registro de um projétil usando o mesmo DeferredRegister ENTITY_TYPE
    public static final Supplier<EntityType<KunaiEntity>> KUNAI = ENTITY_TYPE.register(
            "kunai",
            () -> EntityType.Builder.<KunaiEntity>of(KunaiEntity::new, MobCategory.MISC)
                    // Tamanho pequeno para o projétil voar sem travar em blocos ou portas
                    .sized(0.25F, 0.25F)
                    // Frequência de atualização de posição no cliente e alcance de rastreamento
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("kunai")
    );

    public static final Supplier<EntityType<ShurikenEntity>> SHURIKEN = ENTITY_TYPE.register(
            "shuriken",
            () -> EntityType.Builder.<ShurikenEntity>of(ShurikenEntity::new, MobCategory.MISC)
                    // Tamanho pequeno para o projétil voar sem travar em blocos ou portas
                    .sized(0.25F, 0.25F)
                    // Frequência de atualização de posição no cliente e alcance de rastreamento
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("shuriken"));

    public static final Supplier<EntityType<Giant_Shuriken_Entity>> GIANT_SHURIKEN = ENTITY_TYPE.register(
            "giant_shuriken",
            () -> EntityType.Builder.<Giant_Shuriken_Entity>of(Giant_Shuriken_Entity::new, MobCategory.MISC)
                    // Tamanho pequeno para o projétil voar sem travar em blocos ou portas
                    .sized(0.65F, 0.35F)
                    // Frequência de atualização de posição no cliente e alcance de rastreamento
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("giant_shuriken"));


    public static void register(IEventBus eventBus){
        ENTITY_TYPE.register(eventBus);
    }
}
