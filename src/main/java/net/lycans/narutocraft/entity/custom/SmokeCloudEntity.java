package net.lycans.narutocraft.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

// Nuvem de fumaça volumosa que dura alguns segundos, bloqueia visão e aplica efeitos na área
public class SmokeCloudEntity extends AreaEffectCloud {

    // Variáveis rápidas para ajustar no balanceamento depois
    private int smokeHeightBlocks = 3;      // Altura da coluna/esfera de fumaça
    private int burstParticleCount = 140;   // Densidade inicial ao estourar
    private int tickParticleCount = 26;     // Densidade por tick enquanto a fumaça está ativa
    private int effectIntervalTicks = 10;   // Reaplica efeito a cada 0.5s (10 ticks) para manter quem fica dentro
    private int blindnessDuration = 50;     // 2.5 segundos de cegueira
    private int slownessDuration = 40;      // 2.0 segundos de lentidão leve (opcional)
    private boolean affectOwner = false;    // false = quem jogou não fica cego pela própria bomba

    private boolean spawnedInitialBurst = false;

    public SmokeCloudEntity(EntityType<? extends AreaEffectCloud> entityType, Level level) {
        super(entityType, level);
    }

    public SmokeCloudEntity(Level level, double x, double y, double z) {
        this(EntityType.AREA_EFFECT_CLOUD, level);
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        // Mantém a nuvem viva e atualiza o ciclo da AreaEffectCloud
        super.tick();

        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        float radius = this.getRadius();

        // 1. Estouro inicial bem denso assim que a bomba explode
        if (!this.spawnedInitialBurst) {
            this.spawnedInitialBurst = true;
            spawnSmokeVolume(serverLevel, radius, this.burstParticleCount, 0.045D);
        }

        // 2. Emissão contínua em 3D para manter a cortina fechada enquanto durar
        spawnSmokeVolume(serverLevel, radius, this.tickParticleCount, 0.02D);

        // 3. Aplica os efeitos nas entidades dentro do raio e da altura da fumaça
        if (this.tickCount % this.effectIntervalTicks == 0) {
            applySmokeEffects(radius);
        }
    }

    private void spawnSmokeVolume(ServerLevel serverLevel, float radius, int count, double verticalSpeed) {
        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();

        for (int i = 0; i < count; i++) {
            // Distribuição uniforme dentro de um círculo no plano XZ
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double dist = Math.sqrt(this.random.nextDouble()) * radius;
            double px = cx + Math.cos(angle) * dist;
            double pz = cz + Math.sin(angle) * dist;

            // Altura variando do chão até o topo da nuvem para criar volume 3D
            double py = cy + this.random.nextDouble() * this.smokeHeightBlocks;

            // Velocidade lateral bem baixa para a fumaça ficar concentrada, subindo levemente
            double vx = (this.random.nextDouble() - 0.5D) * 0.015D;
            double vy = verticalSpeed * (0.6D + this.random.nextDouble() * 0.8D);
            double vz = (this.random.nextDouble() - 0.5D) * 0.015D;

            // Partícula principal densa de fumaça que sobe
            serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    px, py, pz,
                    1,
                    vx, vy, vz,
                    0.01D
            );

            // Camada extra de fumaça maior a cada 3 partículas para adensar ainda mais o miolo
            if (i % 3 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        px, py, pz,
                        1,
                        vx * 0.5D, vy * 0.5D, vz * 0.5D,
                        0.005D
                );
            }
        }
    }

    private void applySmokeEffects(float radius) {
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;

        List<LivingEntity> targets = this.level().getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(radius, this.smokeHeightBlocks, radius)
        );

        for (LivingEntity target : targets) {
            if (!target.isAlive()) {
                continue;
            }
            if (!this.affectOwner && owner != null && target.getUUID().equals(owner.getUUID())) {
                continue;
            }

            // Cegueira que bloqueia a visão de quem está no meio da fumaça
            target.addEffect(new MobEffectInstance(
                    MobEffects.BLINDNESS,
                    this.blindnessDuration,
                    0,
                    false,
                    false,
                    true
            ));

            // Lentidão leve para dificultar a fuga dentro da fumaça (remova se quiser só cegueira)
            target.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    this.slownessDuration,
                    0,
                    false,
                    false,
                    false
            ));
        }
    }
}