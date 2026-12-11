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

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerenciador da História Principal (lado do servidor).
 * Usa os attachments, rede e métodos já existentes no projeto:
 * - ModAttachments.STORY_PROGRESS / StoryProgressData
 * - ModAttachments.PLAYER_STATS / PlayerStats (concede AP e TP sem alterar tpBoughtPoints)
 * - ModNetwork.syncStoryToPlayer / ModNetwork.syncToPlayer
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StoryManager {

    // Jogadores que derrotaram o inimigo "mizuki" (HostileEnemyEntity) nesta sessão
    private static final Set<UUID> MIZUKI_DEFEATED_PLAYERS = ConcurrentHashMap.newKeySet();

    // Requisito genérico (Item + quantidade mínima exigida)
    public record ItemRequirement(Item item, int amount) {}

    // Requisitos de itens do Capítulo 1 (3 de cada tinta nativa entregues ao Naruto)
    private static final ItemRequirement[] CHAPTER_1_ITEMS = {
            new ItemRequirement(Items.RED_DYE, 3),
            new ItemRequirement(Items.YELLOW_DYE, 3),
            new ItemRequirement(Items.BLUE_DYE, 3)
    };

    // Condições automáticas por capítulo (sem precisar de NPC).
    // CHAPTER_1 retorna false aqui porque exige falar com o NPC "naruto" e entregar as tintas.
    private static boolean isAutoConditionMet(
            StoryChapter chapter,
            ServerPlayer player,
            PlayerStats stats,
            StoryProgressData story
    ) {
        return switch (chapter) {
            case CHAPTER_1 -> false;
            case CHAPTER_2 -> hasItem(player, ModItens.KUNAI.get(), 3);
            case CHAPTER_3 -> MIZUKI_DEFEATED_PLAYERS.contains(player.getUUID());
        };
    }

    // Verifica se a entidade clicada é uma StoryEntity com o ID esperado ("naruto", "kakashi", "guy"...)
    private static boolean isStoryNpc(Entity target, String expectedStoryId) {
        return target instanceof StoryEntity storyEntity && storyEntity.isStoryId(expectedStoryId);
    }

    // Verifica diretamente (>=) se o jogador possui a quantidade do item no inventário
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

    // Verifica se todos os requisitos de um array de itens foram atendidos
    public static boolean hasAllItems(ServerPlayer player, ItemRequirement... requirements) {
        if (player == null || requirements == null) {
            return false;
        }
        for (ItemRequirement req : requirements) {
            if (!hasItem(player, req.item(), req.amount())) {
                return false;
            }
        }
        return true;
    }

    // Consome uma quantidade de um item caso o jogador possua o suficiente
    public static boolean consumeItem(ServerPlayer player, Item item, int amount) {
        if (!hasItem(player, item, amount)) {
            return false;
        }
        player.getInventory().clearOrCountMatchingItems(
                stack -> !stack.isEmpty() && stack.is(item),
                amount,
                player.inventoryMenu.getCraftSlots()
        );
        player.inventoryMenu.broadcastChanges();
        return true;
    }

    // Consome múltiplos itens de forma atômica (só remove se todos estiverem presentes)
    public static boolean consumeItems(ServerPlayer player, ItemRequirement... requirements) {
        if (!hasAllItems(player, requirements)) {
            return false;
        }
        for (ItemRequirement req : requirements) {
            player.getInventory().clearOrCountMatchingItems(
                    stack -> !stack.isEmpty() && stack.is(req.item()),
                    req.amount(),
                    player.inventoryMenu.getCraftSlots()
            );
        }
        player.inventoryMenu.broadcastChanges();
        return true;
    }

    // Entrega ao clicar com botão direito na StoryEntity do capítulo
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

        // Capítulo 1: exige falar com o NPC de ID "naruto" e entregar as 3 tintas de cada cor
        if (current == StoryChapter.CHAPTER_1 && isStoryNpc(event.getTarget(), "naruto")) {
            if (story.currentChapterReady()) {
                player.sendSystemMessage(Component.literal(
                        "Naruto: Já recebi as tintas! Abra a aba Story para concluir o capítulo."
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
                    "Você entregou as tintas ao Naruto! Abra a aba Story para concluir o capítulo."
            ));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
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
            player.setData(ModAttachments.STORY_PROGRESS, current.withIncrementedHit());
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
            // Capítulo 3: detecta quando o jogador derrota um HostileEnemyEntity com ID "mizuki"
            if (victim instanceof HostileEnemyEntity enemy && enemy.isEnemyType("mizuki")) {
                MIZUKI_DEFEATED_PLAYERS.add(player.getUUID());
                player.sendSystemMessage(Component.literal(
                        "Você derrotou Mizuki! Abra a aba Story (V) para concluir o Capítulo 3."
                ).withStyle(ChatFormatting.GOLD));
            }

            StoryProgressData current = player.getData(ModAttachments.STORY_PROGRESS);
            player.setData(ModAttachments.STORY_PROGRESS, current.withIncrementedKill());
            evaluateAndSync(player);
        }
    }

    // Reavalia se o capítulo atual está pronto e sincroniza o estado com o cliente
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

    // Reseta o progresso da história e limpa flags temporárias de missão
    public static void resetStoryProgress(ServerPlayer player) {
        MIZUKI_DEFEATED_PLAYERS.remove(player.getUUID());
        player.setData(ModAttachments.STORY_PROGRESS, StoryProgressData.DEFAULT);
        evaluateAndSync(player);
    }

    // Conclui o capítulo atual, entrega AP/TP sem mexer em tpBoughtPoints e avança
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