// VisorQuest Android Native Bridge (clean-room implementation referencing Pojlib's vloader.cpp)
// License: LGPL-3.0 (compatible with Pojlib upstream)

#include <jni.h>
#include <EGL/egl.h>
#include <GLES3/gl32.h>
#include <openxr/openxr.h>
#include <environ/environ.h>
#include "log.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeGetEGLDisplay(JNIEnv* env, jclass clazz) {
    return reinterpret_cast<jlong>(eglGetCurrentDisplay());
}

extern "C"
JNIEXPORT jlong JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeGetEGLContext(JNIEnv* env, jclass clazz) {
    return reinterpret_cast<jlong>(eglGetCurrentContext());
}

extern "C"
JNIEXPORT jlong JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeGetEGLConfig(JNIEnv* env, jclass clazz) {
    EGLConfig cfg = nullptr;
    EGLint numConfigs = 0;
    static const EGLint attribs[] = {
        EGL_RED_SIZE, 8,
        EGL_GREEN_SIZE, 8,
        EGL_BLUE_SIZE, 8,
        EGL_ALPHA_SIZE, 8,
        EGL_DEPTH_SIZE, 24,
        EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
        EGL_SURFACE_TYPE, EGL_PBUFFER_BIT,
        EGL_NONE
    };
    eglChooseConfig(eglGetCurrentDisplay(), attribs, &cfg, 1, &numConfigs);
    return reinterpret_cast<jlong>(cfg);
}

extern "C"
JNIEXPORT jlong JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeGetDalvikVM(JNIEnv* env, jclass clazz) {
    return reinterpret_cast<jlong>(pojav_environ->dalvikJavaVMPtr);
}

extern "C"
JNIEXPORT jlong JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeGetDalvikActivity(JNIEnv* env, jclass clazz) {
    return reinterpret_cast<jlong>(pojav_environ->activity);
}

extern "C"
JNIEXPORT void JNICALL
Java_org_visorquest_mod_bridge_VisorQuestNativeBridge_nativeSetupAndroid(JNIEnv* env, jclass clazz) {
    JNIEnv* dalvikEnv = nullptr;
    if (pojav_environ->dalvikJavaVMPtr->AttachCurrentThread(&dalvikEnv, nullptr) == JNI_OK && dalvikEnv != nullptr) {
        jclass apiClass = pojav_environ->apiClass;
        if (apiClass != nullptr) {
            jfieldID gameReadyField = dalvikEnv->GetStaticFieldID(apiClass, "gameReady", "Z");
            if (gameReadyField != nullptr) {
                dalvikEnv->SetStaticBooleanField(apiClass, gameReadyField, JNI_TRUE);
            }
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_org_visorquest_pojlib_VLoaderBridge_setAndroidInitInfo(JNIEnv* env, jclass clazz, jobject ctx) {
    if (pojav_environ->activity != nullptr) {
        env->DeleteGlobalRef(pojav_environ->activity);
    }
    pojav_environ->activity = env->NewGlobalRef(ctx);
}
