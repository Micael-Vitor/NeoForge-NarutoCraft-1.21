package net.lycans.narutocraft.story;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.custom.StoryEntity;
import net.lycans.narutocraft.entity.enemies.HostileEnemyEntity;
import net.lycans.narutocraft.item.ModItens;
import net.lycans.narutocraft.network.ModNetwork;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.PlayerStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Gerenciador da História Principal (lado do servidor).
 * Só começa a contabilizar/validar os objetivos de um capítulo depois que o jogador
 * clicar no botão "Iniciar Missão" no separador Story.
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StoryManager {

    // Mapa: UUID do jogador -> conjunto de índices de capítulos já iniciados (0, 1, 2...)
    private static final Map<UUID, Set<Integer>> STARTED_CHAPTERS_BY_PLAYER = new ConcurrentHashMap<>();

    // Mapa: UUID do jogador -> conjunto de IDs de inimigos derrotados ("mizuki", "zabuza", etc.)
    private static final Map<UUID, Set<String>> DEFEATED_ENEMIES_BY_PLAYER = new ConcurrentHashMap<>();

    // Registos auxiliares para requisitos de itens por capítulo
    public record ItemRequirement(Supplier<? extends Item> item, int amount) {}

    private static final ItemRequirement[] CHAPTER_1_ITEMS = {
            new ItemRequirement(() -> Items.RED_DYE, 3),
            new ItemRequirement(() -> Items.YELLOW_DYE, 3),
            new ItemRequirement(() -> Items.BLUE_DYE, 3)
    };

    // Itens exigidos no Capítulo 2: 1 Kunai, 5 Shurikens e 3 Shurikens Gigantes
    private static final ItemRequirement[] CHAPTER_2_ITEMS = {
            new ItemRequirement(ModItens.KUNAI, 1),
            new ItemRequirement(ModItens.SHURIKEN, 5),
            new ItemRequirement(ModItens.GIANT_SHURIKEN, 3)
    };

    /**
     * Marca o capítulo atual como iniciado para começar a contabilizar/validar os objetivos.
     */
    public static void startCurrentChapter(ServerPlayer player) {
        if (player == null) {
            return;
        }

        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (story == null || story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        STARTED_CHAPTERS_BY_PLAYER
                .computeIfAbsent(player.getUUID(), ignored -> ConcurrentHashMap.newKeySet())
                .add(current.index);

        player.sendSystemMessage(Component.literal(
                "Missão iniciada: " + current.title + "! Agora os objetivos estão a ser contabilizados."
        ).withStyle(ChatFormatting.YELLOW));

        evaluateAndSync(player);
    }

    /**
     * Verifica se o jogador já clicou em "Iniciar Missão" para o capítulo indicado.
     */
    public static boolean hasStartedChapter(ServerPlayer player, StoryChapter chapter) {
        if (player == null || chapter == null) {
            return false;
        }
        Set<Integer> started = STARTED_CHAPTERS_BY_PLAYER.get(player.getUUID());
        return started != null && started.contains(chapter.index);
    }

    private static void markEnemyDefeated(ServerPlayer player, String enemyId) {
        if (player == null || enemyId == null || enemyId.isBlank()) {
            return;
        }
        String normalizedId = enemyId.trim().toLowerCase(Locale.ROOT);
        DEFEATED_ENEMIES_BY_PLAYER
                .computeIfAbsent(player.getUUID(), ignored -> ConcurrentHashMap.newKeySet())
                .add(normalizedId);
    }

    public static boolean hasDefeatedEnemy(ServerPlayer player, String enemyId) {
        if (player == null || enemyId == null || enemyId.isBlank()) {
            return false;
        }
        Set<String> defeated = DEFEATED_ENEMIES_BY_PLAYER.get(player.getUUID());
        return defeated != null && defeated.contains(enemyId.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Limpa estados temporários da sessão (capítulos iniciados e inimigos derrotados).
     */
    public static void clearSessionStoryFlags(ServerPlayer player) {
        if (player != null) {
            STARTED_CHAPTERS_BY_PLAYER.remove(player.getUUID());
            DEFEATED_ENEMIES_BY_PLAYER.remove(player.getUUID());
        }
    }

    /**
     * Condições automáticas por capítulo (exige que o capítulo tenha sido iniciado primeiro).
     */
    private static boolean isAutoConditionMet(
            StoryChapter chapter,
            ServerPlayer player,
            PlayerStats stats,
            StoryProgressData story
    ) {
        if (!hasStartedChapter(player, chapter)) {
            return false;
        }

        return switch (chapter) {
            case CHAPTER_1 -> false;
            case CHAPTER_2 -> hasAllItems(player, CHAPTER_2_ITEMS);
            case CHAPTER_3 -> hasItem(player, ModItens.KUNAI.get(), 3);
            case CHAPTER_4 -> hasItem(player, ModItens.KUNAI.get(), 3);
            case CHAPTER_5 -> hasDefeatedEnemy(player, "mizuki");
        };
    }

    private static boolean isStoryNpc(Entity target, String expectedStoryId) {
        return target instanceof StoryEntity storyEntity && storyEntity.isStoryId(expectedStoryId);
    }

    public static boolean hasItem(ServerPlayer player, Item item, int requiredAmount) {
        if (requiredAmount <= 0) {
            return true;
        }
        if (player == null || item == null) {
            return false;
        }
        return player.getInventory().clearOrCountMatchingItems(
                stack -> !stack.isEmpty() && stack.is(item),
                0,
                player.inventoryMenu.getCraftSlots()
        ) >= requiredAmount;
    }

    public static boolean hasAllItems(ServerPlayer player, ItemRequirement... requirements) {
        if (player == null || requirements == null) {
            return false;
        }
        for (ItemRequirement req : requirements) {
            if (!hasItem(player, req.item().get(), req.amount())) {
                return false;
            }
        }
        return true;
    }

    public static boolean consumeItems(ServerPlayer player, ItemRequirement... requirements) {
        if (!hasAllItems(player, requirements)) {
            return false;
        }
        for (ItemRequirement req : requirements) {
            Item targetItem = req.item().get();
            player.getInventory().clearOrCountMatchingItems(
                    stack -> !stack.isEmpty() && stack.is(targetItem),
                    req.amount(),
                    player.inventoryMenu.getCraftSlots()
            );
        }
        player.inventoryMenu.broadcastChanges();
        return true;
    }

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();

        if (current == StoryChapter.CHAPTER_1 && isStoryNpc(event.getTarget(), "naruto")) {
            if (!hasStartedChapter(player, StoryChapter.CHAPTER_1)) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Abre o separador Story (V) e clica em \"Iniciar Missão\" antes de falares comigo!"
                ).withStyle(ChatFormatting.YELLOW));
                return;
            }

            if (story.currentChapterReady()) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Já recebi as tintas! Abre o separador Story para concluir o capítulo."
                ));
                return;
            }

            if (!consumeItems(player, CHAPTER_1_ITEMS)) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Preciso de 3 tintas vermelhas, 3 amarelas e 3 azuis!"
                ));
                return;
            }

            player.setData(ModAttachments.STORY_PROGRESS, story.withReady(true));
            ModNetwork.syncStoryToPlayer(player);
            player.sendSystemMessage(Component.literal(
                    "Entregaste as tintas ao Naruto! Abre o separador Story para concluir o capítulo."
            ));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearSessionStoryFlags(player);
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onContainerClosed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide() || event.getNewDamage() <= 0.0F) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof ServerPlayer player && event.getEntity() != player) {
            StoryProgressData current = player.getData(ModAttachments.STORY_PROGRESS);
            if (!current.isAllCompleted() && hasStartedChapter(player, current.getCurrentChapter())) {
                player.setData(ModAttachments.STORY_PROGRESS, current.withIncrementedHit());
            }
            evaluateAndSync(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Entity killer = event.getSource().getEntity();
        LivingEntity victim = event.getEntity();
        if (killer instanceof ServerPlayer player && victim != player) {
            StoryProgressData current = player.getData(ModAttachments.STORY_PROGRESS);
            boolean activeChapterStarted = !current.isAllCompleted()
                    && hasStartedChapter(player, current.getCurrentChapter());

            // Só contabiliza a derrota do inimigo se o capítulo ativo já tiver sido iniciado
            if (activeChapterStarted && victim instanceof HostileEnemyEntity enemy) {
                String enemyId = enemy.getEnemyTypeId();
                markEnemyDefeated(player, enemyId);

                if (current.getCurrentChapter() == StoryChapter.CHAPTER_5 && "mizuki".equals(enemyId)) {
                    player.sendSystemMessage(Component.literal(
                            "Derrotaste o Mizuki! Abre o separador Story (V) para concluir o Capítulo 5."
                    ).withStyle(ChatFormatting.GOLD));
                }
            }

            if (activeChapterStarted) {
                player.setData(ModAttachments.STORY_PROGRESS, current.withIncrementedKill());
            }
            evaluateAndSync(player);
        }
    }

    /**
     * Reavalia se o capítulo atual está pronto para conclusão e sincroniza com o cliente.
     */
    public static void evaluateAndSync(ServerPlayer player) {
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);

        if (story.isAllCompleted()) {
            player.setData(ModAttachments.STORY_PROGRESS, story.withReady(false));
            ModNetwork.syncStoryToPlayer(player);
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        boolean met = story.currentChapterReady() || isAutoConditionMet(current, player, stats, story);

        player.setData(ModAttachments.STORY_PROGRESS, story.withReady(met));
        ModNetwork.syncStoryToPlayer(player);
    }

    /**
     * Reinicia o progresso da história do jogador e limpa flags temporárias.
     */
    public static void resetStoryProgress(ServerPlayer player) {
        if (player == null) {
            return;
        }
        clearSessionStoryFlags(player);
        player.setData(ModAttachments.STORY_PROGRESS, StoryProgressData.DEFAULT);
        evaluateAndSync(player);
    }

    /**
     * Conclui o capítulo atual caso esteja pronto, atribui AP/TP e avança para o próximo.
     */
    public static boolean completeCurrentChapter(ServerPlayer player) {
        evaluateAndSync(player);
        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (!story.currentChapterReady()) {
            return false;
        }

        StoryChapter completed = story.getCurrentChapter();
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats rewarded = stats
                .withAddedAp(completed.rewardAp)
                .withAddedTp(completed.rewardTp);
        player.setData(ModAttachments.PLAYER_STATS, rewarded);

        int newHighest = Math.max(story.highestCompletedIndex(), completed.index);
        int nextIndex = completed.hasNext() ? completed.next().index : completed.index;

        StoryProgressData advanced = new StoryProgressData(
                nextIndex,
                newHighest,
                story.mobsDefeated(),
                story.combatHitsLanded(),
                false
        );
        player.setData(ModAttachments.STORY_PROGRESS, advanced);

        ModNetwork.syncToPlayer(player);
        evaluateAndSync(player);
        return true;
    }
}
