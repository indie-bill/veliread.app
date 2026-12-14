#!/usr/bin/env bash
set -euo pipefail

# Rebuilds libmupdf.so + libdjvu.so (and all 5 auxiliary libs) with 16 KB ELF page alignment
# using a local MuPDF 1.28.5 source folder placed at Builder/mupdf-1.28.5.
#
# Usage:
#   1. Place unpacked mupdf-1.28.5 source at Builder/mupdf-1.28.5
#      (e.g. from Artifex's official release archive mupdf-1.28.5-source.tar.gz)
#   2. Run: bash Builder/build-16kb-mupdf.sh

BUILD_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VERSION_TAG="1.28.5"
MUPDF_ROOT="$BUILD_DIR/mupdf-$VERSION_TAG"
NDK_DIR="${ANDROID_NDK_HOME:-/Users/huangpeng/Library/Android/sdk/ndk/28.2.13676358}"
NDK_BUILD="$NDK_DIR/ndk-build"

if [ ! -d "$MUPDF_ROOT/source" ]; then
  echo "ERROR: Expected MuPDF $VERSION_TAG source at $MUPDF_ROOT"
  echo "Download mupdf-$VERSION_TAG-source.tar.gz from mupdf.com/downloads/archive/ and unpack to $MUPDF_ROOT"
  exit 1
fi

if [ ! -x "$NDK_BUILD" ]; then
  echo "ERROR: ndk-build not found at $NDK_BUILD (set ANDROID_NDK_HOME)"
  exit 1
fi

SRC="$BUILD_DIR/jni/~mupdf-$VERSION_TAG"
DEST="$MUPDF_ROOT/source"
MUPDF_JAVA="$MUPDF_ROOT/platform/librera"
LIBS="$BUILD_DIR/../app/src/main/jniLibs/arm64-v8a"

cd "$MUPDF_ROOT"
if [ ! -d "build/release" ]; then
  make generate
  make release
fi

cp -rp "$SRC/css-apply.c"         "$DEST/html/css-apply.c"
cp -rp "$SRC/epub-doc.c"          "$DEST/html/epub-doc.c"
cp -rp "$SRC/html-layout.c"       "$DEST/html/html-layout.c"
cp -rp "$SRC/html-parse.c"        "$DEST/html/html-parse.c"
cp -rp "$SRC/mucbz.c"             "$DEST/cbz/mucbz.c"
cp -rp "$SRC/muimg.c"             "$DEST/cbz/muimg.c"
cp -rp "$SRC/load-webp.c"         "$DEST/fitz/load-webp.c"
cp -rp "$SRC/image.c"             "$DEST/fitz/image.c"
cp -rp "$SRC/unzip.c"             "$DEST/fitz/unzip.c"
cp -rp "$SRC/directory.c"         "$DEST/fitz/directory.c"
cp -rp "$SRC/xml.c"               "$DEST/fitz/xml.c"
cp -rp "$SRC/list-device.c"       "$DEST/fitz/list-device.c"
cp -rp "$SRC/pdf-xref.c"          "$DEST/pdf/pdf-xref.c"
cp -rp "$SRC/image-imp.h"         "$DEST/fitz/image-imp.h"
cp -rp "$SRC/compressed-buffer.h" "$MUPDF_ROOT/include/mupdf/fitz/compressed-buffer.h"
cp -rp "$SRC/context.h"           "$MUPDF_ROOT/include/mupdf/fitz/context.h"
cp -rp "$SRC/j2k.c"               "$MUPDF_ROOT/thirdparty/openjpeg/src/lib/openjp2/j2k.c"
cp -rp "$SRC/pi.c"                "$MUPDF_ROOT/thirdparty/openjpeg/src/lib/openjp2/pi.c"

rm -rf "$MUPDF_JAVA/jni"
mkdir -p "$MUPDF_JAVA"
cp -Rp "$BUILD_DIR/jni" "$MUPDF_JAVA/jni"
mv "$MUPDF_JAVA/jni/Android-$VERSION_TAG.mk" "$MUPDF_JAVA/jni/Android.mk"

cd "$MUPDF_JAVA"
"$NDK_BUILD" -j"$(sysctl -n hw.ncpu)" \
  NDK_APPLICATION_MK=jni/Application.mk \
  APP_ABI=arm64-v8a \
  APP_PLATFORM=android-24 \
  APP_SUPPORT_FLEXIBLE_PAGE_SIZES=true \
  APP_LDFLAGS="-Wl,-z,max-page-size=16384"

mkdir -p "$LIBS"
cp -p "$MUPDF_JAVA/libs/arm64-v8a/"*.so "$LIBS/"
echo "Done! Installed 16 KB aligned arm64-v8a .so files into $LIBS"
