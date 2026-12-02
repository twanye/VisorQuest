package org.visorquest.mod.bridge;

import org.visorquest.core.vr.OpenXRAndroidContract;

/**
 * JVM-side JNI bridge to libvloader_visorquest.so inside the launched Minecraft process.
 * Replaces Vivecraft's org.vivecraft.util.VLoader for VisorQuest.
 */
public final class VisorQuestNativeBridge implements OpenXRAndroidContract {

    private static volatile boolean loaded = false;

    public static synchronized boolean tryLoad() {
        if (loaded) return true;
        try {
            System.loadLibrary("vloader_visorquest");
            loaded = true;
            return true;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    public static native long nativeGetEGLDisplay();
    public static native long nativeGetEGLContext();
    public static native long nativeGetEGLConfig();
    public static native long nativeGetDalvikVM();
    public static native long nativeGetDalvikActivity();
    public static native void nativeSetupAndroid();

    @Override
    public long getEGLDisplay() {
        return nativeGetEGLDisplay();
    }

    @Override
    public long getEGLContext() {
        return nativeGetEGLContext();
    }

    @Override
    public long getEGLConfig() {
        return nativeGetEGLConfig();
    }

    @Override
    public long getDalvikVM() {
        return nativeGetDalvikVM();
    }

    @Override
    public long getDalvikActivity() {
        return nativeGetDalvikActivity();
    }

    @Override
    public void setupAndroid() {
        nativeSetupAndroid();
    }
}
