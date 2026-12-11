package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.story.StoryProgressData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    // DeferredRegister específico para Attachments do NeoForge no namespace do mod
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NarutoCraft.MODID);

    // Registra "narutocraft:player_stats" em cada entidade de jogador
    public static final Supplier<AttachmentType<PlayerStats>> PLAYER_STATS =
            ATTACHMENT_TYPES.register("player_stats", () ->
                    AttachmentType.builder(() -> PlayerStats.DEFAULT) // Valor inicial quando não há dado salvo
                            .serialize(PlayerStats.CODEC)           // Persiste ao salvar/fechar o mundo
                            .copyOnDeath()                          // Preserva os stats ao morrer e renascer
                            .build()
            );

    // Chame este método no construtor de NarutoCraft.java
    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

    public static final Supplier<AttachmentType<DynamicGrowthData>> DYNAMIC_GROWTH =
            ATTACHMENT_TYPES.register("dynamic_growth", () ->
                    AttachmentType.builder(() -> DynamicGrowthData.DEFAULT)
                            .serialize(DynamicGrowthData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    public static final Supplier<AttachmentType<StoryProgressData>> STORY_PROGRESS =
            ATTACHMENT_TYPES.register("story_progress", () ->
                    AttachmentType.builder(() -> StoryProgressData.DEFAULT)
                            .serialize(StoryProgressData.CODEC)
                            .copyOnDeath()
                            .build()
            );
}