package net.lycans.narutocraft.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// Classe reutilizável para qualquer item puramente arremessável (sem ataque corpo a corpo)
public class ModThrowableItem extends Item {

    @FunctionalInterface
    public interface ProjectileFactory<T extends ThrowableItemProjectile> {
        T create(LivingEntity shooter, Level level);
    }

    private final ProjectileFactory<?> projectileFactory;
    // Fáceis de alterar depois para balanceamento
    private final float throwVelocity;
    private final int cooldownTicks;

    public ModThrowableItem(
            Properties properties,
            ProjectileFactory<?> projectileFactory,
            float throwVelocity,
            int cooldownTicks
    ) {
        super(properties);
        this.projectileFactory = projectileFactory;
        this.throwVelocity = throwVelocity;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                0.7F,
                1.2F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
        );

        player.getCooldowns().addCooldown(this, this.cooldownTicks);

        if (!level.isClientSide) {
            ThrowableItemProjectile projectile = this.projectileFactory.create(player, level);
            projectile.setItem(stack.copyWithCount(1));
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, this.throwVelocity, 1.0F);
            level.addFreshEntity(projectile);

            // Consome 1 da pilha (ex.: 32 -> 31; não gasta no modo criativo)
            stack.consume(1, player);
        }

        player.awardStat(Stats.ITEM_USED.get(this));

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}