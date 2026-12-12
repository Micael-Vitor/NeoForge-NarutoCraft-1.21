package net.lycans.narutocraft.event;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.custom.StoryEntity;
import net.lycans.narutocraft.entity.custom.TrainingDummyEntity;
import net.lycans.narutocraft.entity.enemies.HostileEnemyEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Registra os atributos base (vida, dano, defesa, velocidade etc.) das entidades vivas do mod.
 * Obrigatório para entidades que estendem PathfinderMob / Monster, evitando erro de AttributeSupplier nulo.
 */
@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEntityAttributes {

    @SubscribeEvent
    public static void onRegisterAttributes(EntityAttributeCreationEvent event) {
        // Atributos do NPC genérico da história
        event.put(ModEntities.STORY_ENTITY.get(), StoryEntity.createAttributes().build());

        // Atributos base da entidade hostil genérica (Mizuki e demais inimigos)
        event.put(ModEntities.HOSTILE_ENEMY.get(), HostileEnemyEntity.createAttributes().build());

        event.put(ModEntities.TRAINING_DUMMY.get(), TrainingDummyEntity.createAttributes().build());

    }

}