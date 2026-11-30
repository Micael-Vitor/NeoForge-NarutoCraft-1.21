package net.lycans.narutocraft.network;

import net.lycans.narutocraft.stats.PlayerStats;

// Guarda no lado do cliente os últimos status recebidos do servidor.
// Futuramente a HUD e a tela de status vão ler direto daqui.
public class ClientStatsData {
    private static PlayerStats playerStats = PlayerStats.DEFAULT;

    public static void set(PlayerStats stats) {
        playerStats = stats;
    }

    public static PlayerStats get() {
        return playerStats;
    }
}