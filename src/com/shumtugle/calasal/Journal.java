package com.shumtugle.calasal;

/**
 * What happens in the game, a line for each thing, with the time and the place: for whoever builds
 * it to see afterwards what whoever plays it saw. A walk leaves a line every few seconds; a step of
 * the story, a job, a ride, a leap, a sign shown or touched, a line each; and one wherever the finger
 * says go and the brum does not. Nothing of the phone's owner is in it.
 */
final class Journal {
    private static final String[] HOURS = {"evening", "day", "storm", "night", "morning"};
    private static final String[] STEPS = {"title", "film", "call", "to the puppy", "back with it", "ashore", "to the vets", "meeting", "given", "free", "pickup calls", "ride home", "at the house", "first morning", "out of the window"};
    private static final String[] STATES = {"on foot", "in the air", "swims", "climbs", "in a lift", "sits"};
    private static final String[] RUNS = {"away", "runs", "struck", "sits", "rises", "walks off", "falls", "lies", "stands in its place"};
    private static final String[] SIGNS = {"puppy", "machine", "shore", "ladder", "pickup", "lift", "sofa", "hours", "house", "window", "board", "mallet", "again", "lit board", "dead board", "bench", "sheet", "crest", "book", "wheel", "lamp", "crate", "puck", "gate", "24", "25", "26", "27", "28", "desk", "tile", "bell", "hall", "board"};
    private static final int KEPT = 60;
    private final World w;
    /** How fast it is drawn, how large, how hot the phone is; told from outside. */
    int fps, percent, heat = -1;
    private final StringBuilder fresh = new StringBuilder();
    private final java.util.ArrayDeque<String> tail = new java.util.ArrayDeque<String>();
    private float clock, next, stillT, lastX, lastZ, air, slowT;
    private int step = -1, state = -1, mood = -1, sign = -1, phase = -1, burns;
    private boolean rides, in, sits, open, on, stuck, slow, hot;
    private String card, hint;
    private final int[] each = new int[Hunt.MANY];
    private final long begun = System.currentTimeMillis();

    Journal(World w) { this.w = w; }

    /** The name of an hour, by its number; of one there is no name for, the number. */
    static String hour(int m) { return of(HOURS, m); }

    private static String of(String[] a, int i) { return i >= 0 && i < a.length ? a[i] : "" + i; }

    private static String at(float x, float y, float z) { return "X " + Math.round(-x) + " Z " + Math.round(z) + " H " + Math.round(y); }

    /** One thing more, with when and where. */
    void say(String what) {
        String l = String.format(java.util.Locale.ROOT, "%tT %6.1f  %-22s %s\n", begun + (long) (clock * 1000f), clock, at(w.x, w.y, w.z), what);
        synchronized (fresh) {
            fresh.append(l);
            tail.addLast(l);
            if (tail.size() > KEPT) tail.removeFirst();
        }
    }

    /** What has been written since this was last asked. */
    String take() {
        synchronized (fresh) {
            String s = fresh.toString();
            fresh.setLength(0);
            return s;
        }
    }

    /** The last lines of it. */
    String end() {
        StringBuilder b = new StringBuilder();
        synchronized (fresh) { for (String s : tail) b.append(s); }
        return b.toString();
    }

