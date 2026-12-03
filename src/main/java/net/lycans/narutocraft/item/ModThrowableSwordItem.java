package net.lycans.narutocraft.item;

import net.lycans.narutocraft.entity.custom.KunaiEntityMod;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

// Estende SwordItem para manter o ataque corpo a corpo normal e adicionar arremesso no botão direito
public class ModThrowableSwordItem extends SwordItem {

    // Valores fáceis de ajustar depois no balanceamento
    private final float throwVelocity;
    private final int cooldownTicks;

    public ModThrowableSwordItem(Tier tier, Properties properties, float throwVelocity, int cooldownTicks) {
        super(tier, properties);
        this.throwVelocity = throwVelocity;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Som do arremesso
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                0.7F,
                1.1F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
        );

        // Cooldown curto no botão direito para evitar gastar tudo de uma vez sem querer
        player.getCooldowns().addCooldown(this, this.cooldownTicks);

        // Cria e lança a entidade apenas no servidor
        if (!level.isClientSide) {
            KunaiEntityMod kunai = new KunaiEntityMod(player, level);
            kunai.setItem(stack.copyWithCount(1));
            kunai.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, this.throwVelocity, 1.0F);
            level.addFreshEntity(kunai);
        }

        player.awardStat(Stats.ITEM_USED.get(this));

        // Consome 1 kunai fora do criativo (remova este bloco se quiser arremesso infinito ou durabilidade)
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}