package com.shumtugle.calasal;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

/** Written with the phone's own type. */
final class PhoneLetters implements Letters {
    private static boolean plain(String s) {
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) > 0x24F && s.charAt(i) != 0x2019) return false;
        return true;
    }

    @Override
    public Page write(String s, float size, int wide, int hand, boolean middle) {
        TextPaint p = new TextPaint(TextPaint.ANTI_ALIAS_FLAG | TextPaint.SUBPIXEL_TEXT_FLAG);
        p.setTextSize(size);
        p.setColor(0xFFFFFFFF);
        p.setTypeface(hand == BOOK ? Typeface.create(Typeface.SERIF, Typeface.NORMAL) : hand == BOLD ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.create("sans-serif", Typeface.NORMAL));
        if (hand == BOOK) p.setLetterSpacing(0.22f);
        if (hand == PRINT || hand == PEN) p.setTypeface(Typeface.create(Typeface.SERIF, hand == PEN ? Typeface.ITALIC : Typeface.NORMAL));
        if (hand == HAND) {
            // a hand with chalk: the phone's easy type where it has one for these letters
            p.setTypeface(Typeface.create(plain(s) ? "casual" : "sans-serif-light", Typeface.NORMAL));
            p.setFakeBoldText(true);
        }
        StaticLayout l = StaticLayout.Builder.obtain(s, 0, s.length(), p, wide).setAlignment(middle ? Layout.Alignment.ALIGN_CENTER : Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.18f).setIncludePad(false).build();
        int h = Math.max(1, l.getHeight());
        Bitmap b = Bitmap.createBitmap(wide, h, Bitmap.Config.ARGB_8888);
        l.draw(new Canvas(b));
        int[] c = new int[wide * h];
        b.getPixels(c, 0, wide, 0, 0, wide, h);
        b.recycle();
        byte[] ink = new byte[c.length];
        for (int i = 0; i < c.length; i++) ink[i] = (byte) (c[i] >>> 24);
        return new Page(wide, h, l.getLineCount(), ink);
    }
}