    void update(float dt) {
        clock += dt;
        Prologue t = w.tale;
        if (t.step != step) { step = t.step; say("story: " + of(STEPS, step)); }
        if (w.mood != mood) { mood = w.mood; say("hour: " + hour(mood)); }
        if (w.room.open != open) { open = w.room.open; say(open ? "pause" : "goes on"); }
        if (open) return;
        String c = t.card();
        if (c != card && (c == null || !c.equals(card))) { card = c; if (c != null) say("card: " + c); }
        String h = t.lined;
        if (h != hint && (h == null || !h.equals(hint))) { hint = h; if (h != null) say("line: " + h); }
        int s = w.foot ? w.feet.state : -2;
        if (s != state) {
            // a hop is not worth a line; a flight is, when it ends
            if (state == Foot.AIR && air > 1.6f) say(String.format(java.util.Locale.ROOT, "down after %.1f s in the air", air));
            if (s != Foot.AIR && !(state == Foot.AIR && s == Foot.GROUND) && state != -1) say(s == -2 ? "on the water scooter" : of(STATES, s));
            state = s;
            air = 0f;
        }
        if (s == Foot.AIR) air += dt;
        boolean r = w.cars != null && w.cars.fare.on() && w.cars.fare.car != null;
        if (r != rides) { rides = r; say(r ? "gets up on a pickup" : "gets off the pickup"); }
        if (w.house.in() != in) { in = w.house.in(); say(in ? "in at the house's door" : "out of the house"); }
        if (w.house.sits != sits) { sits = w.house.sits; say(sits ? "on the sofa" : "up from the sofa"); }
        if (w.offer.what != sign) { sign = w.offer.what; if (sign >= 0) say("sign: " + of(SIGNS, sign)); }
        if (w.heat.over != hot) { hot = w.heat.over; say(hot ? "overheated" : "cool again"); }
        hunted();
        held(dt);
        // slow for a while: where, and in what
        slowT = fps > 0 && fps < 27 ? slowT + dt : 0f;
        if (slowT > 1.5f && !slow) { slow = true; say("slow: " + fps + " fps at " + percent + "%"); }
        if (slowT == 0f && fps > 40) slow = false;
        if ((next -= dt) < 0f) {
            next = 5f;
            say(String.format(java.util.Locale.ROOT, ". %s %.1f m/s to %d, %d fps %d%%%s", s == -2 ? "scooter" : w.wheeled() ? "drives" : r ? "rides" : of(STATES, s), r ? w.cars.fare.car.v : w.speed, Math.floorMod(Math.round((float) Math.toDegrees(w.yaw)), 360), fps, percent, heat > 0 ? " heat " + heat : ""));
        }
    }

    private void hunted() {
        Hunt u = w.hunt;
        if (u.phase != phase) {
            phase = u.phase;
            say("job: " + (phase == Hunt.NONE ? u.done ? "over, done" : "none" : phase == Hunt.CALL ? "the runaways, called" : phase == Hunt.ERRAND ? "to the workshop" : phase == Hunt.TRIP ? "taken there by the one on duty" : phase == Hunt.BREAKS ? "the last one breaks out" : phase == Hunt.ON ? "after them" : phase == Hunt.LAST ? "the last one struck" : "its end"));
        }
        if (phase == Hunt.NONE || u.all == null) return;
        for (int i = 0; i < Hunt.MANY; i++) {
            Runaway a = u.all[i];
            int now = a.waits && a.state == Runaway.RUNS ? 100 : a.state;
            if (now != each[i]) {
                each[i] = now;
                say("runaway " + (i + 1) + " " + (now == 100 ? "waits" : of(RUNS, now)) + " at " + at(a.x, a.y, a.z) + ", " + Math.round((float) Math.hypot(a.x - w.x, a.z - w.z)) + " m off, heat " + Math.round(a.hot * 100f) + "%, caught " + u.caught());
            }
        }
    }

    /** The finger says go and nothing comes of it: against what. */
    private void held(float dt) {
        boolean go = w.down && w.foot && w.tale.free() && w.feet.state == Foot.GROUND;
        float dx = w.x - lastX, dz = w.z - lastZ;
        if (!go || dx * dx + dz * dz > 0.7f * 0.7f) {
            stillT = 0f;
            lastX = w.x;
            lastZ = w.z;
            stuck = false;
            return;
        }
        stillT += dt;
        if (stillT > 1.6f && !stuck) {
            stuck = true;
            float ax = w.x + M4.sin(w.yaw) * 1.6f, az = w.z - M4.cos(w.yaw) * 1.6f;
            boolean wall = Solid.inside(ax, az, w.y + 0.6f, w.y + 2f);
            say("held, and does not move: " + (wall ? "a wall" : Ways.open(ax, az) < 3f ? "the edge of what is built" : "no wall there") + ", facing " + Math.floorMod(Math.round((float) Math.toDegrees(w.yaw)), 360));
        }
    }
}
