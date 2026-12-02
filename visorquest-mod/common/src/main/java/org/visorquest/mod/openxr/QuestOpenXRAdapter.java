package org.visorquest.mod.openxr;

import org.visorquest.core.vr.AndroidOpenXRConfig;
import org.visorquest.core.vr.OpenXRAndroidContract;
import org.visorquest.core.vr.VRInitState;
import org.visorquest.core.vr.VRInitStateMachine;

import java.util.List;

/**
 * Coordinates Visor/AtumVR OpenXR initialization on Meta Quest Android.
 * Bridges AtumVR's desktop-oriented XROpenGLBinding to Android's
 * XR_KHR_android_create_instance + XR_KHR_opengl_es_enable requirements.
 */
public final class QuestOpenXRAdapter {

    private final VRInitStateMachine stateMachine = new VRInitStateMachine();
    private final OpenXRAndroidContract nativeBridge;

    public QuestOpenXRAdapter(OpenXRAndroidContract nativeBridge) {
        this.nativeBridge = nativeBridge;
    }

    public VRInitState getState() {
        return stateMachine.getState();
    }

    public Throwable getLastError() {
        return stateMachine.getLastError();
    }

    public List<String> getRequiredOpenXRExtensions() {
        return AndroidOpenXRConfig.getRequiredExtensions();
    }

    public List<String> getOptionalQuestExtensions() {
        return AndroidOpenXRConfig.getOptionalQuestExtensions();
    }

    public VRInitState initializeQuestVR(VRInitStateMachine.OpenXRCallbacks callbacks) {
        stateMachine.execute(nativeBridge, callbacks);
        return stateMachine.getState();
    }
}
