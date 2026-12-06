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

@EventBusSubscriber(modid = NarutoCraft.MODID)
public class StatAttributeApplier {

    private static final ResourceLocation STRENGTH_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_strength");

    private static final ResourceLocation VITALITY_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_vitality");

    private static final ResourceLocation RESISTANCE_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "stat_resistance");

    public static final double DAMAGE_PER_STRENGTH = 0.5;
    private static final double HEALTH_PER_VITALITY = VitalityHealthHandler.HEALTH_PER_VITALITY;
    private static final double ARMOR_PER_RESISTANCE = 1.0;

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        applyTo(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        applyTo(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        applyTo(event.getEntity());
    }

    public static void applyTo(Player player) {
        if (player.level().isClientSide()) return;

        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);

        double rawVitalityBonus = Math.max(0, stats.vitality() - 1) * HEALTH_PER_VITALITY;
        // Respeita o limite de 1024 do atributo MAX_HEALTH do Minecraft (base 20 + até 1004 de bônus)
        double clampedAttributeVitalityBonus = Math.min(1004.0D, rawVitalityBonus);
        double resistanceBonus = Math.max(0, stats.resistance() - 1) * ARMOR_PER_RESISTANCE;

        AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(STRENGTH_MODIFIER_ID);
        }

        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), VITALITY_MODIFIER_ID, clampedAttributeVitalityBonus);
        applyModifier(player.getAttribute(Attributes.ARMOR), RESISTANCE_MODIFIER_ID, resistanceBonus);

        double realMax = VitalityHealthHandler.getRealMaxHealth(player);
        if (player.getHealth() > realMax) {
            player.setHealth((float) realMax);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            ModNetwork.syncToPlayer(serverPlayer);
        }
    }

    private static void applyModifier(AttributeInstance instance, ResourceLocation id, double amount) {
        if (instance == null) return;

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