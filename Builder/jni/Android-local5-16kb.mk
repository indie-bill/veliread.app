LOCAL_PATH := $(call my-dir)
TOP_LOCAL_PATH := $(LOCAL_PATH)

include $(TOP_LOCAL_PATH)/libmobi-0.12/Android.mk
include $(TOP_LOCAL_PATH)/libhqx-1.2/Android.mk
include $(TOP_LOCAL_PATH)/libantiword-1.3.1/Android.mk
include $(TOP_LOCAL_PATH)/liblame-1.0.9/Android.mk
include $(TOP_LOCAL_PATH)/libarchive-3.8.10/Android.mk

# --- libmobi.so ---
include $(CLEAR_VARS)
LOCAL_PATH := $(TOP_LOCAL_PATH)
LOCAL_MODULE := mobi
LOCAL_WHOLE_STATIC_LIBRARIES := libmobi_012
LOCAL_LDLIBS := -lz -llog -lm
LOCAL_LDFLAGS := -Wl,-z,max-page-size=16384
include $(BUILD_SHARED_LIBRARY)

# --- libantiword.so ---
include $(CLEAR_VARS)
LOCAL_PATH := $(TOP_LOCAL_PATH)
LOCAL_MODULE := antiword
LOCAL_WHOLE_STATIC_LIBRARIES := antiword_static
LOCAL_LDLIBS := -llog -lm
LOCAL_LDFLAGS := -Wl,-z,max-page-size=16384
include $(BUILD_SHARED_LIBRARY)

# --- libhqx.so ---
include $(CLEAR_VARS)
LOCAL_PATH := $(TOP_LOCAL_PATH)
LOCAL_MODULE := hqx
LOCAL_C_INCLUDES := $(TOP_LOCAL_PATH)/libhqx-1.2
LOCAL_SRC_FILES := cbdroidbridge.c
LOCAL_STATIC_LIBRARIES := hqx_static
LOCAL_LDLIBS := -llog
LOCAL_LDFLAGS := -Wl,--exclude-libs,ALL -Wl,-z,max-page-size=16384
include $(BUILD_SHARED_LIBRARY)
