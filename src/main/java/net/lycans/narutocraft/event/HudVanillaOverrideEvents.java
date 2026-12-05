package net.lycans.narutocraft.event;

import net.lycans.narutocraft.NarutoCraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class HudVanillaOverrideEvents {

    @SubscribeEvent
    public static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        // Esconde os corações padrão do Minecraft (evita a pilha gigante na tela)
        if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            event.setCanceled(true);
        }

        // Opcional: descomente a linha abaixo se quiser descer/esconder também a armadura
        // que fica flutuando acima de onde estavam os corações
         if (event.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)) {
             event.setCanceled(true);
         }
    }
}