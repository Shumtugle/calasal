package com.shumtugle.calasal;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/** Plays what the synth makes, on a thread of its own, while the ride is on the screen. */
final class Sound {
    private final Synth synth = new Synth();
    private volatile Thread runs;

    void start() {
        if (runs != null) return;
        Thread t = new Thread("sound") {
            @Override
            public void run() { play(); }
        };
        runs = t;
        t.start();
    }

    void stop() { runs = null; }

    /** What the ride sounds like now. */
    private final float[] in = new float[2];

    void hear(boolean on, World w) {
        synth.rev = w.rev;
        synth.speed = Math.abs(w.speed);
        synth.afloat = w.afloat;
        synth.splash = w.splash;
        synth.storm = w.mood == World.STORM ? 1f : 0f;
        synth.shore = 1f / (1f + Math.abs(w.z - Land.edge(w.x)) / 45f);
        synth.pan = w.tale.heardPan;
        synth.near = w.tale.heardLoud;
        synth.yaps = w.tale.yaps;
        synth.whines = w.tale.whines;
        synth.thunders = w.tale.thunders;
        synth.bells = w.tale.bells;
        synth.clangs = w.feet.clangs + w.lift.clanks + w.hunt.clangs;
        synth.hum = w.lift.hum;
        synth.hiss = w.heat.hiss;
        if (w.cars != null) {
            synth.road = w.cars.loud;
            synth.roadPan = w.cars.pan;
            synth.horns = w.cars.horns;
        }
        Hall h = w.room.open ? null : Hall.by(w.eyeX, w.eyeY - 1.5f, w.eyeZ);
        in[0] = 0f;
        if (h != null) h.light(w.eyeX, w.eyeZ, in); else if (!w.room.open && Home.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ)) in[0] = 1f - 0.4f * w.house.door;
        synth.inside = w.room.open ? 1f : 0.55f * in[0];
        synth.loud = on ? 0.8f : 0f;
    }

    private void play() {
        AudioTrack a = null;
        try {
            AudioFormat f = new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(Synth.RATE).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build();
            int least = AudioTrack.getMinBufferSize(Synth.RATE, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT);
            a = new AudioTrack.Builder().setAudioFormat(f).setBufferSizeInBytes(Math.max(least, 8192) * 2)
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
            a.play();
            short[] b = new short[1024];
            Thread me = Thread.currentThread();
            while (runs == me) {
                synth.fill(b, b.length / 2);
                if (a.write(b, 0, b.length) < 0) break;
            }
        } catch (RuntimeException e) {
            // no sound to be had: the ride goes on without
        } finally {
            if (a != null) a.release();
        }
    }
}
