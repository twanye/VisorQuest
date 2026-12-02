package org.visorquest.mod.lifecycle;

import org.visorquest.core.vr.OpenXRAndroidContract;
import org.visorquest.core.vr.VRInitState;
import org.visorquest.core.vr.VRInitStateMachine;
import org.visorquest.mod.openxr.QuestOpenXRAdapter;

/**
 * Version-independent bootstrapper invoked by Fabric ModInitializer / ClientModInitializer.
 */
public final class VisorQuestModInitializer {

    private final VersionAdapter versionAdapter;
    private final QuestOpenXRAdapter openXRAdapter;

    public VisorQuestModInitializer(VersionAdapter versionAdapter, OpenXRAndroidContract bridge) {
        this.versionAdapter = versionAdapter;
        this.openXRAdapter = new QuestOpenXRAdapter(bridge);
    }

    public VersionAdapter getVersionAdapter() {
        return versionAdapter;
    }

    public QuestOpenXRAdapter getOpenXRAdapter() {
        return openXRAdapter;
    }

    public VRInitState initialize(VRInitStateMachine.OpenXRCallbacks callbacks) {
        versionAdapter.onClientInitialize();
        return openXRAdapter.initializeQuestVR(callbacks);
    }
}
