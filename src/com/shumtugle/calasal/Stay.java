package com.shumtugle.calasal;

/**
 * Where one was last, as one went about with nothing on hand: one did not go there for nothing, and
 * that is where one is when one comes back. In the midst of a job nothing is kept: that one begins
 * again, and whoever left it finds himself where he was before it.
 */
final class Stay {
    private static final int FOOT = 0, MACHINE = 1, PICKUP = 2, SOFA = 3;
    private final World w;

    Stay(World w) { this.w = w; }

    /** The place now, in a line to be kept; null, it is not one to come back to. */
    String take() {
        if (w.tale.step != Prologue.OVER || !w.tale.free() || w.tale.cam != null || w.busy() || w.rink.on || w.comic.open || w.cars != null && w.cars.fare.on()) return null;
        float x = w.x, y = w.y, z = w.z, yaw = w.yaw;
        int how = w.house.sits ? SOFA : w.wheeled() ? PICKUP : w.foot ? FOOT : MACHINE;
        if (how == FOOT && w.feet.state != Foot.GROUND) return null;
        if (how == PICKUP) {
            Cars.Car c = w.cars.truck.car;
            if (!w.cars.truck.drives()) return null;
            x = c.x;
            y = c.y;
            z = c.z;
            yaw = c.yaw;
        }
        return how + " " + tenth(x) + " " + tenth(y) + " " + tenth(z) + " " + tenth(yaw) + " " + w.mood;
    }

    private static float tenth(float v) { return Math.round(v * 10f) / 10f; }

    /** There again. False, it is no place to stand on any more, or there is none. */
    boolean back(String s) {
        if (s == null) return false;
        String[] c = s.split(" ");
        if (c.length != 6) return false;
        int how, mood;
        float x, y, z, yaw;
        try {
            how = Integer.parseInt(c[0]);
            x = Float.parseFloat(c[1]);
            y = Float.parseFloat(c[2]);
            z = Float.parseFloat(c[3]);
            yaw = Float.parseFloat(c[4]);
            mood = Integer.parseInt(c[5]);
        } catch (NumberFormatException e) { return false; }
        if (!(Ways.open(x, z) > 0.3f) || !(Math.abs(yaw) < 1e4f)) return false;
        float g = Solid.floor(x, z, y + 0.6f);
        if (how == FOOT && (Math.abs(g - y) > 0.8f || Solid.inside(x, z, g + 0.6f, g + 2f))) return false;
        if (how == PICKUP && (w.cars == null || !w.glass.done || Math.abs(g - y) > 1f)) return false;
        if (how == MACHINE && Land.ground(x, z) > 0.5f) return false;
        if (how == SOFA && !w.tale.rode) return false;
        if (mood >= 0 && mood < World.MOODS && mood != w.mood) w.mood(mood);
        if (how == SOFA) { w.house.put(true); return true; }
        w.house.sits = false;
        w.foot = how != MACHINE;
        if (how == PICKUP) {
            // by its door: one gets in again if one likes
            w.cars.truck.put(x, z, yaw);
            x -= 2.4f * M4.cos(yaw);
            z -= 2.4f * M4.sin(yaw);
        }
        w.put(x, z, yaw);
        if (w.foot) {
            w.y = Solid.floor(x, z, y + 0.6f);
            w.feet.place();
        }
        w.eye.cut();
        return true;
    }
}
