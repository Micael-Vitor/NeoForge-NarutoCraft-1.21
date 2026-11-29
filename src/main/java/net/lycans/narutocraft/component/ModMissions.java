package net.lycans.narutocraft.component;

import net.lycans.narutocraft.item.ModItens;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.lycans.narutocraft.component.MissionsData;

import java.util.function.ToIntFunction;

// Catálogo central de missões. Para criar uma missão nova no futuro,
// adiciona apenas uma nova entrada aqui em cima com o respetivo objetivo.
public enum ModMissions {
    OBTER_5_KUNAIS(
            "obter_5_kunais",
            "Obter 5 Kunais",
            5,
            player -> countItem(player, ModItens.KUNAI.get())
    ),
    OBTER_3_SHURIKENS(
            "obter_3_shurikens",
            "Obter 3 Shurikens",
            3,
            player -> countItem(player, ModItens.SHURIKEN.get())
    );

    private final String id;
    private final String displayName;
    private final int target;
    private final ToIntFunction<Player> progressCounter;

    ModMissions(String id, String displayName, int target, ToIntFunction<Player> progressCounter) {
        this.id = id;
        this.displayName = displayName;
        this.target = target;
        this.progressCounter = progressCounter;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int target() {
        return target;
    }

    // Calcula o progresso atual do jogador para esta missão específica
    public int calculateProgress(Player player) {
        return progressCounter.applyAsInt(player);
    }

    // Cria um MissionData inicial pronto a ser gravado num pergaminho
    public MissionsData createInitialData() {
        return new MissionsData(this.id, this.displayName, 0, this.target, false);
    }

    // Procura uma missão pelo ID guardado no Data Component (com fallback seguro)
    public static ModMissions byId(String id) {
        for (ModMissions mission : values()) {
            if (mission.id.equalsIgnoreCase(id)) {
                return mission;
            }
        }
        return OBTER_5_KUNAIS;
    }

    // Função auxiliar reutilizável para contar qualquer item no inventário do jogador
    private static int countItem(Player player, Item targetItem) {
        int total = 0;
        for (ItemStack invStack : player.getInventory().items) {
            if (invStack.is(targetItem)) {
                total += invStack.getCount();
            }
        }
        return total;
    }
}