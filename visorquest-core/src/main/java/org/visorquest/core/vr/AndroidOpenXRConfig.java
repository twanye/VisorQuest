package org.visorquest.core.vr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Defines required and optional OpenXR extensions for running Visor + AtumVR
 * on Meta Quest via Pojlib's LightThinWrapper (OpenGL ES 3.2 / EGL).
 */
public final class AndroidOpenXRConfig {

    public static final String EXT_ANDROID_CREATE_INSTANCE = "XR_KHR_android_create_instance";
    public static final String EXT_OPENGL_ES_ENABLE = "XR_KHR_opengl_es_enable";
    public static final String EXT_FB_DISPLAY_REFRESH_RATE = "XR_FB_display_refresh_rate";
    public static final String EXT_HAND_TRACKING = "XR_EXT_hand_tracking";
    public static final String EXT_VISIBILITY_MASK = "XR_KHR_visibility_mask";

    private AndroidOpenXRConfig() {}

    public static List<String> getRequiredExtensions() {
        List<String> required = new ArrayList<>();
        required.add(EXT_ANDROID_CREATE_INSTANCE);
        required.add(EXT_OPENGL_ES_ENABLE);
        return Collections.unmodifiableList(required);
    }

    public static List<String> getOptionalQuestExtensions() {
        List<String> optional = new ArrayList<>();
        optional.add(EXT_FB_DISPLAY_REFRESH_RATE);
        optional.add(EXT_HAND_TRACKING);
        optional.add(EXT_VISIBILITY_MASK);
        return Collections.unmodifiableList(optional);
    }
}
