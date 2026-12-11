package net.lycans.narutocraft.entity.enemies;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Entidade hostil genérica do mod para inimigos (ex.: Mizuki, Zabuza, Haku...).
 *
 * Onde ela entra:
 * 1. Registrada no ModEntities como EntityType<HostileEnemyEntity>.
 * 2. Tem os atributos base criados via HostileEnemyEntity.createAttributes() no evento de atributos.
 * 3. Recebe um Renderer no ModClientEvents (ex.: HumanoidMobRenderer).
 * 4. Busca a ficha correspondente em ModEnemiesEntity para definir nome, vida, dano, defesa, ninjutsu e velocidade.
 */
public class HostileEnemyEntity extends Monster {

    // ID padrão caso a entidade nasça sem um tipo específico definido
    public static final String DEFAULT_ENEMY_ID = "mizuki";

    // Chave usada para salvar o ID do inimigo no NBT do mundo (ao descarregar/recarregar chunk)
    private static final String NBT_ENEMY_ID = "EnemyTypeId";

    // Dado sincronizado entre servidor e cliente para que ambos saibam qual inimigo essa entidade é
    private static final EntityDataAccessor<String> DATA_ENEMY_ID =
            SynchedEntityData.defineId(HostileEnemyEntity.class, EntityDataSerializers.STRING);

    // Guarda o valor de "ninjusto" vindo da ModEnemiesEntity (para usar em jutsus/habilidades futuras)
    private double ninjustoPower;

    public HostileEnemyEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        // Aplica a configuração inicial já na construção da instância
        applyEnemyConfig(DEFAULT_ENEMY_ID, true);
    }

    /**
     * Define os atributos padrão que o EntityType terá no registro do mod.
     * Os valores reais de cada inimigo serão sobrescritos em applyEnemyConfig(...) a partir de ModEnemiesEntity.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ATTACK_DAMAGE, 12.5D)
                .add(Attributes.ARMOR, 20.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ENEMY_ID, DEFAULT_ENEMY_ID);
    }

    /**
     * Inteligência artificial (IA) básica do inimigo hostil:
     * - Boiar na água
     * - Perseguir e atacar corpo a corpo
     * - Andar aleatoriamente, olhar para jogadores e revidar quando atingido
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * Chamado quando o mob nasce no mundo (comando, ovo, geração, etc.).
     * Garante que os stats da ficha ModEnemiesEntity estejam aplicados e a vida cheia.
     */
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        applyEnemyConfig(getEnemyTypeId(), true);
        return data;
    }

    /**
     * Define qual inimigo da sua ModEnemiesEntity esta entidade representa (ex.: "mizuki").
     * Chame este método ao invocar o mob por código ou comando.
     */
    public void setEnemyType(String enemyId) {
        String normalized = normalizeId(enemyId);
        this.entityData.set(DATA_ENEMY_ID, normalized);
        applyEnemyConfig(normalized, true);
    }

    /**
     * Retorna o ID normalizado do inimigo (ex.: "mizuki").
     */
    public String getEnemyTypeId() {
        return normalizeId(this.entityData.get(DATA_ENEMY_ID));
    }

    /**
     * Facilita checar se este mob é um inimigo específico (ex.: enemy.isEnemyType("mizuki")).
     */
    public boolean isEnemyType(String expectedId) {
        return expectedId != null && getEnemyTypeId().equals(normalizeId(expectedId));
    }

    /**
     * Retorna o atributo "ninjusto" configurado na ModEnemiesEntity.
     */
    public double getNinjustoPower() {
        return this.ninjustoPower;
    }

    /**
     * Lê a ficha em ModEnemiesEntity e aplica nome, vida, dano, defesa, ninjutsu e velocidade.
     *
     * @param id           ID do inimigo cadastrado em ModEnemiesEntity
     * @param refillHealth true ao nascer/trocar tipo; false ao carregar save para não curar mob ferido
     */
    private void applyEnemyConfig(String id, boolean refillHealth) {
        ModEnemiesEntity config = ModEnemiesEntity.get(id);
        if (config == null) {
            return;
        }

        // Nome exibido acima do inimigo
        this.setCustomName(Component.literal(config.getName()));
        this.setCustomNameVisible(true);

        // Salva o poder de ninjutsu da ficha
        this.ninjustoPower = config.getNinjusto();

        // Aplica vida máxima (e enche a vida atual se refillHealth == true)
        setAttributeBase(Attributes.MAX_HEALTH, config.getLife());
        if (refillHealth) {
            this.setHealth((float) config.getLife());
        }

        // Aplica dano corpo a corpo, defesa (armadura) e velocidade de movimento
        setAttributeBase(Attributes.ATTACK_DAMAGE, config.getDamage());
        setAttributeBase(Attributes.ARMOR, config.getDefense());
        setAttributeBase(Attributes.MOVEMENT_SPEED, config.getSpeed());
    }

    private void setAttributeBase(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    private static String normalizeId(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT_ENEMY_ID;
        }
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    // Salva o tipo do inimigo no NBT ao salvar a entidade
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(NBT_ENEMY_ID, getEnemyTypeId());
    }

    // Restaura o tipo do inimigo e reaplica os stats da ModEnemiesEntity ao carregar do disco
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(NBT_ENEMY_ID)) {
            String loadedId = normalizeId(tag.getString(NBT_ENEMY_ID));
            this.entityData.set(DATA_ENEMY_ID, loadedId);
            applyEnemyConfig(loadedId, false);
        }
    }
}