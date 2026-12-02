package org.visorquest.core.vr;

/**
 * Contract for the Android native bridge (libvloader.so) used by VisorQuest
 * to pass EGL and Dalvik/Activity handles from Pojlib to Visor/AtumVR.
 */
public interface OpenXRAndroidContract {
    long getEGLDisplay();
    long getEGLContext();
    long getEGLConfig();
    long getDalvikVM();
    long getDalvikActivity();
    void setupAndroid();

    default boolean hasValidHandles() {
        return getEGLDisplay() != 0L
                && getEGLContext() != 0L
                && getEGLConfig() != 0L
                && getDalvikVM() != 0L
                && getDalvikActivity() != 0L;
    }
}
