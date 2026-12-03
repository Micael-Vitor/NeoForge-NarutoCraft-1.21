package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

// Entidade concreta da shuriken arremessável no mundo, reaproveitando a base ThrownNinjaWeaponEntity
public class ShurikenEntity extends ThrownNinjaWeaponEntity {

    // Construtor usado pelo registro do EntityType e pelo cliente ao sincronizar a entidade
    public ShurikenEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
        // Ajuste rápido do dano base da shuriken quando você for balancear
        setBaseDamage(3.0F);
    }

    // Construtor usado ao lançar a shuriken a partir de quem atirou (ex.: player)
    public ShurikenEntity(LivingEntity shooter, Level level) {
        super(ModEntities.SHURIKEN.get(), shooter, level);
        // Mantém o mesmo dano base configurado na entidade
        setBaseDamage(3.0F);
    }

    @Override
    protected Item getDefaultItem() {
        // Define qual Item representa a shuriken no ar (via ThrownItemRenderer) e no drop do chão
        return ModItens.SHURIKEN.get();
    }
}