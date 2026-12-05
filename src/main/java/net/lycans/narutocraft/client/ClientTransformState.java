package net.lycans.narutocraft.client;

public class ClientTransformState {

    // =========================================================
    // BALANCEAMENTO RÁPIDO DO CARREGAMENTO
    // =========================================================
    // 0.05F por tick = 20 ticks (1 segundo) para encher cada transformação
    private static final float CHARGE_SPEED_PER_TICK = 0.05F;

    private static int currentStage = 0;     // 0 = forma base, 1 = 1ª transformação, etc.
    private static int maxStages = 3;        // Quantidade máxima de transformações desbloqueadas
    private static float chargeProgress = 0.0F;

    public static void tickCharging(boolean isHoldingTransformKey) {
        if (currentStage >= maxStages) {
            chargeProgress = 0.0F;
            return;
        }

        if (isHoldingTransformKey) {
            chargeProgress += CHARGE_SPEED_PER_TICK;

            if (chargeProgress >= 1.0F) {
                currentStage++;
                onStageChanged(currentStage);
                chargeProgress = 0.0F;
            }
        } else {
            chargeProgress = 0.0F;
        }
    }

    public static void regressStage() {
        chargeProgress = 0.0F;
        if (currentStage > 0) {
            currentStage--;
            onStageChanged(currentStage);
        }
    }

    private static void onStageChanged(int newStage) {
        // AQUI você envia o pacote para o servidor aplicar/remover a transformação `newStage`
        // Exemplo: PacketDistributor.sendToServer(new TransformStagePacket(newStage));
    }

    public static void resetTransformations() {
        currentStage = 0;
        chargeProgress = 0.0F;
    }

    public static int getCurrentStage() {
        return currentStage;
    }

    public static void setCurrentStage(int stage) {
        currentStage = Math.max(0, Math.min(maxStages, stage));
    }

    public static int getMaxStages() {
        return maxStages;
    }

    public static void setMaxStages(int max) {
        maxStages = Math.max(0, max);
        if (currentStage > maxStages) {
            currentStage = maxStages;
        }
    }

    public static float getChargeProgress() {
        return chargeProgress;
    }
}