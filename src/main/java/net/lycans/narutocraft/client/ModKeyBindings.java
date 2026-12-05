package net.lycans.narutocraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {

    public static final String KEY_CATEGORY = "key.categories.narutocraft";
    public static final String KEY_TRANSFORM = "key.narutocraft.transform";

    // Tecla padrão: G (pode alterar no menu de Controles do Minecraft)
    public static final KeyMapping TRANSFORM_KEY = new KeyMapping(
            KEY_TRANSFORM,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            KEY_CATEGORY
    );
}