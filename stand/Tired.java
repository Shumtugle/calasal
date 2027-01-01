package com.shumtugle.calasal;

/**
 * One who never went to bed: the first night at home skipped, each job called by the bell, one after
 * another. While a job is on, its own sign leads, never the house's; and by the signs alone one comes
 * from the terrace at home to the sheets, and to the concert hall.
 */
public final class Tired {
    private static World w;
    private static final float[] to = new float[3];

    /** Toward the sign, or by what is offered in its place; never a leap. */
    private static void steer() {
        int g = w.tale.goal(to);
        if (g < 0 && w.offer.what >= 0 && !w.feet.led()) { w.lift(); w.offer.take(); return; }
        if (g < 0 || w.feet.led() || w.feet.state == Foot.LIFT) { w.lift(); return; }
        if (!w.down) w.press(500f, 1500f);
        float turn = (float) Math.IEEEremainder(Math.atan2(to[0] - w.x, -(to[2] - w.z)) - w.yaw, 2 * Math.PI);
        w.yaw += Math.max(-0.08f, Math.min(0.08f, turn));
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.glass.bring(p.runners);
        w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.rink.invited = w.rink.been = w.tale.home = w.tale.rode = w.hunt.done = true; w.tale.pup.away = true; w.tale.step = Prologue.OVER;
        float[] o = new float[3];
        int good = 0, all = 0;
        String[] name = {"hunt", "ice", "folder", "glass", "hall"};
        for (int job = Bell.FOLDER; job <= Bell.HALL; job++) for (int from = 0; from < 3; from++) {
            w.folder.done = job > Bell.FOLDER; w.glass.done = job > Bell.GLASS; w.recital.done = false;
            w.house.slept = w.tale.homing = w.house.sits = false;
            // on the terrace; down in the street before the house; on the sofa
            if (from == 2) { w.house.slept = true; w.house.put(true); } else if (from == 0) { w.put(Loft.base.wx(1.6f, 4.6f), Loft.base.wz(1.6f, 4.6f), 0f); w.y = Loft.lot.floor + 0.02f; } else { w.put(Loft.base.wx(Loft.base.wide * 0.5f, -5f), Loft.base.wz(Loft.base.wide * 0.5f, -5f), 0f); w.y = Solid.floor(w.x, w.z, Loft.base.floor + 2f) + 0.02f; }
            if (from < 2) w.feet.place();
            for (int i = 0; i < 30; i++) w.update(1 / 60f);
            boolean home = from == 2 ? w.house.sits : w.tale.homebound();
            for (int i = 0; i < 60 * 20 && !w.busy(); i++) { w.update(1 / 60f); if (w.bell.shown > 0.9f) w.bell.take(); }
            boolean called = w.busy();
            int f = 0, wrong = 0, signs = 0, held = 0;
            for (; f < 60 * 240; f++) {
                if (w.folder.held() || w.glass.phase == Glass.CALL || w.recital.phase == Recital.CALL) { w.update(1 / 60f); if (++held % 40 == 39) w.tale.touch(); continue; }
                int g = w.tale.goal(o);
                if (g == 8) wrong++; else if (g >= 0) signs++;
                if (job == Bell.FOLDER && w.folder.brought() > 0 || w.glass.phase == Glass.LOAD || job == Bell.HALL && w.recital.phase == Recital.DARK || !w.busy()) break;
                steer();
                w.update(1 / 60f);
            }
            w.lift();
            boolean there = job == Bell.FOLDER ? w.folder.brought() > 0 : job == Bell.GLASS ? w.glass.phase == Glass.LOAD : w.recital.phase == Recital.DARK, ok = home && called && wrong == 0 && there;
            System.out.printf("%s from the %s: so before %s, called %s, home's sign in it %d, its own %d, there %s after %.0f s%n", name[job], from == 0 ? "terrace" : from == 1 ? "street" : "sofa", home, called, wrong, signs, there, (f - held) / 60f);
            if (!there) System.out.printf("  stood at %.0f %.1f %.0f, the hall %.0f, goal %d at %.0f %.1f %.0f%n", w.x, w.y, w.z, Math.hypot(Odeon.lot.mx - w.x, Odeon.lot.mz - w.z), w.tale.goal(o), o[0], o[1], o[2]);
            all++;
            if (ok) good++;
            if (w.folder.on()) w.folder.skip();
            if (w.glass.on()) w.glass.skip();
            if (w.recital.on()) w.recital.skip();
        }
        System.out.println("the hall's door: X " + Math.round(-Odeon.lot.wx(Odeon.DOOR, 1f)) + " Z " + Math.round(Odeon.lot.wz(Odeon.DOOR, 1f)) + ", the house: X " + Math.round(-Loft.base.mx) + " Z " + Math.round(Loft.base.mz));
        System.out.println(good + "/" + all);
    }
}
