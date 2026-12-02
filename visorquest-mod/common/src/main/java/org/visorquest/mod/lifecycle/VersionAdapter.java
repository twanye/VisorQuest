package org.visorquest.mod.lifecycle;

import org.visorquest.core.version.MinecraftTarget;

/**
 * Service Provider Interface implemented by each Minecraft version module
 * (1.20.1, 1.21.1, 26.2) to isolate MC API, networking, and rendering differences.
 */
public interface VersionAdapter {
    MinecraftTarget getTarget();
    String getOptionsScreenPackage();
    boolean usesCustomPacketPayload();
    boolean usesReversedDepthBuffer();
    String getRenderStageHookDescription();
    void onClientInitialize();
}
