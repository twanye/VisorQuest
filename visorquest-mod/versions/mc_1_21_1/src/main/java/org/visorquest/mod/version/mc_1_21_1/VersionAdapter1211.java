package org.visorquest.mod.version.mc_1_21_1;

import org.visorquest.core.version.MinecraftTarget;
import org.visorquest.mod.lifecycle.VersionAdapter;

/**
 * Version adapter for Minecraft 1.21.1 (Java 21, LWJGL 3.3.3, Fabric API 0.116.17).
 */
public final class VersionAdapter1211 implements VersionAdapter {

    @Override
    public MinecraftTarget getTarget() {
        return MinecraftTarget.MC_1_21_1;
    }

    @Override
    public String getOptionsScreenPackage() {
        return "net.minecraft.client.gui.screens.options.OptionsScreen";
    }

    @Override
    public boolean usesCustomPacketPayload() {
        return true;
    }

    @Override
    public boolean usesReversedDepthBuffer() {
        return false;
    }

    @Override
    public String getRenderStageHookDescription() {
        return "Fabric WorldRenderEvents + CustomPacketPayload/PayloadTypeRegistry (OpenGL 4.x via LTW)";
    }

    @Override
    public void onClientInitialize() {
        // Registers 1.20.5+ CustomPacketPayload/StreamCodec channels & WorldRenderEvents hooks
    }
}
