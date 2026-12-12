package net.lycans.narutocraft.entity;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.custom.*;
import net.lycans.narutocraft.entity.enemies.HostileEnemyEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Registro central de todas as entidades do mod no DeferredRegister ENTITY_TYPE[cite: 4].
 */
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPE =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, NarutoCraft.MODID);

    // NPC genérico da história (controlado por storyId: "naruto", "kakashi", "guy", etc.)
    public static final Supplier<EntityType<StoryEntity>> STORY_ENTITY = ENTITY_TYPE.register(
            "story_entity",
            () -> EntityType.Builder.<StoryEntity>of(StoryEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("story_entity")
    );

    // Entidade hostil genérica para inimigos do mod (lê os stats de ModEnemiesEntity pelo ID)
    public static final Supplier<EntityType<HostileEnemyEntity>> HOSTILE_ENEMY = ENTITY_TYPE.register(
            "hostile_enemy",
            () -> EntityType.Builder.<HostileEnemyEntity>of(HostileEnemyEntity::new, MobCategory.MONSTER)
                    // Hitbox humanóide padrão (largura 0.6, altura 1.8)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("hostile_enemy")
    );

    // Projéteis existentes do mod
    public static final Supplier<EntityType<KunaiEntityMod>> KUNAI = ENTITY_TYPE.register(
            "kunai",
            () -> EntityType.Builder.<KunaiEntityMod>of(KunaiEntityMod::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("kunai")
    );

    public static final Supplier<EntityType<ShurikenEntityMod>> SHURIKEN = ENTITY_TYPE.register(
            "shuriken",
            () -> EntityType.Builder.<ShurikenEntityMod>of(ShurikenEntityMod::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("shuriken")
    );

    public static final Supplier<EntityType<GiantShurikenEntityMod>> GIANT_SHURIKEN = ENTITY_TYPE.register(
            "giant_shuriken",
            () -> EntityType.Builder.<GiantShurikenEntityMod>of(GiantShurikenEntityMod::new, MobCategory.MISC)
                    .sized(0.65F, 0.35F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("giant_shuriken")
    );

    public static final Supplier<EntityType<SenbonEntityMod>> SENBON = ENTITY_TYPE.register(
            "senbon",
            () -> EntityType.Builder.<SenbonEntityMod>of(SenbonEntityMod::new, MobCategory.MISC)
                    .sized(0.15F, 0.15F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("senbon")
    );

    public static final Supplier<EntityType<BombKunaiEntity>> BOMB_KUNAI = ENTITY_TYPE.register(
            "bomb_kunai",
            () -> EntityType.Builder.<BombKunaiEntity>of(BombKunaiEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("bomb_kunai")
    );

    public static final Supplier<EntityType<SmokeBombEntity>> SMOKE_BOMB = ENTITY_TYPE.register(
            "smoke_bomb",
            () -> EntityType.Builder.<SmokeBombEntity>of(SmokeBombEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("smoke_bomb")
    );

    public static final Supplier<EntityType<PaperBombEntity>> PAPER_BOMB = ENTITY_TYPE.register(
            "paper_bomb",
            () -> EntityType.Builder.<PaperBombEntity>of(PaperBombEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.08F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .build("paper_bomb")
    );

    public static final Supplier<EntityType<LightBombEntity>> LIGHT_BOMB = ENTITY_TYPE.register(
            "light_bomb",
            () -> EntityType.Builder.<LightBombEntity>of(LightBombEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("light_bomb")
    );

    public static final Supplier<EntityType<TrainingDummyEntity>> TRAINING_DUMMY =
            ENTITY_TYPE.register("training_dummy", () -> EntityType.Builder
                    .<TrainingDummyEntity>of(TrainingDummyEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .build("training_dummy"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPE.register(eventBus);
    }
}