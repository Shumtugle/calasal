package com.shumtugle.calasal;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/** Writes on the stand, with whatever type the computer has; on the slate, with the very chalk the phone writes with. */
final class Pen implements Letters {
    private static Font chalk;

    /** Out of the same file as on the phone; -Dchalk=FILE tries another. */
    private static Font chalk() {
        if (chalk == null) try {
            java.util.HashMap<java.awt.font.TextAttribute, Object> m = new java.util.HashMap<java.awt.font.TextAttribute, Object>();
            m.put(java.awt.font.TextAttribute.KERNING, java.awt.font.TextAttribute.KERNING_ON);
            m.put(java.awt.font.TextAttribute.LIGATURES, java.awt.font.TextAttribute.LIGATURES_ON);
            chalk = Font.createFont(Font.TRUETYPE_FONT, new java.io.File(System.getProperty("chalk", "assets/chalk.ttf"))).deriveFont(m);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return chalk;
    }

    @Override
    public Page write(String s, float size, int wide, int hand, boolean middle) {
        Font f = new Font(hand == BOOK || hand == PRINT || hand == PEN ? Font.SERIF : Font.SANS_SERIF, hand == BOLD ? Font.BOLD : hand == PEN ? Font.ITALIC : Font.PLAIN, 1).deriveFont(size);
        if (hand == HAND) f = chalk().deriveFont(size);
        if (hand == BOOK) {
            java.util.HashMap<java.awt.font.TextAttribute, Object> m = new java.util.HashMap<java.awt.font.TextAttribute, Object>();
            m.put(java.awt.font.TextAttribute.TRACKING, 0.22f);
            f = f.deriveFont(m);
        }
        FontMetrics q = new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_GRAY).createGraphics().getFontMetrics(f);
        ArrayList<String> rows = new ArrayList<String>();
        for (String p : s.split("\n", -1)) {
            String l = "";
            for (String word : p.split(" ")) {
                String t = l.isEmpty() ? word : l + " " + word;
                if (q.stringWidth(t) > wide && !l.isEmpty()) { rows.add(l); l = word; } else l = t;
            }
            rows.add(l);
        }
        int row = Math.round(size * (hand == PLAIN ? 1.45f : 1.38f)), h = row * rows.size();
        BufferedImage b = new BufferedImage(wide, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(f);
        g.setColor(Color.WHITE);
        for (int i = 0; i < rows.size(); i++) g.drawString(rows.get(i), middle ? (wide - q.stringWidth(rows.get(i))) / 2f : 0f, row * i + size);
        return new Page(wide, h, rows.size(), ((java.awt.image.DataBufferByte) b.getRaster().getDataBuffer()).getData().clone());
    }
}
