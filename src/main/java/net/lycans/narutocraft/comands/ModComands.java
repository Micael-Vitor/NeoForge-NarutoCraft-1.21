package net.lycans.narutocraft.comands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Locale;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.lycans.narutocraft.stats.ModAttachments;
import net.lycans.narutocraft.stats.NinjutsuAttackLogic;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.StatAttributeApplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class ModComands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        registerNcStats(event.getDispatcher());
    }

    private static void registerNcStats(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("ncstats")
                        .requires(source -> source.hasPermission(0))
                        .then(Commands.literal("info")
                                .executes(ctx -> showInfo(ctx.getSource().getPlayerOrException())))
                        .then(Commands.literal("addpoints")
                                .then(Commands.argument("points", IntegerArgumentType.integer(1, 99999))
                                        .executes(ctx -> addPoints(
                                                ctx.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(ctx, "points")
                                        ))))
                        .then(Commands.literal("upgrade")
                                .then(Commands.literal("strength")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 99999))
                                                .executes(ctx -> upgradeStat(
                                                        ctx.getSource().getPlayerOrException(),
                                                        "strength",
                                                        IntegerArgumentType.getInteger(ctx, "amount")
                                                ))))
                                .then(Commands.literal("vitality")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 99999))
                                                .executes(ctx -> upgradeStat(
                                                        ctx.getSource().getPlayerOrException(),
                                                        "vitality",
                                                        IntegerArgumentType.getInteger(ctx, "amount")
                                                ))))
                                .then(Commands.literal("resistance")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 99999))
                                                .executes(ctx -> upgradeStat(
                                                        ctx.getSource().getPlayerOrException(),
                                                        "resistance",
                                                        IntegerArgumentType.getInteger(ctx, "amount")
                                                ))))
                                .then(Commands.literal("ninjutsu")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 99999))
                                                .executes(ctx -> upgradeStat(
                                                        ctx.getSource().getPlayerOrException(),
                                                        "ninjutsu",
                                                        IntegerArgumentType.getInteger(ctx, "amount")
                                                ))))
                                .then(Commands.literal("chakra")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 99999))
                                                .executes(ctx -> upgradeStat(
                                                        ctx.getSource().getPlayerOrException(),
                                                        "chakra",
                                                        IntegerArgumentType.getInteger(ctx, "amount")
                                                )))))
                        .then(Commands.literal("stamina")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 1000000))
                                        .executes(ctx -> setStamina(
                                                ctx.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(ctx, "amount")
                                        ))))

                        .then(Commands.literal("speed")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 1000000))
                                        .executes(ctx -> upgradeStat(
                                                ctx.getSource().getPlayerOrException(),
                                                "speed",
                                                IntegerArgumentType.getInteger(ctx, "amount")
                                        ))))
                        .then(Commands.literal("chakra_test")
                                .then(Commands.argument("ticks", IntegerArgumentType.integer(0, 200))
                                        .executes(ctx -> testChakraAttack(
                                                ctx.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(ctx, "ticks")
                                        ))))
                        .then(Commands.literal("reset")
                                .executes(ctx -> resetStats(ctx.getSource().getPlayerOrException())))
        );
    }

    private static int showInfo(ServerPlayer player) {
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        player.sendSystemMessage(Component.literal(
                String.format(Locale.US,
                        "STR: %d | VIT: %d | RES: %d | NIN: %d | TP: %d | CHK: %d/%d | STM: %d/%d",
                        stats.strength(),
                        stats.vitality(),
                        stats.resistance(),
                        stats.ninjutsu(),
                        stats.tp(),
                        stats.currentChakra(),
                        stats.chakra(),
                        stats.currentStamina(),
                        stats.stamina()
                )
        ));
        return 1;
    }

    private static int addPoints(ServerPlayer player, int points) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats updated = current.withAddedPoints(points);
        StatAttributeApplier.apply(player, updated);
        player.sendSystemMessage(Component.literal("Pontos adicionados: +" + points + " (TP total: " + updated.tp() + ")"));
        return 1;
    }

    private static int upgradeStat(ServerPlayer player, String stat, int amount) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats updated = switch (stat) {
            case "strength" -> current.upgradeStrength(amount);
            case "vitality" -> current.upgradeVitality(amount);
            case "resistance" -> current.upgradeResistance(amount);
            case "ninjutsu" -> current.upgradeNinjutsu(amount);
            case "chakra" -> current.upgradeChakra(amount);
            default -> current;
        };

        StatAttributeApplier.apply(player, updated);

        if ("vitality".equals(stat)) {
            player.setHealth(player.getMaxHealth());
        }

        player.sendSystemMessage(Component.literal(
                "Atributo '" + stat + "' atualizado! TP restante: " + updated.tp()
        ));
        return 1;
    }

    private static int setStamina(ServerPlayer player, int value) {
        PlayerStats current = player.getData(ModAttachments.PLAYER_STATS);
        PlayerStats updated = current.withCurrentStamina(value);
        player.setData(ModAttachments.PLAYER_STATS, updated);
        ModNetwork.syncToPlayer(player);
        player.sendSystemMessage(Component.literal(
                "Estamina definida para: " + updated.currentStamina() + "/" + updated.stamina()
        ));
        return 1;
    }

    private static int testChakraAttack(ServerPlayer player, int heldTicks) {
        PlayerStats before = player.getData(ModAttachments.PLAYER_STATS);
        NinjutsuAttackLogic.CastCalculation preview = NinjutsuAttackLogic.evaluate(
                before,
                NinjutsuAttackLogic.BASE_JUTSU_DAMAGE,
                heldTicks
        );

        if (!preview.canAfford()) {
            player.sendSystemMessage(Component.literal(
                    String.format(Locale.US,
                            "Carga %.0f%% exige %d Chakra, mas tens %d/%d.",
                            preview.chargeProgress() * 100F,
                            preview.chakraCost(),
                            before.currentChakra(),
                            before.chakra()
                    )
            ));
            return 0;
        }

        NinjutsuAttackLogic.executeCast(player, NinjutsuAttackLogic.BASE_JUTSU_DAMAGE, heldTicks);
        PlayerStats after = player.getData(ModAttachments.PLAYER_STATS);

        player.sendSystemMessage(Component.literal(
                String.format(Locale.US,
                        "Carga %.0f%% | Dano: %.1f | Chakra gasto: %d | Restante: %d/%d",
                        preview.chargeProgress() * 100F,
                        preview.finalDamage(),
                        preview.chakraCost(),
                        after.currentChakra(),
                        after.chakra()
                )
        ));
        return 1;
    }

    private static int resetStats(ServerPlayer player) {
        StatAttributeApplier.apply(player, PlayerStats.DEFAULT);
        player.setHealth(player.getMaxHealth());
        player.sendSystemMessage(Component.literal("Status redefinidos para o padrão."));
        return 1;
    }
}