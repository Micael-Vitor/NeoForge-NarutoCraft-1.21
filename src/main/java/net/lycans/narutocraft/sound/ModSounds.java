package net.lycans.narutocraft.sound;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, NarutoCraft.MODID);

    // =========================================================
    // BALANCEAMENTO RÁPIDO: VOLUME E PITCH DOS SONS DO PERGAMINHO
    // =========================================================
    public static final float SCROLL_OPEN_VOLUME = 0.85F;
    public static final float SCROLL_OPEN_PITCH = 1.0F;

    public static final float SCROLL_CLOSE_VOLUME = 0.85F;
    public static final float SCROLL_CLOSE_PITCH = 0.95F; // Levemente mais grave ao fechar

    public static final DeferredHolder<SoundEvent, SoundEvent> SCROLL_OPEN =
            SOUND_EVENTS.register("scroll_open",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "scroll_open")
                    ));

    public static final DeferredHolder<SoundEvent, SoundEvent> SCROLL_CLOSE =
            SOUND_EVENTS.register("scroll_close",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "scroll_close")
                    ));

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}