package com.shumtugle.calasal;

/** Whoever can write: words into a picture of how much ink there is in each dot. */
interface Letters {
    int PLAIN = 0, BOLD = 1, BOOK = 2, HAND = 3, PRINT = 4, PEN = 5;

    final class Page {
        final int w, h, rows;
        final byte[] ink;

        Page(int w, int h, int rows, byte[] ink) {
            this.w = w;
            this.h = h;
            this.rows = rows;
            this.ink = ink;
        }
    }

    /** These words so large (dots high), in lines no wider than so, each in the middle or from the left. */
    Page write(String s, float size, int wide, int hand, boolean middle);
}
