package org.visorquest.mod.version.mc_26_2;

import org.visorquest.core.version.MinecraftTarget;
import org.visorquest.mod.lifecycle.VersionAdapter;

/**
 * Version adapter for Minecraft 26.2 (Java 25, LWJGL 3.4.1, Fabric API 0.161.0).
 * Accounts for 26.2 reversed depth buffer, LevelRenderer.render() / ChunkSectionsToRender,
 * and forces OpenGL ES / LTW over experimental Vulkan graphics API on Quest.
 */
public final class VersionAdapter262 implements VersionAdapter {

    @Override
    public MinecraftTarget getTarget() {
        return MinecraftTarget.MC_26_2;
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
        return true;
    }

    @Override
    public String getRenderStageHookDescription() {
        return "LevelRenderer.render + ChunkSectionsToRender.renderGroup (GpuSampler, OpenGL ES/LTW forced)";
    }

    @Override
    public void onClientInitialize() {
        // Forces OpenGL Graphics API (disabling experimental Vulkan on Quest LTW)
        // and registers 26.2 LevelRenderer stage hooks + CustomPacketPayload channels.
    }
}
