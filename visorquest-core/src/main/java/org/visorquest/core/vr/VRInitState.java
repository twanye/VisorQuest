package org.visorquest.core.vr;

/**
 * Lifecycle states for VisorQuest VR initialization on Meta Quest.
 */
public enum VRInitState {
    UNINITIALIZED,
    ANDROID_HANDLES_ACQUIRED,
    OPENXR_LOADER_INITIALIZED,
    OPENXR_INSTANCE_CREATED,
    OPENXR_GRAPHICS_BOUND,
    VISOR_SESSION_READY,
    GAME_READY_SIGNALED,
    FAILED
}
