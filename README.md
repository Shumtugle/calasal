# Calasal

A game for Android: an old southern town by the sea, and those who live in it, people and brums.
A brum is a giant of brick and stone, put together in a workshop, with a mind of its own. Freedie
is one, and does the jobs nobody else can. The town is Calasal; the game has no name of its own yet.

What there is so far: the shore, with its beach, street, pier and headland; Freedie on foot and on
the roofs; a machine that drives and floats; and the prologue, a puppy gone into the sea in a storm.

- Java and OpenGL ES 3 on the platform alone: no engine, no libraries, no picture files but the
  icon's. Every surface, plant, house, cloud, wave and hair is made by code when the app starts.
- One finger does it. On foot: held, go; aside, turn; pulled down, stop; flicked up, or a second
  finger's tap, jump, and again in the air for higher, and again to beat the arms. Ladders are
  climbed by walking into them. Riding: held, gas; aside, steer; pulled down, brake, then back.
- Buttons, from the right: the weather, the picture's quality, the sound, down from the machine or
  up on it, past the prologue or into it again. At the left, frames a second, and how large the
  picture is drawn, in hundredths of the screen; it shrinks by itself when frames are late.
- The words are in `assets/lang`, a file a language, chosen by the phone's list of languages.

## Building

`ANDROID_JAR`, `KEYSTORE`, `KEY_ALIAS`, `KS_PASS` set, run `./build.sh`; the APK is `out/calasal.apk`.

## The stand

`stand/run.sh <scene> <folder> [width height]` plays a scene on a computer with the phone's own
renderer and saves frames (`stand/shim` stands in for the platform's graphics class).
`stand/Bot.java` rides at random and reports any way out of the world; `stand/Play.java` plays the
prologue through by itself; `stand/Roam.java` roams the town on foot and watches the camera.

Zero-Clause BSD License, see `LICENSE`.
