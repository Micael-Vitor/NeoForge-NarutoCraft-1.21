package net.lycans.narutocraft.story;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.custom.StoryEntity;
import net.lycans.narutocraft.entity.custom.TrainingDummyEntity;
import net.lycans.narutocraft.entity.enemies.HostileEnemyEntity;
import net.lycans.narutocraft.network.ModNetwork;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.PlayerStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerenciador da História Principal (lado do servidor).
 * Contabiliza objetivos apenas após o jogador clicar em "Iniciar Missão".
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StoryManager {

    private static final Map<UUID, Set<Integer>> STARTED_CHAPTERS_BY_PLAYER = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> PARTIAL_DISTANCE_BY_PLAYER = new ConcurrentHashMap<>();

    public record ItemRequirement(java.util.function.Supplier<? extends Item> item, int amount) {}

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
        PARTIAL_DISTANCE_BY_PLAYER.remove(player.getUUID());

        player.sendSystemMessage(Component.literal(
                "Missão iniciada: " + current.title + "! Agora os objetivos estão sendo contabilizados."
        ).withStyle(ChatFormatting.YELLOW));

        evaluateAndSync(player);
    }

    public static boolean hasStartedChapter(ServerPlayer player, StoryChapter chapter) {
        if (player == null || chapter == null) {
            return false;
        }
        Set<Integer> started = STARTED_CHAPTERS_BY_PLAYER.get(player.getUUID());
        return started != null && started.contains(chapter.index);
    }

    public static void clearSessionStoryFlags(ServerPlayer player) {
        if (player != null) {
            STARTED_CHAPTERS_BY_PLAYER.remove(player.getUUID());
            PARTIAL_DISTANCE_BY_PLAYER.remove(player.getUUID());
        }
    }

    public static int countInventoryItem(ServerPlayer player, Item item) {
        if (player == null || item == null) {
            return 0;
        }
        int total = 0;
        Inventory inv = player.getInventory();
        for (ItemStack stack : inv.items) {
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : inv.offhand) {
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean hasItem(ServerPlayer player, Item item, int requiredAmount) {
        return requiredAmount <= 0 || countInventoryItem(player, item) >= requiredAmount;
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

    /**
     * Calcula o progresso atual/meta de cada objetivo de um capítulo no servidor.
     */
    public static List<StoryChapter.ObjectiveProgress> getChapterProgress(
            ServerPlayer player,
            StoryChapter chapter,
            StoryProgressData story
    ) {
        List<StoryChapter.ObjectiveProgress> list = new ArrayList<>(chapter.objectiveDefs.size());
        boolean started = hasStartedChapter(player, chapter);

        for (StoryChapter.ChapterObjective def : chapter.objectiveDefs) {
            int current = switch (def.kind()) {
                case ITEM_COUNT -> started && def.itemSupplier() != null
                        ? countInventoryItem(player, def.itemSupplier().get())
                        : 0;
                case NPC_DELIVERY -> story.currentChapterReady() ? 1 : 0;
                case DUMMY_HITS -> started ? story.dummyHits() : 0;
                case BLOCKS_WALKED -> started ? story.blocksWalked() : 0;
                case BLOCKED_HITS -> started ? story.blockedHits() : 0;
                case ENEMY_DEFEATED -> started && "mizuki".equalsIgnoreCase(def.targetId()) && story.mizukiDefeated()
                        ? 1
                        : 0;
            };
            list.add(new StoryChapter.ObjectiveProgress(def.label(), current, def.target()));
        }

        return list;
    }

    private static boolean areAllObjectivesMet(
            ServerPlayer player,
            StoryChapter chapter,
            StoryProgressData story
    ) {
        if (!hasStartedChapter(player, chapter)) {
            return false;
        }
        List<StoryChapter.ObjectiveProgress> entries = getChapterProgress(player, chapter, story);
        if (entries.isEmpty()) {
            return false;
        }
        for (StoryChapter.ObjectiveProgress entry : entries) {
            if (!entry.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public static void onTrainingDummyHit(ServerPlayer player, TrainingDummyEntity dummy, float damageDealt) {
        if (player == null || dummy == null || damageDealt <= 0.0F) {
            return;
        }

        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (story == null || story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        if (!hasStartedChapter(player, current)) {
            return;
        }

        player.setData(ModAttachments.STORY_PROGRESS, story.withIncrementedDummyHit());
        evaluateAndSync(player);
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (player.isPassenger() || player.isFallFlying()) {
            return;
        }

        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        double stepDist = Math.hypot(dx, dz);

        // Ignora deslocamentos bruscos de teleporte (> 4 blocos em 1 tick)
        if (stepDist <= 0.0001D || stepDist > 4.0D) {
            return;
        }

        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (story == null || story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        if (!hasStartedChapter(player, current)) {
            return;
        }

        double accumulated = PARTIAL_DISTANCE_BY_PLAYER.getOrDefault(player.getUUID(), 0.0D) + stepDist;
        int wholeBlocks = (int) Math.floor(accumulated);

        if (wholeBlocks > 0) {
            PARTIAL_DISTANCE_BY_PLAYER.put(player.getUUID(), accumulated - wholeBlocks);
            player.setData(ModAttachments.STORY_PROGRESS, story.withAddedBlocksWalked(wholeBlocks));
            evaluateAndSync(player);
        } else {
            PARTIAL_DISTANCE_BY_PLAYER.put(player.getUUID(), accumulated);
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (event.getBlockedDamage() <= 0.0F) {
            return;
        }

        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (story == null || story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        if (!hasStartedChapter(player, current)) {
            return;
        }

        player.setData(ModAttachments.STORY_PROGRESS, story.withIncrementedBlockedHit());
        evaluateAndSync(player);
    }

    private static boolean isStoryNpc(Entity target, String expectedStoryId) {
        return target instanceof StoryEntity storyEntity && storyEntity.isStoryId(expectedStoryId);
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
                        "Naruto: Abra a aba Story (V) e clique em \"Iniciar Missão\" antes de falar comigo!"
                ).withStyle(ChatFormatting.YELLOW));
                return;
            }

            if (story.currentChapterReady()) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Já recebi as tintas! Abra a aba Story para concluir o capítulo."
                ));
                return;
            }

            ItemRequirement[] chapter1Items = {
                    new ItemRequirement(net.minecraft.world.item.Items.RED_DYE::asItem, 3),
                    new ItemRequirement(net.minecraft.world.item.Items.YELLOW_DYE::asItem, 3),
                    new ItemRequirement(net.minecraft.world.item.Items.BLUE_DYE::asItem, 3)
            };

            if (!consumeItems(player, chapter1Items)) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Preciso de 3 tintas vermelhas, 3 amarelas e 3 azuis!"
                ));
                return;
            }

            player.setData(ModAttachments.STORY_PROGRESS, story.withReady(true));
            ModNetwork.syncStoryToPlayer(player);
            player.sendSystemMessage(Component.literal(
                    "Você entregou as tintas ao Naruto! Abra a aba Story para concluir o capítulo."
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
        if (event.getEntity() instanceof TrainingDummyEntity) {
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

            if (activeChapterStarted && victim instanceof HostileEnemyEntity enemy) {
                String enemyId = enemy.getEnemyTypeId() != null
                        ? enemy.getEnemyTypeId().trim().toLowerCase(Locale.ROOT)
                        : "";
                if ("mizuki".equals(enemyId)) {
                    current = current.withMizukiDefeated(true);
                    player.setData(ModAttachments.STORY_PROGRESS, current);
                    if (current.getCurrentChapter() == StoryChapter.CHAPTER_5) {
                        player.sendSystemMessage(Component.literal(
                                "Você derrotou Mizuki! Abra a aba Story (V) para concluir o Capítulo 5."
                        ).withStyle(ChatFormatting.GOLD));
                    }
                }
            }

            if (activeChapterStarted) {
                player.setData(ModAttachments.STORY_PROGRESS, current.withIncrementedKill());
            }
            evaluateAndSync(player);
        }
    }

    public static void evaluateAndSync(ServerPlayer player) {
        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);

        if (story.isAllCompleted()) {
            player.setData(ModAttachments.STORY_PROGRESS, story.withReady(false));
            ModNetwork.syncStoryToPlayer(player);
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        boolean met = story.currentChapterReady() || areAllObjectivesMet(player, current, story);

        player.setData(ModAttachments.STORY_PROGRESS, story.withReady(met));
        ModNetwork.syncStoryToPlayer(player);
    }

    public static void resetStoryProgress(ServerPlayer player) {
        if (player == null) {
            return;
        }
        clearSessionStoryFlags(player);
        player.setData(ModAttachments.STORY_PROGRESS, StoryProgressData.DEFAULT);
        evaluateAndSync(player);
    }

    public static boolean completeCurrentChapter(ServerPlayer player) {
        evaluateAndSync(player);
        StoryProgressData story = player.getData(ModAttachments.STORY_PROGRESS);
        if (!story.currentChapterReady()) {
            return false;
        }

        PARTIAL_DISTANCE_BY_PLAYER.remove(player.getUUID());

        StoryChapter completed = story.getCurrentChapter();
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats rewarded = stats
                .withAddedAp(completed.rewardAp)
                .withAddedTp(completed.rewardTp);
        player.setData(ModAttachments.PLAYER_STATS, rewarded);

        int newHighest = Math.max(story.highestCompletedIndex(), completed.index);
        int nextIndex = completed.hasNext() ? completed.next().index : completed.index;

        StoryProgressData advanced = story.forNextChapter(nextIndex, newHighest);
        player.setData(ModAttachments.STORY_PROGRESS, advanced);

        ModNetwork.syncToPlayer(player);
        evaluateAndSync(player);
        return true;
    }
}