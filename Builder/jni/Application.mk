#APP_PLATFORM=android-19

#APP_ABI := armeabi-v7a arm64-v8a x86 x86_64
#APP_ABI := x86

APP_OPTIM := release
APP_ARM_MODE := arm

APP_CFLAGS := -Os -Wfatal-errors
APP_CPPFLAGS := -O2 -Wfatal-errors

APP_STL := c++_static
APP_SUPPORT_FLEXIBLE_PAGE_SIZES := true
APP_LDFLAGS += -Wl,-z,max-page-size=16384


