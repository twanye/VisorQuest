LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE := openxr_loader
LOCAL_SRC_FILES := libopenxr_loader.so
include $(PREBUILT_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_MODULE := vloader_visorquest
LOCAL_CFLAGS := -DXR_USE_PLATFORM_ANDROID -DXR_USE_GRAPHICS_API_OPENGL_ES -std=c++17
LOCAL_LDLIBS := -llog -landroid -lGLESv3 -lEGL
LOCAL_SHARED_LIBRARIES := openxr_loader
LOCAL_SRC_FILES := vloader_visorquest.cpp
include $(BUILD_SHARED_LIBRARY)
