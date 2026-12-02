package org.visorquest.pojlib;

/**
 * Android-side loader hook that registers the active Android Context/Activity
 * with libvloader_visorquest.so before launching the child JVM.
 */
public final class VLoaderBridge {

    private static volatile boolean libraryLoaded = false;

    private VLoaderBridge() {}

    public static synchronized void ensureLoaded() {
        if (!libraryLoaded) {
            System.loadLibrary("vloader_visorquest");
            libraryLoaded = true;
        }
    }

    public static native void setAndroidInitInfo(Object androidContext);
}
