package net.lycans.narutocraft.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class ModThrownNinjaWeaponEntity extends ThrowableItemProjectile {

    // Dano base fácil de ajustar depois no balanceamento
    private float baseDamage = 4.0F;

    // Controla se já dropou o item para evitar duplicar drop em múltiplas colisões no mesmo tick
    private boolean hasDroppedItem = false;

    protected ModThrownNinjaWeaponEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    protected ModThrownNinjaWeaponEntity(EntityType<? extends ThrowableItemProjectile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter, level);
    }

    @Override
    protected abstract Item getDefaultItem();

    protected void setBaseDamage(float damage) {
        this.baseDamage = damage;
    }

    // Helper centralizado para dropar o item no mundo e destruir o projétil com segurança
    protected void dropWeaponAndDiscard(Vec3 dropPos) {
        if (this.level().isClientSide || this.hasDroppedItem) {
            return;
        }
        this.hasDroppedItem = true;

        // Usa o ItemStack configurado no projétil (ou o item padrão se estiver vazio)
        ItemStack stackToDrop = this.getItem().isEmpty()
                ? new ItemStack(this.getDefaultItem())
                : this.getItem().copyWithCount(1);

        // Garante que o item dropado mantenha durabilidade intacta (se quiser que perca durabilidade ao cair, ajuste aqui)
        if (stackToDrop.isDamageableItem()) {
            stackToDrop.setDamageValue(0);
        }

        ItemEntity itemEntity = new ItemEntity(
                this.level(),
                dropPos.x,
                dropPos.y,
                dropPos.z,
                stackToDrop
        );
        // Pequeno atraso padrão antes de poder pegar do chão, igual a itens normais
        itemEntity.setDefaultPickUpDelay();

        this.level().addFreshEntity(itemEntity);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        if (!this.level().isClientSide) {
            result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), this.baseDamage);
            // Dropa o item no local do impacto e remove a entidade projétil
            this.dropWeaponAndDiscard(result.getEntity().position().add(0.0, 0.2, 0.0));
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);

        if (!this.level().isClientSide) {
            // Dropa um pouco acima do ponto exato do bloco para não nascer dentro de paredes/chão
            Vec3 hitLocation = result.getLocation();
            this.dropWeaponAndDiscard(hitLocation.add(0.0, 0.15, 0.0));
        }
    }

}