package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.UUID;

// Papel Bomba posicionado no chão com contagem regressiva visível antes da explosão
public class PaperBombEntity extends Entity {

    // Variáveis centralizadas para facilitar o balanceamento depois
    private int fuseTicks = 60;             // 3 segundos (20 ticks = 1 segundo)
    private float explosionRadius = 3.0F;
    private boolean causesFire = false;
    private boolean dropBlocks = false;     // false = explode blocos sem soltar itens no chão

    @Nullable
    private UUID ownerUUID;

    public PaperBombEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
    }

    public PaperBombEntity(Level level, double x, double y, double z, @Nullable LivingEntity owner) {
        this(ModEntities.PAPER_BOMB.get(), level);
        this.setPos(x, y, z);
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
        }
        this.setCustomNameVisible(true);
        updateCountdownText();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        // Nenhum dado extra necessário além do CustomName nativo da Entity
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            this.fuseTicks--;

            // Atualiza o texto flutuante acima do papel (ex: "3.0s", "2.9s"...)
            updateCountdownText();

            // Som de "tique" a cada 0.5s (10 ticks) e mais rápido no último segundo
            if (this.fuseTicks > 0 && (this.fuseTicks % 10 == 0 || (this.fuseTicks < 20 && this.fuseTicks % 4 == 0))) {
                float pitch = this.fuseTicks < 20 ? 1.8F : 1.2F;
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 0.8F, pitch);
            }

            // Faísca saindo do selo enquanto queima
            if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        this.getX(), this.getY() + 0.08D, this.getZ(),
                        1, 0.05D, 0.02D, 0.05D, 0.005D);
            }

            if (this.fuseTicks <= 0) {
                detonate();
            }
        }
    }

    private void updateCountdownText() {
        double secondsLeft = Math.max(0.0D, this.fuseTicks / 20.0D);
        String formatted = String.format("%.1fs", secondsLeft);

        // Muda a cor conforme chega perto de zerar (amarelo -> vermelho)
        int color = this.fuseTicks <= 20 ? 0xFF3333 : 0xFFCC00;
        this.setCustomName(Component.literal(formatted).withStyle(style -> style.withColor(color).withBold(true)));
    }



    private void detonate() {
        // Variáveis centralizadas para facilitar o balanceamento depois
        int fuseTicks = 60;              // 3 segundos (20 ticks = 1 segundo)
        float explosionRadius = 4.5F;
        boolean causesFire = false;
        boolean dropBlocks = false;      // false = não dropa itens dos blocos explodidos
        double dropCleanupPadding = 2.5D; // Margem extra do raio para varrer os drops recém-criados

        if (this.level().isClientSide || this.isRemoved()) {
            return;
        }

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

        if (!this.dropBlocks) {
            double radius = this.explosionRadius + dropCleanupPadding;
            AABB area = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);

            for (ItemEntity itemEntity : this.level().getEntitiesOfClass(ItemEntity.class, area)) {
                // Descarta apenas os itens recém-dropados pela explosão sem apagar itens antigos do chão
                if (itemEntity.tickCount <= 1) {
                    itemEntity.discard();
                }
            }
        }

        this.discard();
    }

    // Permite desarmar ou detonar antecipadamente se alguém bater no papel (opcional)
    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && !this.isRemoved()) {
            // Se tomar dano de fogo/explosão, explode na hora; se bater com a mão/arma, desarma
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
                detonate();
            } else {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.7F, 1.3F);
                this.discard();
            }
            return true;
        }
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Fuse")) {
            this.fuseTicks = tag.getInt("Fuse");
        }
        if (tag.hasUUID("Owner")) {
            this.ownerUUID = tag.getUUID("Owner");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuse", this.fuseTicks);
        if (this.ownerUUID != null) {
            tag.putUUID("Owner", this.ownerUUID);
        }
    }
}