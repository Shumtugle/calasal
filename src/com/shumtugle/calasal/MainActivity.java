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

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        view = new ShoreView(this);
        setContentView(view);
    }

    /** What went wrong in the drawing, in words that can be copied, instead of a closed app. */
    void fault(final String what) {
        runOnUiThread(new Runnable() {
            public void run() {
                TextView t = new TextView(MainActivity.this);
                t.setText(what);
                t.setTextIsSelectable(true);
                t.setTextColor(0xFFE8E2DE);
                int p = (int) (20 * getResources().getDisplayMetrics().density);
                t.setPadding(p, p * 3, p, p);
                ScrollView s = new ScrollView(MainActivity.this);
                s.setBackgroundColor(0xFF101418);
                s.addView(t);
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
