package net.lycans.narutocraft.comands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.StatAttributeApplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class ModComands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("ncstats")
                        // /ncstats info -> exibe stats salvos e valores reais calculados no jogador
                        .then(Commands.literal("info")
                                .executes(ctx -> showInfo(ctx.getSource().getPlayerOrException())))

                        // /ncstats addpoints <quantidade> -> dá pontos livres para testar distribuição
                        .then(Commands.literal("addpoints")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 999))
                                        .executes(ctx -> addPoints(
                                                ctx.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(ctx, "amount")
                                        ))))

                        // /ncstats upgrade <atributo> <quantidade> -> gasta pontos livres no atributo escolhido
                        .then(Commands.literal("upgrade")
                                .then(Commands.literal("strength")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 999))
                                                .executes(ctx -> upgradeStat(ctx.getSource().getPlayerOrException(), "strength", IntegerArgumentType.getInteger(ctx, "amount")))))
                                .then(Commands.literal("vitality")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 999))
                                                .executes(ctx -> upgradeStat(ctx.getSource().getPlayerOrException(), "vitality", IntegerArgumentType.getInteger(ctx, "amount")))))
                                .then(Commands.literal("resistance")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 999))
                                                .executes(ctx -> upgradeStat(ctx.getSource().getPlayerOrException(), "resistance", IntegerArgumentType.getInteger(ctx, "amount")))))
                                .then(Commands.literal("chakra")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 999))
                                                .executes(ctx -> upgradeStat(ctx.getSource().getPlayerOrException(), "chakra", IntegerArgumentType.getInteger(ctx, "amount"))))))

                        // /ncstats reset [jogador] -> repõe os atributos para PlayerStats.DEFAULT
                        .then(Commands.literal("reset")
                                .executes(ctx -> resetStats(ctx, ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> resetStats(ctx, EntityArgument.getPlayer(ctx, "target")))))
        );
    }

    private static int showInfo(ServerPlayer player) {
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);

        // Valores finais reais após modificadores do Minecraft/mod
        double realMaxHealth = player.getMaxHealth();
        double realAttackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double realArmor = player.getArmorValue();

        player.sendSystemMessage(Component.literal("=== NarutoCraft Stats ==="));
        player.sendSystemMessage(Component.literal(
                "Força: " + stats.strength() +
                        " | Vitalidade: " + stats.vitality() +
                        " | Resistência: " + stats.resistance() +
                        " | Chakra: " + stats.currentChakra() + "/" + stats.chakra()
        ));
        player.sendSystemMessage(Component.literal("Pontos livres: " + stats.tp()));
        player.sendSystemMessage(Component.literal(
                String.format("Real no jogo -> Vida Máx: %.1f | Dano Base: %.1f | Armadura: %d",
                        realMaxHealth, realAttackDamage, (int) realArmor)
        ));

        return 1;
    }

    private static int addPoints(ServerPlayer player, int amount) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats updated = current.withAddedPoints(amount);

        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
        player.sendSystemMessage(Component.literal("+" + amount + " pontos livres! Total: " + updated.tp()));
        return 1;
    }

    private static int upgradeStat(ServerPlayer player, String statName, int amount) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);

        // Impede gastar mais pontos do que o jogador possui
        if (current.tp() < amount) {
            player.sendSystemMessage(Component.literal("Pontos insuficientes! Disponíveis: " + current.tp()));
            return 0;
        }

        PlayerStats updated = switch (statName) {
            case "strength" -> current.upgradeStrength(amount);
            case "vitality" -> current.upgradeVitality(amount);
            case "resistance" -> current.upgradeResistance(amount);
            case "chakra" -> current.upgradeChakra(amount);
            default -> current;
        };

        // Persiste no attachment e já atualiza os atributos no servidor
        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
        StatAttributeApplier.applyTo(player);

        // Atualiza vida atual ao subir vitalidade para facilitar enxergar o aumento na barra de corações
        if ("vitality".equals(statName)) {
            player.setHealth(player.getMaxHealth());
        }

        player.sendSystemMessage(Component.literal("Upou " + statName + " em +" + amount + "!"));
        return showInfo(player);
    }

    private static int resetStats(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        PlayerStats freshStats = PlayerStats.DEFAULT;
        target.setData(ModAttachments.PLAYER_STATS, freshStats);
        ModNetwork.syncToPlayer(target);
        StatAttributeApplier.applyTo(target);

        if (target.getHealth() > target.getMaxHealth()) {
            target.setHealth(target.getMaxHealth());
        }

        context.getSource().sendSuccess(
                () -> Component.literal("Atributos resetados para " + target.getName().getString() + "!"),
                true
        );
        return 1;
    }
}
