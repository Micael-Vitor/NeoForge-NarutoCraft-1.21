package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

// Projétil explosivo puramente arremessável: detona ao tocar bloco ou entidade sem dropar a kunai
public class BombKunaiEntity extends ThrowableItemProjectile {

    // Valores fáceis de alterar depois no balanceamento
    private float explosionRadius = 3.5F;
    private boolean causesFire = false;

    public BombKunaiEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public BombKunaiEntity(LivingEntity shooter, Level level) {
        super(ModEntities.BOMB_KUNAI.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItens.BOMB_KUNAI.get();
    }

    // Dispara tanto ao acertar entidade (onHitEntity) quanto bloco (onHitBlock)
    public static boolean isExplodingWithoutDrops = false;
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level().isClientSide) {
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();

            this.level().explode(
                    this,
                    x,
                    y,
                    z,
                    this.explosionRadius,
                    this.causesFire,
                    Level.ExplosionInteraction.BLOCK
            );

            // Remove apenas os drops de blocos/itens recém-gerados por esta explosão,
            // sem apagar itens que já estavam no chão antes (tickCount > 1)
            double radius = this.explosionRadius + 2.0;
            AABB area = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
            for (ItemEntity itemEntity : this.level().getEntitiesOfClass(ItemEntity.class, area)) {
                if (itemEntity.tickCount <= 1) {
                    itemEntity.discard();
                }
            }

            this.discard();
        }
    }
}