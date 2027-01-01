package com.shumtugle.calasal;

import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Where the ride is drawn and touched. The ride itself is moved by the drawing thread alone. */
final class ShoreView extends GLSurfaceView implements GLSurfaceView.Renderer {
    private final MainActivity home;
    private final World world = new World();
    static { Paths.aside = true; }
    private final Place place = new Place();
    private final Render render;
    private final Sound sound = new Sound();
    private final SharedPreferences kept;
    private long last, counted;
    private int frames, finger = -1;
    private boolean broken;
    private Trial trial;
    private boolean told;
    private long keptLikes, likesAt;

    ShoreView(MainActivity home) {
        super(home);
        this.home = home;
        kept = home.getSharedPreferences("ride", 0);
        final AssetManager assets = home.getAssets();
        render = new Render(world, place, new Program.Files() {
            public String read(String name) {
                try {
                    return new String(all(assets, "shaders/" + name), "UTF-8");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        tongue = kept0(home).getString("tongue", null);
        if (tongue == null) {
            tongue = "en";
            android.os.LocaleList ls = home.getResources().getConfiguration().getLocales();
            for (int i = 0; i < ls.size(); i++) {
                String l = ls.get(i).getLanguage();
                if (l.equals("en")) break;
                if (words(l) != null) { tongue = l; break; }
            }
        }
        Lang.read(words("en"), words(tongue));
        render.letters = new PhoneLetters(assets);
        try {
            place.moves = Moves.read(all(assets, "moves.bin"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        world.stand(-17f, -10.5f, -1.42f);
        render.quality = kept.getInt("quality", 2);
        render.sound = kept.getBoolean("sound", true);
        render.placed = kept.getBoolean("placed", false);
        int m = kept.getInt("mood", World.EVENING);
        world.mood(m < 0 || m >= World.MOODS ? World.EVENING : m);
        world.rain = Math.max(0f, Math.min(1f, kept.getFloat("rain", world.rain)));
        render.thrown = kept.getBoolean("thrown", true);
        told = kept.getBoolean("told", false);
        world.tale.liked = kept.getBoolean("done", false);
        world.tale.home = keptHome = kept.getBoolean("home", false);
        world.tale.rode = keptRode = kept.getBoolean("rode", false);
        world.house.slept = keptSlept = kept.getBoolean("slept", false);
        world.hunt.done = keptHunted = kept.getBoolean("hunted", false);
        world.folder.done = keptFolded = kept.getBoolean("folded", false);
        world.folder.found = keptFound = kept.getBoolean("found", false);
        world.glass.done = keptGlass = kept.getBoolean("glass", false);
        world.recital.done = keptHall = kept.getBoolean("hall", false);
        world.rink.been = keptIce = kept.getBoolean("ice", false);
        world.rink.invited = keptInvited = kept.getBoolean("invited", false);
        world.rink.played = keptPlayed = kept.getBoolean("played", false);
        world.hearts.start(kept.getLong("likes", 0));
        if (!told) world.tale.begin();
        // tried last time and never come to an end: better not
        if (!kept.getBoolean("aside", false)) render.aside = new Beside(new Runnable() {
            // on disk before anything is risked
            public void run() { kept.edit().putBoolean("aside", true).commit(); }
        });
        else kept.edit().putBoolean("aside", false).commit();
        setEGLContextClientVersion(3);
        setEGLConfigChooser(8, 8, 8, 0, 0, 0);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
        Thread t = new Thread("place") {
            @Override
            public void run() {
                try { place.build(); } catch (Throwable e) { fail(e); }
            }
        };
        t.start();
    }

    private static SharedPreferences kept0(MainActivity home) { return home.getSharedPreferences("ride", 0); }

    /** The words of a language; null, there are none. */
    private String words(String l) {
        try { return new String(all(home.getAssets(), "lang/" + l + ".txt"), "UTF-8"); } catch (IOException e) { return null; }
    }

    /** After how long one is told again what there was and what is next. */
    private static final long AWAY = 30 * 60000L;
    private String spot;
    private long spotAt;

    private boolean settled;
    private boolean keptHome, keptRode, keptSlept, keptIce, keptInvited, keptPlayed, keptHunted, keptFolded, keptFound, keptGlass, keptHall;
    private String tongue;

    /** The next of the languages there are. */
    private void nextTongue() {
        String[] l;
        try { l = home.getAssets().list("lang"); } catch (IOException e) { return; }
        int at = 0;
        for (int i = 0; i < l.length; i++) if (l[i].equals(tongue + ".txt")) at = i;
        tongue = l[(at + 1) % l.length].replace(".txt", "");
        Lang.read(words("en"), words(tongue));
        render.rewrite();
    }

    /** The way back: into the room, or out of it. True, it was taken. */
    void back() {
        queueEvent(new Runnable() {
            public void run() {
                if (!render.ready() || trial != null) return;
                if (world.room.open) { if (world.room.about) world.room.about = false; else if (world.room.levels) world.room.levels = false; else world.room.leave(); }
                else if (world.tale.filmed()) world.tale.touch();
                else if (world.book.open) world.book.touch(0);
                else { world.release(); world.room.enter(); }
            }
        });
    }

    private void fail(Throwable e) {
        broken = true;
        java.io.StringWriter w = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(w));
        world.log.say("broken: " + e);
        write();
        home.fault("Calasal " + World.VERSION + "\n" + android.os.Build.MODEL + ", Android " + android.os.Build.VERSION.RELEASE + "\n\n" + w + "\n" + world.log.end());
    }

    @Override
    public void onResume() {
        super.onResume();
        sound.start();
    }

    private long wrote;

    /** What is new in the journal, to its file. */
    private void write() {
        String s = world.log.take();
        if (s.length() == 0) return;
        try (java.io.FileOutputStream o = new java.io.FileOutputStream(new java.io.File(home.getFilesDir(), MainActivity.NOW), true)) { o.write(s.getBytes("UTF-8")); } catch (IOException e) { /* it goes on without */ }
    }

    @Override
    public void onPause() {
        sound.stop();
        super.onPause();
        write();
        last = 0;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        render.created();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        render.screen(w, h);
        world.screen(w, h);
        even();
    }

    private boolean halves;
    private final Probe probe = new Probe();

    /** Sixty even frames, not a ragged hundred; or thirty. */
    private void even() {
        if (android.os.Build.VERSION.SDK_INT >= 30 && getHolder().getSurface().isValid()) getHolder().getSurface().setFrameRate(halves ? 30f : 60f, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT);
    }

    private long asked, held;
    /** How near the phone is to holding itself back, 1 there; not a number, it does not tell. */
    private float room = Float.NaN;

    /** How hot the phone is, asked now and then, and what of it comes to the one in the picture. */
    private void warm(long now) {
        if (now - asked > 11000000000L || asked == 0) {
            asked = now;
            android.os.PowerManager p = (android.os.PowerManager) home.getSystemService(android.content.Context.POWER_SERVICE);
            if (p != null && android.os.Build.VERSION.SDK_INT >= 29) {
                render.pace.hot = p.getCurrentThermalStatus();
                if (android.os.Build.VERSION.SDK_INT >= 30) {
                    room = p.getThermalHeadroom(10);
                    if (room >= 1f) render.pace.hot = Math.max(2, render.pace.hot);
                }
            }
        }
        int hot = render.pace.hot;
        // hot and held at thirty for a minute, or very hot, or a slide show: too much
        if (hot < 2 || !render.pace.half) held = now;
        world.heat.want = Math.max(render.pace.strain, hot >= 3 || now - held > 60000000000L ? 1f : hot == 2 ? 0.8f : hot == 1 ? 0.25f : 0f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (broken) return;
        try {
            if (!render.ready()) {
                render.waiting(render.prepare());
                return;
            }
            if (!render.dawned()) {
                render.waiting(1f);
                return;
            }
            if (!settled) {
                // it begins at home, on the sofa
                settled = true;
                kept.edit().putBoolean("aside", false).apply();
                if (world.house.slept && world.tale.step == Prologue.OVER) world.house.put(true);
                if (world.glass.done && world.cars != null) { world.cars.truck.cabin = kept.getBoolean("cabin", true); world.cars.truck.garage(); }
                world.tale.dark = 0f;
                if (told) world.tale.resume(kept.getString("spot", null), System.currentTimeMillis() - kept.getLong("left", 0) > AWAY);
                world.tale.titled();
                render.dawn = 1f;
            }
            if (trial != null) {
                sound.hear(false, world);
                if (trial.next()) {
                    home.tell(android.os.Build.MODEL + ", Android " + android.os.Build.VERSION.RELEASE + "\n" + trial.told());
                    trial = null;
                    last = 0;
                }
                return;
            }
            // at thirty, not sooner than due: the phone rests in between
            if (render.pace.half && last != 0) {
                long wait = last + 29500000L - System.nanoTime();
                if (wait > 500000L) Thread.sleep(wait / 1000000L, (int) (wait % 1000000L));
            }
            if (render.pace.half != halves) {
                halves = render.pace.half;
                even();
            }
            long now = System.nanoTime();
            float dt = last == 0 ? 1f / 60f : (now - last) / 1e9f;
            last = now;
            frames++;
            if (now - counted > 500000000L) {
                render.fps = Math.round(frames * 1e9f / (now - counted));
                counted = now;
                frames = 0;
            }
            render.pace.rest = world.heat.over;
            render.pace.frame(dt);
            // what only watches must never stop the game
            try { probe.frame(dt, world, render.pace, render.percent()); } catch (RuntimeException e) { world.log.say("the probe: " + e); }
            warm(now);
            world.log.fps = render.fps;
            world.log.percent = render.percent();
            world.log.heat = render.pace.hot;
            if (now - wrote > 6000000000L) { wrote = now; write(); }
            dt = Math.min(dt, 0.05f);
            world.update(dt);
            render.frame(dt);
            if (now - spotAt > 2000000000L) {
                // where one goes about, every other second; the time with it
                spotAt = now;
                String s = world.stay.take();
                if (s != null) { spot = s; kept.edit().putString("spot", s).putLong("left", System.currentTimeMillis()).apply(); }
            }
            if (told && world.tale.step != Prologue.OVER && !world.tale.home) {
                // all of it again: and that, too, begins at its beginning if it is left halfway
                told = false;
                kept.edit().putBoolean("told", false).remove("spot").apply();
            }
            if (!told && (world.tale.step == Prologue.OVER || world.tale.home)) {
                told = true;
                kept.edit().putBoolean("told", true).apply();
            }
            if (world.tale.home != keptHome) {
                keptHome = world.tale.home;
                kept.edit().putBoolean("home", keptHome).apply();
            }
            // shown the house to the end, not only driven up to it
            if (world.tale.rode != keptRode && (!world.tale.rode || world.tale.step == Prologue.OVER)) {
                keptRode = world.tale.rode;
                kept.edit().putBoolean("rode", keptRode).putInt("mood", world.mood).putFloat("rain", world.rain).putBoolean("thrown", render.thrown).apply();
            }
            if (world.hunt.done != keptHunted) {
                keptHunted = world.hunt.done;
                kept.edit().putBoolean("hunted", keptHunted).apply();
            }
            if (world.folder.done != keptFolded || world.folder.found != keptFound) {
                keptFolded = world.folder.done;
                keptFound = world.folder.found;
                kept.edit().putBoolean("folded", keptFolded).putBoolean("found", keptFound).apply();
            }
            if (world.glass.done != keptGlass) {
                keptGlass = world.glass.done;
                kept.edit().putBoolean("glass", keptGlass).apply();
            }
            if (world.recital.done != keptHall) {
                keptHall = world.recital.done;
                kept.edit().putBoolean("hall", keptHall).apply();
            }
            if (world.rink.been != keptIce) {
                keptIce = world.rink.been;
                kept.edit().putBoolean("ice", keptIce).apply();
            }
            if (world.rink.invited != keptInvited) {
                keptInvited = world.rink.invited;
                kept.edit().putBoolean("invited", keptInvited).apply();
            }
            if (world.rink.played != keptPlayed) {
                keptPlayed = world.rink.played;
                kept.edit().putBoolean("played", keptPlayed).apply();
            }
            if (world.house.slept != keptSlept) {
                keptSlept = world.house.slept;
                kept.edit().putBoolean("slept", keptSlept).putInt("mood", world.mood).putFloat("rain", world.rain).putBoolean("thrown", render.thrown).apply();
            }
            if (world.hearts.total() != keptLikes && now - likesAt > 3000000000L) {
                keptLikes = world.hearts.total();
                likesAt = now;
                kept.edit().putLong("likes", keptLikes).putBoolean("done", world.tale.liked).apply();
            }
            sound.hear(render.sound, world);
        } catch (Throwable e) {
            fail(e);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (render.ready() && !render.dawned()) { if (e.getActionMasked() == MotionEvent.ACTION_DOWN) render.hurried = true; return true; }
        final int what = e.getActionMasked(), at = e.getActionIndex(), id = e.getPointerId(at);
        final float x, y;
        if (what == MotionEvent.ACTION_DOWN || what == MotionEvent.ACTION_POINTER_DOWN) {
            x = e.getX(at);
            y = e.getY(at);
            final int b = render.counter(x, y) ? 3 : render.button(x, y);
            if (b < 0 && finger < 0) finger = id;
            final boolean drives = b < 0 && finger == id, second = b < 0 && finger >= 0 && finger != id;
            queueEvent(new Runnable() {
                public void run() {
                    if (world.room.open) slate(x, y); else if (b >= 0) button(b); else if (render.bell(x, y)) world.bell.take(); else if (world.book.open) world.book.touch(render.leaf(x, y)); else if (drives && render.line(x, y)) world.heat.enough(); else if (drives && render.offer(x, y)) world.offer.take(); else if (drives && render.sign(x, y)) world.tale.again(); else if (second && render.offer(x, y)) world.offer.take(); else if (drives) world.press(x, y); else if (second) world.second();
                }
            });
        } else if (what == MotionEvent.ACTION_MOVE) {
            int i = e.findPointerIndex(finger);
            if (i < 0) return true;
            x = e.getX(i);
            y = e.getY(i);
            queueEvent(new Runnable() {
                public void run() { world.move(x, y); }
            });
        } else if (what == MotionEvent.ACTION_CANCEL || what == MotionEvent.ACTION_UP || what == MotionEvent.ACTION_POINTER_UP && id == finger) {
            finger = -1;
            queueEvent(new Runnable() {
                public void run() { world.lift(); }
            });
        }
        return true;
    }

    private static byte[] all(AssetManager assets, String name) throws IOException {
        InputStream in = assets.open(name);
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] part = new byte[8192];
        for (int n; (n = in.read(part)) > 0; ) b.write(part, 0, n);
        in.close();
        return b.toByteArray();
    }

    private void button(int b) {
        if (!render.ready() || trial != null) return;
        if (b == 3) {
            trial = new Trial(world, render, Float.isNaN(room) ? "" : String.format(java.util.Locale.ROOT, " (%.2f of what it bears)", room), probe.told());
            return;
        }
        if (b == 5) { world.cars.truck.cabin = !world.cars.truck.cabin; kept.edit().putBoolean("cabin", world.cars.truck.cabin).apply(); return; }
        if (b == 0) { world.release(); world.room.enter(); }
        else if (b == 1) { if (world.wheeled()) world.cars.truck.off(); else if (world.cars != null && world.cars.fare.on()) world.cars.fare.off(); else if (world.house.sits) world.house.rise(); else world.onFoot(!world.foot); }
        else if (b == 4) render.placed = !render.placed;
        else world.tale.button();
        keep();
    }

    /** The slate touched: what stands there is done; off it, back out. */
    private void slate(float x, float y) {
        if (world.room.in < 1f) return;
        int k = render.row(x, y);
        if (world.room.about) { world.room.about = false; return; }
        if (k == -2) { world.room.leave(); return; }
        if (world.room.levels) {
            if (k < 0 || k >= Room.ALL) return;
            if (k == Room.LEVEL_BACK) { world.room.levels = false; return; }
            world.room.leave();
            world.tale.jump(k);
            keep();
            return;
        }
        int[] rows = Room.rows(world.tale);
        if (k < 0 || k >= rows.length) return;
        switch (rows[k]) {
            case Room.GO_ON: world.room.leave(); break;
            case Room.ABOUT: world.room.about = true; break;
            case Room.HOUSE: world.room.leave(); world.tale.homeward(); break;
            case Room.RINK: world.room.leave(); world.rink.visit(); break;
            case Room.LEVELS: world.room.levels = true; break;
            case Room.SKIP: world.room.leave(); world.tale.button(); break;
            case Room.JOURNAL: write(); home.send(); break;
            case Room.WEATHER: world.mood(World.AFTER[world.mood]); break;
            case Room.SOUND: render.sound = !render.sound; break;
            case Room.PUDDLES: render.thrown = !render.thrown; break;
            case Room.PICTURE: render.quality((render.quality + 1) % 3); break;
            default: nextTongue();
        }
        keep();
    }

    private void keep() {
        last = 0;
        kept.edit().putInt("mood", world.mood).putFloat("rain", world.rain).putBoolean("thrown", render.thrown).putInt("quality", render.quality).putBoolean("sound", render.sound).putBoolean("placed", render.placed).putString("tongue", tongue).putLong("likes", world.hearts.total()).putBoolean("done", world.tale.liked).apply();
    }
}
