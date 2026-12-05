package net.lycans.narutocraft.event;

import net.lycans.narutocraft.client.ClientTransformState;
import net.lycans.narutocraft.client.ModKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "narutocraft", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientForgeEvents {

    private static boolean wasTransformKeyDown = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            wasTransformKeyDown = false;
            ClientTransformState.tickCharging(false);
            return;
        }

        boolean isTransformKeyDown = ModKeyBindings.TRANSFORM_KEY.isDown();
        boolean justPressed = isTransformKeyDown && !wasTransformKeyDown;
        wasTransformKeyDown = isTransformKeyDown;

        if (Screen.hasAltDown()) {
            // Para de carregar avanço enquanto segura ALT
            ClientTransformState.tickCharging(false);

            // ALT + tecla de transformar (G): regride 1 estágio por pressionamento
            if (justPressed) {
                ClientTransformState.regressStage();
            }
            return;
        }

        ClientTransformState.tickCharging(isTransformKeyDown);
    }
}