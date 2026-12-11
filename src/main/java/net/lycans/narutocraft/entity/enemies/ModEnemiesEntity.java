package net.lycans.narutocraft.entity.enemies;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * =========================================================================
 * CATÁLOGO / FICHA DE INIMIGOS DO MOD (MOD ENEMIES ENTITY)
 * =========================================================================
 * Como funciona:
 * - Cada instância desta classe guarda os atributos base de um inimigo:
 *   nome exibido, vida, dano corpo a corpo, defesa, poder de ninjutsu e velocidade.
 * - O mapa REGISTRY associa um ID em minúsculo (ex.: "mizuki", "zabuza", "haku")
 *   à ficha correspondente.
 * - Quando um HostileEnemyEntity nasce ou muda de tipo, ele chama
 *   ModEnemiesEntity.get(id) e aplica esses valores na entidade do mundo.
 * - Assim você cria dezenas de inimigos no mesmo padrão sem criar uma classe
 *   de entidade do Minecraft para cada mob.
 */
public class ModEnemiesEntity {

    // Atributos base do inimigo
    private String name;      // Nome que aparece acima do inimigo no mundo
    private int life;         // Vida máxima do inimigo
    private double damage;    // Dano base de ataque corpo a corpo
    private double defense;   // Defesa base (aplicada em ARMOR na HostileEnemyEntity)
    private double ninjusto;  // Poder de ninjutsu (pronto para usar em jutsus/habilidades)
    private double speed;     // Velocidade base de movimentação

    /**
     * Construtor da ficha do inimigo.
     * Recebe os valores específicos de cada inimigo sem sobrescrever com valores fixos.
     */
    public ModEnemiesEntity(String name, int life, double damage, double defense, double ninjusto, double speed) {
        this.name = name;
        this.life = life;
        this.damage = damage;
        this.defense = defense;
        this.ninjusto = ninjusto;
        this.speed = speed;
    }

    // =========================================================================
    // REGISTRO CENTRAL DE INIMIGOS (ADICIONE NOVOS INIMIGOS AQUI)
    // =========================================================================
    // LinkedHashMap mantém a ordem em que os inimigos foram cadastrados
    private static final Map<String, ModEnemiesEntity> REGISTRY = new LinkedHashMap<>();

    // Bloco estático: roda automaticamente quando a classe é carregada pelo jogo
    static {
        // Exemplo atual (Mizuki do Capítulo 3):
        register("mizuki", new ModEnemiesEntity("Mizuki", 100, 12.5, 20.5, 0.0, 0.28));

        // =====================================================================
        // COMO ADICIONAR NOVOS INIMIGOS:
        // Copie a linha abaixo, troque o ID (ex.: "zabuza") e ajuste os stats:
        // register(ID, new ModEnemiesEntity(Nome, Vida, Dano, Defesa, Ninjusto, Velocidade));
        // =====================================================================
        // register("zabuza", new ModEnemiesEntity("Zabuza Momochi", 350, 28.0, 45.0, 15.0, 0.31));
        // register("haku",   new ModEnemiesEntity("Haku",           260, 22.0, 30.0, 25.0, 0.34));
    }

    /**
     * Registra uma ficha de inimigo vinculada a um ID textual (ex.: "mizuki").
     * O ID é normalizado para minúsculo e sem espaços extras para evitar erros de digitação.
     */
    public static void register(String id, ModEnemiesEntity config) {
        if (id != null && !id.isBlank() && config != null) {
            REGISTRY.put(id.trim().toLowerCase(Locale.ROOT), config);
        }
    }

    /**
     * Busca a ficha de um inimigo pelo ID.
     * Se o ID for nulo, vazio ou não existir no mapa, cai no "mizuki" como fallback seguro.
     */
    public static ModEnemiesEntity get(String id) {
        ModEnemiesEntity fallback = REGISTRY.get("mizuki");
        if (id == null || id.isBlank()) {
            return fallback;
        }
        ModEnemiesEntity found = REGISTRY.get(id.trim().toLowerCase(Locale.ROOT));
        return found != null ? found : fallback;
    }

    // =========================================================================
    // GETTERS (USADOS PELA HOSTILE ENEMY ENTITY AO APLICAR OS ATRIBUTOS)
    // =========================================================================
    public String getName() {
        return name;
    }

    public int getLife() {
        return life;
    }

    public double getDamage() {
        return damage;
    }

    public double getDefense() {
        return defense;
    }

    public double getNinjusto() {
        return ninjusto;
    }

    public double getSpeed() {
        return speed;
    }
}