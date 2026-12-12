package com.vattmplp.gumballoffoculusfix.client;

import com.vattmplp.gumballoffoculusfix.GumballoffOculusFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonRenderer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.api.distmarker.Dist;

/**
 * Keeps Minecraft's ItemInHandRenderer reference aligned with GameRenderer's
 * reference after GumballOff installs its FirstPersonRendererHook.
 */
@Mod.EventBusSubscriber(
        modid = GumballoffOculusFix.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ClientSyncHandler {
    private static final String MINECRAFT_ITEM_IN_HAND_RENDERER_SRG = "field_175620_Y";

    private ClientSyncHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.gameRenderer == null) {
            return;
        }

        FirstPersonRenderer activeRenderer = minecraft.gameRenderer.itemInHandRenderer;
        if (activeRenderer == null || minecraft.getItemInHandRenderer() == activeRenderer) {
            return;
        }

        // Minecraft.itemInHandRenderer is private final in 1.16.5, so direct Java
        // assignment is not legal. The SRG name is remapped by Forge's helper in
        // development and runtime environments.
        ObfuscationReflectionHelper.setPrivateValue(
                Minecraft.class,
                minecraft,
                activeRenderer,
                MINECRAFT_ITEM_IN_HAND_RENDERER_SRG
        );
    }
}
