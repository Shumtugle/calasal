#!/bin/sh
# Builds the stand-in: build.sh <output folder>; ANDROID_JAR gives the constants
set -e
cd "$(dirname "$0")"
O=$1; L=/usr/lib/$(uname -m)-linux-gnu; J=$(dirname "$(dirname "$(readlink -f "$(which javac)")")")/include
rm -rf "$O"; mkdir -p "$O"
python3 gen.py "$O"
gcc -O2 -w -shared -fPIC -I"$J" -I"$J/linux" -o "$O/libshim.so" "$O/shim.c" egl.c "$L/libGLESv2.so.2" "$L/libEGL.so.1"
javac -d "$O/classes" "$O/android/opengl/GLES30.java" android/opengl/*.java
