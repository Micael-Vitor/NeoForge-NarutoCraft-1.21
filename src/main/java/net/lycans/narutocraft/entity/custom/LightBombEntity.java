package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

import java.util.List;

// Projétil arremessável que gera um clarão intenso, cega e revela alvos na área
public class LightBombEntity extends ThrowableItemProjectile {

    // Variáveis centralizadas para facilitar o balanceamento depois
    private double effectRadius = 6.0D;          // Alcance do clarão em blocos
    private int blindnessTicks = 80;             // 4 segundos de cegueira (20 ticks = 1s)
    private int nauseaTicks = 60;                // 3 segundos de desorientação (0 para desativar)
    private int glowingTicks = 100;              // 5 segundos revelando contornos dos alvos (0 para desativar)
    private boolean affectOwner = true;         // false = quem jogou não é cegado pela própria bomba
    private boolean requireLineOfSight = true;   // true = paredes bloqueiam o clarão

    public LightBombEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public LightBombEntity(LivingEntity shooter, Level level) {
        super(ModEntities.LIGHT_BOMB.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItens.LIGHT_BOMB.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            spawnLightFlash(serverLevel);
            applyFlashEffects();

            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundSource.NEUTRAL,
                    1.6F,
                    1.4F
            );

            this.discard();
        }
    }

    private void spawnLightFlash(ServerLevel serverLevel) {
        double x = this.getX();
        double y = this.getY() + 0.15D;
        double z = this.getZ();

        // Clarão central intenso
        serverLevel.sendParticles(ParticleTypes.FLASH, x, y, z, 2, 0.1D, 0.1D, 0.1D, 0.0D);

        // Fagulhas luminosas espalhando em esfera ao redor do impacto
        serverLevel.sendParticles(ParticleTypes.END_ROD, x, y, z, 45, 0.6D, 0.6D, 0.6D, 0.25D);
        serverLevel.sendParticles(ParticleTypes.FIREWORK, x, y, z, 35, 0.4D, 0.4D, 0.4D, 0.2D);
    }

    private void applyFlashEffects() {
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        AABB area = new AABB(
                x - this.effectRadius, y - this.effectRadius, z - this.effectRadius,
                x + this.effectRadius, y + this.effectRadius, z + this.effectRadius
        );

        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, area);

        for (LivingEntity target : targets) {
            if (!target.isAlive()) {
                continue;
            }
            if (!this.affectOwner && owner != null && target.getUUID().equals(owner.getUUID())) {
                continue;
            }
            if (target.distanceToSqr(this) > this.effectRadius * this.effectRadius) {
                continue;
            }
            // Se houver parede sólida entre a bomba e o alvo, o clarão não atravessa
            if (this.requireLineOfSight && !target.hasLineOfSight(this)) {
                continue;
            }

            if (this.blindnessTicks > 0) {
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, this.blindnessTicks, 0, false, true, true));
            }
            if (this.nauseaTicks > 0) {
                target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, this.nauseaTicks, 0, false, false, true));
            }
            if (this.glowingTicks > 0) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, this.glowingTicks, 0, false, false, true));
            }
        }
    }
}