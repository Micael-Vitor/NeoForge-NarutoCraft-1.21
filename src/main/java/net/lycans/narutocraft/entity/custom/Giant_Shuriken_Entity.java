package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

// Entidade concreta da shuriken gigante herdando a base ThrownNinjaWeaponEntity
public class Giant_Shuriken_Entity extends ThrownNinjaWeaponEntity {

    public Giant_Shuriken_Entity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
        // Ajuste rápido do dano base da shuriken gigante quando for balancear
        setBaseDamage(8.0F);
    }

    public Giant_Shuriken_Entity(LivingEntity shooter, Level level) {
        super(ModEntities.GIANT_SHURIKEN.get(), shooter, level);
        setBaseDamage(8.0F);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItens.GIANT_SHURIKEN.get();
    }
}