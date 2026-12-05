package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

// @EventBusSubscriber faz o NeoForge registrar automaticamente os @SubscribeEvent desta classe
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StatAttributeApplier {

    // IDs únicos dos modificadores para não colidir com itens, buffs ou outros mods
    private static final ResourceLocation STRENGTH_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_strength");

    private static final ResourceLocation VITALITY_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_vitality");

    private static final ResourceLocation RESISTANCE_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_resistance");

    // Multiplicadores iniciais (ajuste conforme seu balanceamento)
    private static final double DAMAGE_PER_STRENGTH = 0.5;    // +0.5 de dano por ponto de Força
    private static final double HEALTH_PER_VITALITY = 2.0;    // +2.0 de vida máx (1 coração) por ponto de Vitalidade
    private static final double ARMOR_PER_RESISTANCE = 1.0;   // +1.0 de armadura por ponto de Resistência

    // Reaplica os atributos quando o jogador entra no mundo/servidor
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        applyTo(event.getEntity());
    }

    // Reaplica os atributos quando o jogador renasce após morrer
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        applyTo(event.getEntity());
    }

    // Reaplica os atributos ao trocar de dimensão (ex.: Overworld <-> Nether)
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        applyTo(event.getEntity());
    }

    public static void applyTo(Player player) {
        // Modificação de atributos acontece sempre no servidor
        if (player.level().isClientSide()) return;

        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);

        // Subtrai 1 pois o valor inicial padrão de Força, Vitalidade e Resistência é 1
        double strengthBonus = Math.max(0, stats.strength() - 1) * DAMAGE_PER_STRENGTH;
        double vitalityBonus = Math.max(0, stats.vitality() - 1) * HEALTH_PER_VITALITY;
        double resistanceBonus = Math.max(0, stats.resistance() - 1) * ARMOR_PER_RESISTANCE;

        applyModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), STRENGTH_MODIFIER_ID, strengthBonus);
        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), VITALITY_MODIFIER_ID, vitalityBonus);
        applyModifier(player.getAttribute(Attributes.ARMOR), RESISTANCE_MODIFIER_ID, resistanceBonus);

        // Evita que a vida atual fique maior que a nova vida máxima caso algum bônus seja reduzido
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        if (player instanceof ServerPlayer serverPlayer) {
            ModNetwork.syncToPlayer(serverPlayer);
        }
    }

    private static void applyModifier(AttributeInstance instance, ResourceLocation id, double amount) {
        if (instance == null) return;

        // Remove versão anterior antes de adicionar para nunca acumular duplicado
        instance.removeModifier(id);

        if (amount != 0.0) {
            instance.addTransientModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE)
            );
        }
    }

    public static void apply(ServerPlayer target, PlayerStats freshStats) {
        if (target.level().isClientSide()) return;
        target.setData(ModAttachments.PLAYER_STATS, freshStats);
        applyTo(target);
    }
}