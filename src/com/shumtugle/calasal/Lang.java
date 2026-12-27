package com.shumtugle.calasal;

import java.util.HashMap;

/** The words on the screen, by name, in the language of the phone if there is a file of it, else in English. */
final class Lang {
    private static final HashMap<String, String> WORDS = new HashMap<String, String>();

    private Lang() { }

    /** Reads files of words, the later over the earlier: a line each, name=words, "|" a new line; null is no file. */
    static void read(String... files) {
        WORDS.clear();
        for (String f : files) {
            if (f == null) continue;
            for (String l : f.split("\n")) {
                int e = l.indexOf('=');
                if (e > 0 && l.charAt(0) != '#') WORDS.put(l.substring(0, e).trim(), l.substring(e + 1).trim().replace('|', '\n'));
            }
        }
    }

    static String say(String name) {
        String s = WORDS.get(name);
        return s == null ? "" : s;
    }
}
