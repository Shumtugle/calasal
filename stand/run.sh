#!/bin/sh
# Plays a scene on the desktop stand:  stand/run.sh <scene file> <output folder> [width height]
# SHIM is the folder the stand-in was built into (stand/shim/build.sh).
set -e
cd "$(dirname "$0")/.."
S=${SHIM:-out/shim}
[ -f "$S/libshim.so" ] || sh stand/shim/build.sh "$PWD/$S"
mkdir -p out/stand
PURE=$(ls src/com/shumtugle/calasal/*.java | grep -v -E 'MainActivity|ShoreView|PhoneLetters|Sound\.java')
javac -nowarn -encoding UTF-8 -source 8 -target 8 -Xlint:-options -cp "$S/classes" -d out/stand $PURE stand/Stand.java stand/Pen.java 2>&1 | grep -v JAVA_ || true
java ${JOPT:-} -Dshim="$(realpath "$S")/libshim.so" -Djava.awt.headless=true -cp "$S/classes:out/stand" com.shumtugle.calasal.Stand "${3:-1280}" "${4:-600}" assets/shaders "$1" "$2" 2>&1 | grep -v _OPTIONS
