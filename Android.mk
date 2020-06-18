LOCAL_PATH := $(call my-dir)

#
# Fairphone launcher build rule
#
include $(CLEAR_VARS)

# Relative path for Launcher3 directory
LAUNCHER_PATH := ../../../../packages/apps/Launcher3

LOCAL_SRC_FILES := \
	$(call all-java-files-under, $(LAUNCHER_PATH)/src_ui_overrides) \
	$(call all-java-files-under, src_flags) \

LOCAL_RESOURCE_DIR := $(LOCAL_PATH)/res

LOCAL_PROGUARD_FLAG_FILES := $(LAUNCHER_PATH)/proguard.flags

LOCAL_SDK_VERSION := current
LOCAL_PACKAGE_NAME := FairphoneLauncher3

include $(LOCAL_PATH)/build_fairphone_launcher.mk
include $(BUILD_PACKAGE)
