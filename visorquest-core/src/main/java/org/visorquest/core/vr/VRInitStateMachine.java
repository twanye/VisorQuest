package org.visorquest.core.vr;

/**
 * Deterministic state machine for VisorQuest's Android VR initialization flow.
 * Ensures native EGL/Dalvik handles, OpenXR Android loader, graphics binding,
 * and Pojlib gameReady signaling occur in strict order.
 */
public final class VRInitStateMachine {

    public interface OpenXRCallbacks {
        void initializeAndroidLoader(long dalvikVm, long dalvikActivity) throws Exception;
        void createAndroidInstance(long dalvikVm, long dalvikActivity) throws Exception;
        void bindOpenGLESGraphics(long eglDisplay, long eglConfig, long eglContext) throws Exception;
        void initializeVisorSession() throws Exception;
    }

    private VRInitState state = VRInitState.UNINITIALIZED;
    private Throwable lastError;

    public VRInitState getState() {
        return state;
    }

    public Throwable getLastError() {
        return lastError;
    }

    public void execute(OpenXRAndroidContract bridge, OpenXRCallbacks callbacks) {
        if (bridge == null || callbacks == null) {
            fail(new IllegalArgumentException("Bridge and callbacks must not be null"));
            return;
        }
        try {
            if (!bridge.hasValidHandles()) {
                throw new IllegalStateException("Invalid EGL or Dalvik handles from native VLoader bridge");
            }
            long vm = bridge.getDalvikVM();
            long activity = bridge.getDalvikActivity();
            long display = bridge.getEGLDisplay();
            long config = bridge.getEGLConfig();
            long context = bridge.getEGLContext();
            state = VRInitState.ANDROID_HANDLES_ACQUIRED;

            callbacks.initializeAndroidLoader(vm, activity);
            state = VRInitState.OPENXR_LOADER_INITIALIZED;

            callbacks.createAndroidInstance(vm, activity);
            state = VRInitState.OPENXR_INSTANCE_CREATED;

            callbacks.bindOpenGLESGraphics(display, config, context);
            state = VRInitState.OPENXR_GRAPHICS_BOUND;

            callbacks.initializeVisorSession();
            state = VRInitState.VISOR_SESSION_READY;

            bridge.setupAndroid();
            state = VRInitState.GAME_READY_SIGNALED;
        } catch (Throwable t) {
            fail(t);
        }
    }

    private void fail(Throwable t) {
        this.lastError = t;
        this.state = VRInitState.FAILED;
    }
}
