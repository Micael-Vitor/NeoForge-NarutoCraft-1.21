package net.lycans.narutocraft.stats;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Aplica o bônus de movimento do atributo SPD:
 * - Andando (!player.isSprinting()): limitado em até 100% (1.0x da velocidade base)
 * - Correndo (player.isSprinting()): limitado em até 400% (4.0x da velocidade base)
 */
@EventBusSubscriber(modid = NarutoCraft.MODID)
public class SpeedAttributeHandler {

    private static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "shinobi_speed_bonus");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PlayerStats stats = player.getData(ModAttachments.PLAYER_STATS);
        applySpeed(player, stats);
    }

    public static void applySpeed(ServerPlayer player, PlayerStats stats) {
        AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null || stats == null) {
            return;
        }

        // Andando: teto de 100% (1.0x) | Correndo: teto de 400% (4.0x)
        double multiplier = player.isSprinting()
                ? PlayerStats.calculateSpeedMultiplier(stats.speed())
                : PlayerStats.calculateWalkSpeedMultiplier(stats.speed());

        double bonus = multiplier - 1.0D;

        AttributeModifier existing = attr.getModifier(SPEED_MODIFIER_ID);
        if (Math.abs(bonus) < 0.0001D) {
            if (existing != null) {
                attr.removeModifier(SPEED_MODIFIER_ID);
            }
            return;
        }

        if (existing != null && Math.abs(existing.amount() - bonus) < 0.0001D) {
            return;
        }

        attr.removeModifier(SPEED_MODIFIER_ID);
        attr.addTransientModifier(new AttributeModifier(
                SPEED_MODIFIER_ID,
                bonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        ));
    }
}