package com.vattmplp.gumballoffoculusfix;

import net.minecraftforge.fml.common.Mod;

/**
 * Client compatibility shim for GumballOff and Oculus on Minecraft 1.16.5.
 */
@Mod(GumballoffOculusFix.MOD_ID)
public final class GumballoffOculusFix {
    public static final String MOD_ID = "gumballoffoculusfix";

    public GumballoffOculusFix() {
        // ClientTickEvent handling is registered by ClientSyncHandler on Dist.CLIENT only.
    }
}
