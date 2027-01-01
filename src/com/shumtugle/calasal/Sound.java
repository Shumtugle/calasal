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
        synth.shore = 1f / (1f + (Land.cape(w.x, w.z) ? Math.abs(Cape.inland(w.x, w.z)) : Math.abs(w.z - Land.edge(w.x))) / 45f);
        synth.pan = w.tale.heardPan;
        synth.near = w.tale.heardLoud;
        synth.yaps = w.tale.yaps;
        synth.whines = w.tale.whines;
        synth.thunders = w.tale.thunders;
        synth.bells = w.tale.bells;
        synth.clangs = w.feet.clangs + w.lift.clanks + w.hunt.clangs;
        synth.hum = w.lift.hum;
        Runaway g = w.hunt.phase == Hunt.ON ? w.hunt.next() : null, b = w.hunt.blaze();
        float d = g == null ? 999f : (float) Math.hypot(g.x - w.x, g.z - w.z);
        // the whole of the job has it; it comes up as someone is run down
        synth.chop = w.room.open ? 0.3f * w.copter.loud : w.copter.loud;
        synth.chopPan = w.copter.pan;
        synth.rustles = w.folder.rustles;
        synth.high = w.room.open ? 0f : w.aloft.wind;
        synth.gullPan = w.gulls.pan;
        synth.gullNear = w.gulls.loud;
        synth.cries = w.gulls.cries;
        synth.tap = w.aloft.knock;
        synth.wet = w.aloft.wet;
        synth.taps = w.aloft.knocks;
        synth.clinks = w.glass.clinks;
        synth.rings = w.lamps.rings;
        if (w.cars != null) synth.thuds = w.cars.truck.thuds;
        synth.chase = w.room.open ? 0f : w.folder.phase == Folder.RACE || w.folder.phase == Folder.BRING ? 0.62f : g != null ? 0.55f + 0.45f * Math.max(0f, Math.min(1f, (70f - d) / 45f)) : 0f;
        synth.fire = b == null || w.room.open ? 0f : b.burning() / (1f + (float) Math.hypot(b.x - w.eyeX, b.z - w.eyeZ) / 7f);
        synth.hiss = w.heat.hiss;
        if (w.cars != null) {
            synth.road = w.cars.loud;
            synth.roadPan = w.cars.pan;
            synth.horns = w.cars.horns;
        }
        Hall h = w.room.open ? null : Hall.by(w.eyeX, w.eyeY - 1.5f, w.eyeZ);
        in[0] = 0f;
        if (h != null) h.light(w.eyeX, w.eyeZ, in); else if (!w.room.open && Loft.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ)) in[0] = 1f - 0.4f * w.house.door;
        else if (!w.room.open && Arena.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ)) Arena.light(w.eyeX, w.eyeY, w.eyeZ, in);
        else if (!w.room.open && Council.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ)) Council.light(w.eyeX, w.eyeY, w.eyeZ, in);
        else if (!w.room.open && Home.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ)) in[0] = 1f - 0.4f * w.host.door;
        boolean ice = !w.room.open && Arena.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ);
        // stone and a high ceiling: something of the ice hall's echo
        boolean stone = !w.room.open && Council.in(w.eyeX, w.eyeY - 1.5f, w.eyeZ);
        boolean odeon = !w.room.open && Odeon.in(w.eyeX, w.eyeY - 1.2f, w.eyeZ) || w.recital.phase == Recital.CALL && w.comic.live == 1;
        if (odeon) Odeon.light(w.eyeX, w.eyeY, w.eyeZ, in);
        synth.hall = odeon ? 0.62f : ice ? 1f : stone ? Council.papers(w.eyeX, w.eyeY - 1.5f, w.eyeZ) ? 0.12f : 0.5f : 0f;
        synth.cold = odeon ? 0f : stone ? 0.12f : 1f;
        synth.people = odeon ? w.recital.murmur() : ice && w.benches.there ? w.mood == World.NIGHT ? 0.5f : 1f : 0f;
        synth.cheer = odeon ? w.recital.cheer() : w.benches.cheer;
        synth.clicks = w.recital.clicks;
        synth.clacks = w.recital.clacks;
        synth.sparks = w.recital.sparks;
        synth.mains = odeon ? w.recital.hum : 0f;
        synth.knock = w.rink.knock;
        synth.knocks = w.rink.knocks;
        synth.bump = w.rink.bump;
        synth.bumps = w.rink.bumps;
        synth.falls = w.rink.drops;
        synth.goals = w.rink.goals;
        synth.glide = w.room.open ? 0f : w.rink.glide;
        synth.slip = w.room.open ? 0f : w.rink.slip;
        synth.inside = w.room.open ? 1f : 0.55f * in[0];
        synth.dream = w.dream.on ? 1f : 0f;
        synth.ticks = w.dream.on ? w.dream.tick : 0f;
        synth.roar = w.dream.on ? w.dream.roar : 0f;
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
