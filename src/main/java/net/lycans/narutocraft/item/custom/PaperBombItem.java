package net.lycans.narutocraft.item.custom;

import net.lycans.narutocraft.entity.custom.PaperBombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// Item que posiciona o Papel Bomba no chão/superfície ao clicar com o botão direito
public class PaperBombItem extends Item {

    private int placeCooldownTicks = 10;

    public PaperBombItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (!level.isClientSide) {
            Vec3 clickPos = context.getClickLocation();
            Direction face = context.getClickedFace();

            // Pequeno deslocamento para fora da face clicada para não afundar na textura do bloco
            double spawnX = clickPos.x + face.getStepX() * 0.02D;
            double spawnY = clickPos.y + face.getStepY() * 0.02D;
            double spawnZ = clickPos.z + face.getStepZ() * 0.02D;

            PaperBombEntity paperBomb = new PaperBombEntity(level, spawnX, spawnY, spawnZ, player);
            if (player != null) {
                paperBomb.setYRot(player.getYRot());
                player.getCooldowns().addCooldown(this, this.placeCooldownTicks);
            }

            level.addFreshEntity(paperBomb);
            level.playSound(null, BlockPos.containing(spawnX, spawnY, spawnZ),
                    SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 0.9F);

            if (player == null || !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}