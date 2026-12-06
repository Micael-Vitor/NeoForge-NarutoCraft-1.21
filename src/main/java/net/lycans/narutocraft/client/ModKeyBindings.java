package net.lycans.narutocraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = NarutoCraft.MODID, value = Dist.CLIENT)
public class ModKeyBindings {

    public static final String KEY_CATEGORY = "key.categories.narutocraft";
    public static final String KEY_TRANSFORM = "key.narutocraft.transform";
    public static final String KEY_TOGGLE_HUD = "key.narutocraft.toggle_hud";

    // Tecla padrão: G (pode alterar no menu de Controles do Minecraft)
    public static final KeyMapping TRANSFORM_KEY = new KeyMapping(
            KEY_TRANSFORM,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            KEY_CATEGORY
    );

    // Tecla padrão: V (alterna a visibilidade da HUD de status/atributos)
    public static final KeyMapping HUD_TOGGLE_KEY = new KeyMapping(
            KEY_TOGGLE_HUD,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            KEY_CATEGORY
    );

    private static boolean hudVisible = true;

    public static boolean isHudVisible() {
        return hudVisible;
    }

    public static void setHudVisible(boolean visible) {
        hudVisible = visible;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }

        while (HUD_TOGGLE_KEY.consumeClick()) {
            hudVisible = !hudVisible;
        }
    }
}