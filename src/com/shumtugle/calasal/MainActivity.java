package com.shumtugle.calasal;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;

/** The one screen: the ride, over all of it. */
public final class MainActivity extends Activity {
    private ShoreView view;
    /** The journal of this time, and of the time before. */
    static final String NOW = "journal.txt", BEFORE = "journal-before.txt";

    private String read(String name) {
        java.io.File f = new java.io.File(getFilesDir(), name);
        if (!f.exists()) return "";
        try (java.io.RandomAccessFile r = new java.io.RandomAccessFile(f, "r")) {
            // of a long one, its end
            long n = r.length(), from = Math.max(0, n - 1500000L);
            byte[] b = new byte[(int) (n - from)];
            r.seek(from);
            r.readFully(b);
            return new String(b, "UTF-8");
        } catch (java.io.IOException e) { return ""; }
    }

    /** The journal as a file: among the phone's downloads, and on to whoever it is given to. */
    void send() {
        runOnUiThread(new Runnable() {
            public void run() {
                String all = "Calasal " + World.VERSION + "\n" + Build.MODEL + ", Android " + Build.VERSION.RELEASE + "\n\n---- the time before ----\n" + read(BEFORE) + "\n---- this time ----\n" + read(NOW);
                String name = "Calasal-" + World.VERSION + "-" + new java.text.SimpleDateFormat("yyyy-MM-dd-HHmm", java.util.Locale.ROOT).format(new java.util.Date()) + ".txt";
                android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain");
                android.net.Uri u = null;
                if (Build.VERSION.SDK_INT >= 29) try {
                    android.content.ContentValues v = new android.content.ContentValues();
                    v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                    v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                    u = getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (u != null) try (java.io.OutputStream o = getContentResolver().openOutputStream(u)) { o.write(all.getBytes("UTF-8")); }
                } catch (Exception e) { u = null; }
                if (u != null) i.putExtra(android.content.Intent.EXTRA_STREAM, u).addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION).setClipData(android.content.ClipData.newRawUri("", u));
                else i.putExtra(android.content.Intent.EXTRA_TEXT, all.substring(Math.max(0, all.length() - 90000)));
                try { startActivity(android.content.Intent.createChooser(i, name)); } catch (RuntimeException e) { android.widget.Toast.makeText(MainActivity.this, name, android.widget.Toast.LENGTH_LONG).show(); }
            }
        });
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        java.io.File now = new java.io.File(getFilesDir(), NOW);
        if (now.exists()) now.renameTo(new java.io.File(getFilesDir(), BEFORE));
        view = new ShoreView(this);
        setContentView(view);
    }

    /** What went wrong in the drawing, in words that can be copied, instead of a closed app. */
    void fault(final String what) {
        runOnUiThread(new Runnable() {
            public void run() {
                android.widget.LinearLayout l = new android.widget.LinearLayout(MainActivity.this);
                l.setOrientation(android.widget.LinearLayout.VERTICAL);
                TextView t = new TextView(MainActivity.this);
                t.setText(what);
                t.setTextIsSelectable(true);
                t.setTextColor(0xFFE8E2DE);
                int p = (int) (20 * getResources().getDisplayMetrics().density);
                t.setPadding(p, p * 3, p, p);
                ScrollView s = new ScrollView(MainActivity.this);
                s.setBackgroundColor(0xFF101418);
                // the file with all of it, and another beginning
                android.widget.Button give = new android.widget.Button(MainActivity.this), anew = new android.widget.Button(MainActivity.this);
                give.setText(Lang.say("slate.journal"));
                give.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { send(); } });
                anew.setText(Lang.say("fault.anew"));
                anew.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { startActivity(android.content.Intent.makeRestartActivityTask(getComponentName())); Runtime.getRuntime().exit(0); } });
                l.setPadding(p, p * 3, p, p);
                t.setPadding(0, p, 0, p);
                l.addView(give);
                l.addView(anew);
                l.addView(t);
                s.addView(l);
                setContentView(s);
            }
        });
    }

    /** The trial's findings, to be read and copied. */
    void tell(final String what) {
        runOnUiThread(new Runnable() {
            public void run() {
                if (isFinishing()) return;
                TextView t = new TextView(MainActivity.this);
                t.setText(what);
                t.setTextIsSelectable(true);
                t.setTypeface(android.graphics.Typeface.MONOSPACE);
                t.setTextSize(11f);
                int p = (int) (16 * getResources().getDisplayMetrics().density);
                t.setPadding(p, p, p, p);
                ScrollView s = new ScrollView(MainActivity.this);
                s.addView(t);
                new android.app.AlertDialog.Builder(MainActivity.this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setView(s)
                        .setPositiveButton(android.R.string.copy, new android.content.DialogInterface.OnClickListener() {
                            public void onClick(android.content.DialogInterface d, int which) {
                                android.content.ClipboardManager c = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                                if (c != null) c.setPrimaryClip(android.content.ClipData.newPlainText("trial", what));
                            }
                        }).setNegativeButton(android.R.string.cancel, null).show();
            }
        });
    }

    @Override
    public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (has) bare();
    }

    private void bare() {
        View d = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = d.getWindowInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    /** Back is into the room behind the brow, and out of it; the game is left by the way home. */
    @Override
    public void onBackPressed() { view.back(); }

    @Override
    protected void onResume() {
        super.onResume();
        view.onResume();
    }

    @Override
    protected void onPause() {
        view.onPause();
        super.onPause();
    }
}
