package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.story.StoryManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;

import java.util.Locale;

/**
 * Boneco de treinamento para missões e testes de dano:
 * - Não morre e não quebra com golpes comuns, jutsus ou projéteis.
 * - Mostra o dano recebido a cada golpe causado pelo jogador.
 * - Só quebra/remove quando atingido por um jogador segurando uma picareta.
 */
public class TrainingDummyEntity extends PathfinderMob {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: COMPORTAMENTO DO BONECO
    // =========================================================
    private static final double DUMMY_MAX_HEALTH = 1_000_000.0D;
    private static final boolean SHOW_DAMAGE_IN_ACTION_BAR = true;

    public TrainingDummyEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, DUMMY_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
        // Boneco fixo: não é empurrado por entidades
    }

    @Override
    public void knockback(double strength, double x, double z) {
        // Sem recuo ao apanhar
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) {
            return false;
        }

        if (amount <= 0.0F) {
            return false;
        }

        // Ignora dano ambiental que não venha de ataque/fonte válida
        if (source.getEntity() instanceof ServerPlayer player) {
            ItemStack mainHand = player.getMainHandItem();
            boolean holdingPickaxe = !mainHand.isEmpty()
                    && (mainHand.getItem() instanceof PickaxeItem || mainHand.is(ItemTags.PICKAXES));

            // Se bater com picareta, quebra o boneco e remove da partida
            if (holdingPickaxe) {
                this.playSound(SoundEvents.WOOD_BREAK, 1.0F, 0.9F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            new net.minecraft.core.particles.BlockParticleOption(
                                    net.minecraft.core.particles.ParticleTypes.BLOCK,
                                    net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()
                            ),
                            this.getX(),
                            this.getY() + 1.0D,
                            this.getZ(),
                            18,
                            0.25D,
                            0.45D,
                            0.25D,
                            0.05D
                    );
                }
                player.displayClientMessage(
                        Component.literal("Boneco de treinamento removido com picareta.").withStyle(ChatFormatting.GRAY),
                        true
                );
                this.discard();
                return true;
            }

            // Golpe normal/jutsu: registra o hit no StoryManager e mostra o dano recebido
            StoryManager.onTrainingDummyHit(player, this, amount);
            sendDamageFeedback(player, amount);
            this.playSound(SoundEvents.WOOD_HIT, 0.9F, 1.1F);
            this.setHealth(this.getMaxHealth());
            return true;
        }

        // Qualquer outra fonte de dano (queda, fogo, mobs, etc.) não quebra nem mata
        this.setHealth(this.getMaxHealth());
        return false;
    }

    private void sendDamageFeedback(ServerPlayer player, float amount) {
        String formattedDamage = Math.abs(amount - Math.rint(amount)) < 0.01F
                ? Long.toString(Math.round(amount))
                : String.format(Locale.US, "%.1f", amount);

        Component msg = Component.literal("Dano no boneco: -" + formattedDamage)
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD);

        player.displayClientMessage(msg, SHOW_DAMAGE_IN_ACTION_BAR);
    }

    @Override
    public void die(DamageSource damageSource) {
        // Impede morte padrão; se precisar remover, usa discard() apenas com picareta
        if (!this.isRemoved()) {
            this.setHealth(this.getMaxHealth());
        }
    }
}