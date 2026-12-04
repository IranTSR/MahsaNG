#!/usr/bin/env bash
# Builds the standalone hev-socks5-tunnel executable used by MahsaNG's root run mode and
# drops it into the app's jniLibs as libhevsockstun.so (named lib*.so so that the Android
# installer extracts it into nativeLibraryDir as an executable file).
#
# Source: https://github.com/heiher/hev-socks5-tunnel
# Revision pinned to the one v2rayNG 2.3.10 tests its root mode against.
#
# Requires NDK_HOME and $ANDROID_HOME/ndk-build on PATH.
#
# Usage: scripts/build-hev-tunnel-exec.sh [output-libs-dir]
set -euo pipefail

: "${NDK_HOME:?NDK_HOME must point at an installed Android NDK}"

HEV_URL="https://github.com/heiher/hev-socks5-tunnel.git"
HEV_REV="d9dca26c7ad0e494492244f0309e80ee583e739e"
ABIS="armeabi-v7a arm64-v8a x86 x86_64"

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
out_dir="${1:-$repo_root/V2rayNG/app/libs}"

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

echo "Cloning $HEV_URL @ $HEV_REV"
git clone --quiet "$HEV_URL" "$tmp/hev-socks5-tunnel"
git -C "$tmp/hev-socks5-tunnel" checkout --quiet "$HEV_REV"
git -C "$tmp/hev-socks5-tunnel" submodule update --init --recursive --depth 1

mkdir -p "$tmp/jni"
ln -s "$tmp/hev-socks5-tunnel" "$tmp/jni/hev-socks5-tunnel"

# Android.mk that builds the *executable* target (no -DENABLE_LIBRARY, so hev-main.c's main()
# is compiled) together with its vendored static deps. Same recipe as v2rayNG's compile-hevtun.sh.
cat > "$tmp/jni/exec.mk" <<'EOF'
TOP_PATH := $(call my-dir)/hev-socks5-tunnel

ifeq ($(filter $(modules-get-list),yaml),)
    include $(TOP_PATH)/third-part/yaml/Android.mk
endif
ifeq ($(filter $(modules-get-list),lwip),)
    include $(TOP_PATH)/third-part/lwip/Android.mk
endif
ifeq ($(filter $(modules-get-list),hev-task-system),)
    include $(TOP_PATH)/third-part/hev-task-system/Android.mk
endif

LOCAL_PATH := $(TOP_PATH)
SRCDIR := $(LOCAL_PATH)/src

include $(CLEAR_VARS)
include $(LOCAL_PATH)/build.mk
LOCAL_MODULE    := hevsockstun
LOCAL_SRC_FILES := $(patsubst $(SRCDIR)/%,src/%,$(SRCFILES))
LOCAL_C_INCLUDES := \
	$(LOCAL_PATH)/src \
	$(LOCAL_PATH)/src/misc \
	$(LOCAL_PATH)/src/core/include \
	$(LOCAL_PATH)/third-part/yaml/include \
	$(LOCAL_PATH)/third-part/lwip/src/include \
	$(LOCAL_PATH)/third-part/lwip/src/ports/include \
	$(LOCAL_PATH)/third-part/hev-task-system/include
LOCAL_CFLAGS += -DFD_SET_DEFINED -DSOCKLEN_T_DEFINED
LOCAL_CFLAGS += $(VERSION_CFLAGS)
ifeq ($(TARGET_ARCH_ABI),armeabi-v7a)
LOCAL_CFLAGS += -mfpu=neon
endif
LOCAL_STATIC_LIBRARIES := yaml lwip hev-task-system
LOCAL_LDFLAGS += -Wl,-z,max-page-size=16384
LOCAL_LDFLAGS += -Wl,-z,common-page-size=16384
include $(BUILD_EXECUTABLE)
EOF

# ndk-build resolves APP_BUILD_SCRIPT relative to the current directory (not NDK_PROJECT_PATH),
# so run it from the temp project root like upstream's compile-hevtun.sh does.
cd "$tmp"
"$NDK_HOME/ndk-build" \
    NDK_PROJECT_PATH=. \
    APP_BUILD_SCRIPT=jni/exec.mk \
    "APP_ABI=$ABIS" \
    APP_PLATFORM=android-24 \
    NDK_LIBS_OUT="$tmp/libs-exec" \
    NDK_OUT="$tmp/obj" \
    "APP_CFLAGS=-O3" \
    "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu"
cd "$repo_root"

mkdir -p "$out_dir"
for abi in $ABIS; do
    mkdir -p "$out_dir/$abi"
    cp "$tmp/libs-exec/$abi/hevsockstun" "$out_dir/$abi/libhevsockstun.so"
    chmod 755 "$out_dir/$abi/libhevsockstun.so"
done

ls -la "$out_dir"/*/libhevsockstun.so
file "$out_dir/arm64-v8a/libhevsockstun.so" || true
echo "OK: libhevsockstun.so installed under $out_dir"
