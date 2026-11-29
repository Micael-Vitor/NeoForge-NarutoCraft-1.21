package net.lycans.narutocraft.item.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

public class ModTwoHands extends SwordItem {

    public ModTwoHands(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);

        if (!attacker.level().isClientSide() && attacker instanceof Player player) {
            onHitEffect(stack, target, player);
        }

        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (usedHand == InteractionHand.OFF_HAND) {
            if (!level.isClientSide() && !player.getCooldowns().isOnCooldown(this)) {
                performOffhandStrike(level, player, stack);
                player.getCooldowns().addCooldown(this, 20);
            }
            player.swing(InteractionHand.OFF_HAND);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!level.isClientSide()) {
            onSecondaryAction(level, player, stack, usedHand);
        }

        return InteractionResultHolder.pass(stack);
    }

    private void performOffhandStrike(Level level, Player player, ItemStack stack) {
        var look = player.getLookAngle().normalize();
        var eyePos = player.getEyePosition();
        var reachEnd = eyePos.add(look.scale(3.5));
        var box = player.getBoundingBox().expandTowards(look.scale(3.5)).inflate(1.0);

        var hitResult = ProjectileUtil.getEntityHitResult(
                player,
                eyePos,
                reachEnd,
                box,
                entity -> !entity.isSpectator() && entity.isPickable() && entity instanceof LivingEntity,
                3.5 * 3.5
        );

        if (hitResult != null && hitResult.getEntity() instanceof LivingEntity target) {
            float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            target.hurt(player.damageSources().playerAttack(player), damage * 0.85f);
            stack.hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
            onHitEffect(stack, target, player);
        }
    }

    protected void onHitEffect(ItemStack stack, LivingEntity target, Player player) {
        // Sem efeito extra por enquanto
    }

    protected void onSecondaryAction(Level level, Player player, ItemStack stack, InteractionHand hand) {
        // Sem ação especial por enquanto
    }
}