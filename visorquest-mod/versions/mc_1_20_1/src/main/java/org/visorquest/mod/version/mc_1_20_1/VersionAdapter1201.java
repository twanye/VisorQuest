package org.visorquest.mod.version.mc_1_20_1;

import org.visorquest.core.version.MinecraftTarget;
import org.visorquest.mod.lifecycle.VersionAdapter;

/**
 * Version adapter for Minecraft 1.20.1 (Java 17, LWJGL 3.3.1, Fabric API 0.92.3).
 */
public final class VersionAdapter1201 implements VersionAdapter {

    @Override
    public MinecraftTarget getTarget() {
        return MinecraftTarget.MC_1_20_1;
    }

    @Override
    public String getOptionsScreenPackage() {
        return "net.minecraft.client.gui.screens.OptionsScreen";
    }

    @Override
    public boolean usesCustomPacketPayload() {
        return false;
    }

    @Override
    public boolean usesReversedDepthBuffer() {
        return false;
    }

    @Override
    public String getRenderStageHookDescription() {
        return "Fabric WorldRenderEvents + GameRendererProjectionMixin (OpenGL 4.x via LTW)";
    }

    @Override
    public void onClientInitialize() {
        // Registers pre-1.20.5 FriendlyByteBuf client networking & WorldRenderEvents hooks
    }
}
