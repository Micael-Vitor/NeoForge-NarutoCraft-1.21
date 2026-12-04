package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

// Projétil arremessável que gera uma nuvem de fumaça densa ao impactar
public class SmokeBombEntity extends ThrowableItemProjectile {

    // Variáveis centralizadas para facilitar o balanceamento depois
    private float cloudRadius = 6.0F;
    private int cloudDurationTicks = 1200; // 7 segundos (1200 ticks = 1 minuto)

    public SmokeBombEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public SmokeBombEntity(LivingEntity shooter, Level level) {
        super(ModEntities.SMOKE_BOMB.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItens.SMOKE_BOMB.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level().isClientSide) {
            SmokeCloudEntity smokeCloud = new SmokeCloudEntity(
                    this.level(),
                    this.getX(),
                    this.getY() + 0.1D,
                    this.getZ()
            );

            if (this.getOwner() instanceof LivingEntity livingOwner) {
                smokeCloud.setOwner(livingOwner);
            }

            smokeCloud.setRadius(this.cloudRadius);
            smokeCloud.setRadiusOnUse(0.0F);
            smokeCloud.setRadiusPerTick(0.0F);
            smokeCloud.setDuration(this.cloudDurationTicks);
            smokeCloud.setWaitTime(0);

            // Desativa o efeito interno padrão da AreaEffectCloud para que o SmokeCloudEntity
            // controle quem recebe o efeito (respeitando affectOwner)

            this.level().addFreshEntity(smokeCloud);

            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.NEUTRAL,
                    1.2F,
                    0.8F
            );

            this.discard();
        }
    }
}