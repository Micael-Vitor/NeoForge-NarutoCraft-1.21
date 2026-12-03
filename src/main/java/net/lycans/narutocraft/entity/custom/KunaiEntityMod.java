package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;


public class KunaiEntityMod extends ModThrownNinjaWeaponEntity {

    public KunaiEntityMod(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
        // Ajuste o dano base da kunai por aqui quando quiser balancear
        setBaseDamage(4.0F);
    }

    public KunaiEntityMod(LivingEntity shooter, Level level) {
        super(ModEntities.KUNAI.get(), shooter, level);
        setBaseDamage(4.0F);
    }

    @Override
    protected Item getDefaultItem() {
        // Troque para o nome exato do item da kunai no seu ModItems
        return ModItens.KUNAI.get();
    }
}