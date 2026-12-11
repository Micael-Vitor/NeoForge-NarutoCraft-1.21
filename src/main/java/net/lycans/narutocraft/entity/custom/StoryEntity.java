package net.lycans.narutocraft.entity.custom;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Locale;
import java.util.Map;

/**
 * Entidade genérica de história para múltiplos personagens (Naruto, Kakashi, Guy, etc.),
 * diferenciados por um ID de história ("naruto", "kakashi", "guy"...).
 */
public class StoryEntity extends PathfinderMob {

    public static final String DEFAULT_STORY_ID = "naruto";
    private static final String NBT_STORY_ID = "StoryId";

    private static final EntityDataAccessor<String> DATA_STORY_ID =
            SynchedEntityData.defineId(StoryEntity.class, EntityDataSerializers.STRING);

    // =========================================================================
    // CONFIGURAÇÃO RÁPIDA POR ID: TEXTURAS (TROQUE AQUI QUANDO TIVER AS SKINS)
    // =========================================================================
    private static final ResourceLocation STEVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/player/wide/steve.png");

    private static final Map<String, ResourceLocation> STORY_TEXTURES = Map.of(
            "naruto", STEVE_TEXTURE,
            "kakashi", STEVE_TEXTURE,
            "guy", STEVE_TEXTURE
    );

    private static final Map<String, String> STORY_DISPLAY_NAMES = Map.of(
            "naruto", "Naruto Uzumaki",
            "kakashi", "Kakashi Hatake",
            "guy", "Might Guy"
    );

    public StoryEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STORY_ID, DEFAULT_STORY_ID);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    /**
     * Define o ID da história desta entidade (ex.: "naruto", "kakashi", "guy").
     */
    public void setStoryId(String storyId) {
        String normalized = normalizeId(storyId);
        this.entityData.set(DATA_STORY_ID, normalized);
        updateCustomNameFromId(normalized);
    }

    /**
     * Retorna o ID normalizado da história desta entidade.
     */
    public String getStoryId() {
        return normalizeId(this.entityData.get(DATA_STORY_ID));
    }

    /**
     * Helper prático para checar qual personagem esta entidade representa.
     */
    public boolean isStoryId(String expectedId) {
        return expectedId != null && getStoryId().equals(normalizeId(expectedId));
    }

    /**
     * Retorna a textura configurada para o ID atual (ou textura padrão de teste).
     */
    public ResourceLocation getStoryTexture() {
        return STORY_TEXTURES.getOrDefault(getStoryId(), STEVE_TEXTURE);
    }

    private void updateCustomNameFromId(String id) {
        String displayName = STORY_DISPLAY_NAMES.get(id);
        if (displayName != null && !displayName.isBlank()) {
            this.setCustomName(Component.literal(displayName));
            this.setCustomNameVisible(true);
        }
    }

    private static String normalizeId(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT_STORY_ID;
        }
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(NBT_STORY_ID, getStoryId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(NBT_STORY_ID)) {
            setStoryId(tag.getString(NBT_STORY_ID));
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        // A entrega/interação principal é tratada no servidor via PlayerInteractEvent.EntityInteract
        return this.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}