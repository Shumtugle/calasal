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
    private final Place place = new Place();
    private final Render render;
    private final Sound sound = new Sound();
    private final SharedPreferences kept;
    private long last, counted;
    private int frames, finger = -1;
    private boolean broken;
    private Trial trial;
    private boolean told;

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
        String en = null, own = null;
        try { en = new String(all(assets, "lang/en.txt"), "UTF-8"); } catch (IOException e) { throw new RuntimeException(e); }
        android.os.LocaleList ls = home.getResources().getConfiguration().getLocales();
        for (int i = 0; i < ls.size() && own == null; i++) {
            if (ls.get(i).getLanguage().equals("en")) break;
            try { own = new String(all(assets, "lang/" + ls.get(i).getLanguage() + ".txt"), "UTF-8"); } catch (IOException e) { own = null; }
        }
        Lang.read(en, own);
        render.letters = new PhoneLetters();
        try {
            place.moves = Moves.read(all(assets, "moves.bin"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        world.stand(20f, -9f, 0.7f, 14f, -13.5f, -0.9f);
        render.quality = kept.getInt("quality", 2);
        render.sound = kept.getBoolean("sound", true);
        int m = kept.getInt("mood", World.EVENING);
        world.mood(m < 0 || m >= World.MOODS ? World.EVENING : m);
        if (!kept.getBoolean("told", false)) world.tale.begin();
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

    private void fail(Throwable e) {
        broken = true;
        java.io.StringWriter w = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(w));
        home.fault("Calasal " + World.VERSION + "\n" + android.os.Build.MODEL + ", Android " + android.os.Build.VERSION.RELEASE + "\n\n" + w);
    }

    @Override
    public void onResume() {
        super.onResume();
        sound.start();
    }

    @Override
    public void onPause() {
        sound.stop();
        super.onPause();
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
        // sixty even frames, not a ragged hundred
        if (android.os.Build.VERSION.SDK_INT >= 30) getHolder().getSurface().setFrameRate(60f, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (broken) return;
        try {
            if (!render.ready()) {
                render.waiting(render.prepare());
                return;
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
            long now = System.nanoTime();
            float dt = last == 0 ? 1f / 60f : (now - last) / 1e9f;
            last = now;
            frames++;
            if (now - counted > 500000000L) {
                render.fps = Math.round(frames * 1e9f / (now - counted));
                counted = now;
                frames = 0;
            }
            if (dt < 0.2f) render.pace(dt);
            dt = Math.min(dt, 0.05f);
            world.update(dt);
            render.frame(dt);
            if (!told && world.tale.step == Prologue.OVER) {
                told = true;
                kept.edit().putBoolean("told", true).apply();
            }
            sound.hear(render.sound, world);
        } catch (Throwable e) {
            fail(e);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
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
                    if (b >= 0) button(b); else if (drives) world.press(x, y); else if (second) world.jump();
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
                public void run() { world.release(); }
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
            trial = new Trial(world, render);
            return;
        }
        if (b == 0 && world.tale.step != Prologue.OVER) return;
        if (b == 0) world.mood(World.AFTER[world.mood]);
        else if (b == 1) render.quality((render.quality + 1) % 3);
        else if (b == 4) world.onFoot(!world.foot);
        else if (b == 5) world.tale.button();
        else render.sound = !render.sound;
        last = 0;
        kept.edit().putInt("mood", world.mood).putInt("quality", render.quality).putBoolean("sound", render.sound).apply();
    }
}
