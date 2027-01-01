package com.shumtugle.calasal;

import static android.opengl.GLES30.*;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

/**
 * The stand: the game's own renderer on a computer. Plays a scene file and saves the frames asked for.
 *
 *   put x z yaw            sets the machine down (yaw in degrees, 0 to sea)
 *   run seconds sx sy      the finger held so far aside and down (0 0: gas, straight on)
 *   rest seconds           no finger
 *   wet f     thrown 0/1  how wet the streets are; whether they show what stands by them
 *   mood n    quality n    the weather; the picture's quality
 *   again                  the drawing surface lost and made anew
 *   trial                  the phone's own trial, here
 *   shot name              a frame
 *   film seconds sx sy     as run, every frame at 24 a second saved as film-0000.jpg and on
 */
public final class Stand {
    private static boolean housed;

    public static void main(String[] a) throws Exception {
        int w = Integer.parseInt(a[0]), h = Integer.parseInt(a[1]);
        final String assets = a[2];
        File out = new File(a[4]);
        out.mkdirs();
        open(w, h);
        World world = new World();
        Place place = new Place();
        long t0 = System.nanoTime();
        place.moves = Moves.read(Files.readAllBytes(new File(assets, "../moves.bin").toPath()));
        place.build();
        System.out.printf("place %.1fs; triangles: town %d rocks %d land %d body %d bar %d palm %dx%d bush %dx%d tuft %dx%d%n", (System.nanoTime() - t0) / 1e9, place.town.count / 3, place.rocks.count / 3,
                place.land.count / 3, place.body.count / 3, place.bar.count / 3, place.palm[0].count / 3, (place.palms[0].length + place.palms[1].length + place.palms[2].length) / 8,
                place.bush.count / 3, place.bushes.length / 8, place.tuft.count / 3, place.tufts.length / 8);
        Render r = new Render(world, place, new Program.Files() {
            public String read(String name) {
                try { return new String(Files.readAllBytes(new File(assets, name).toPath()), "UTF-8"); } catch (Exception e) { throw new RuntimeException(e); }
            }
        });
        final String lang = System.getProperty("lang", "ru");
        Lang.read(new String(Files.readAllBytes(new File(assets, "../lang/en.txt").toPath()), "UTF-8"), lang.equals("en") ? null : new String(Files.readAllBytes(new File(assets, "../lang/" + lang + ".txt").toPath()), "UTF-8"));
        r.letters = new Pen();
        r.created();
        r.screen(w, h);
        r.fps = 60;
        r.swift = 60f;
        r.patient = System.getProperty("patient", "yes").equals("yes");
        // the same way through as on the phone: a second thread with a context of its own
        if (System.getProperty("aside", "yes").equals("yes")) r.aside = new Beside(new Runnable() { public void run() { } });
        world.screen(w, h);
        while (!r.ready()) r.prepare();
        check("ready");
        System.out.printf("opening: programs %.1f s, place ready %.1f s (took %.1f), open %.1f s%n", r.programs, r.waited, r.built(), r.opened);
        float dt = 1f / 60f;
        for (String line : Files.readAllLines(new File(a[3]).toPath())) {
            String[] c = line.trim().split("\\s+");
            if (c[0].isEmpty() || c[0].startsWith("#")) continue;
            if (c[0].equals("haul")) {
                // haul S [WAIT]: on the machine in the storm, the puppy taken aboard, so far into that; before it, so many seconds more of weather
                world.tale.begin();
                while (world.tale.step < Prologue.GO) { if (world.tale.step >= Prologue.CALL) world.tale.touch(); world.update(1f / 60f); }
                for (int i = 0; c.length > 2 && i < 60 * f(c[2]); i++) world.update(1f / 60f);
                world.landing();
                world.update(1f / 60f);
                world.onFoot(false);
                Pup u = world.tale.pup;
                world.put(u.x + 3f, u.z + 2f, -0.6f);
                for (int i = 0; world.tale.step == Prologue.GO && i < 2000; i++) world.update(1f / 60f);
                for (int i = 0; i < 60 * f(c[1]); i++) world.update(1f / 60f);
            } else if (c[0].equals("back")) {
                // back HOME RODE SLEPT HUNT ICE FOLDER GLASS HALL: come back to with so much of it done, each 0 or 1
                boolean[] d = new boolean[9];
                for (int i = 1; i < c.length; i++) d[i] = c[i].equals("1");
                world.tale.step = Prologue.OVER;
                world.tale.home = d[1];
                world.tale.rode = d[2];
                world.house.slept = d[3];
                world.hunt.done = d[4];
                world.rink.been = world.rink.invited = d[5];
                world.folder.done = d[6];
                world.glass.done = d[7];
                world.recital.done = d[8];
                if (d[3]) world.house.put(true);
                world.tale.resume(null, true);
                world.update(1f / 60f);
            } else if (c[0].equals("bell")) {
                world.bell.take();
            } else if (c[0].equals("off")) {
                world.onFoot(true);
            } else if (c[0].equals("aloft")) {
                // aloft on|off: what tells of height; aloft bit K [FAR]: on a roof behind a loose bit; aloft push K; aloft gull K D UP TURN: an eye by one
                if (c[1].equals("on") || c[1].equals("off")) Aloft.on = c[1].equals("on");
                else if (c[1].equals("gull")) {
                    Gulls.One g = world.gulls.all[Integer.parseInt(c[2])];
                    float d = f(c[3]), q = (float) Math.toRadians(f(c[5])) + g.yaw;
                    world.held5 = new float[]{g.x + d * (float) Math.sin(q), g.y + f(c[4]), g.z - d * (float) Math.cos(q), q + 3.14159f, -(float) Math.atan2(f(c[4]), d)};
                    world.look5();
                } else if (c[1].equals("push")) world.aloft.toward(world.aloft.bits[Integer.parseInt(c[2])]);
                else {
                    Aloft.Bit b = world.aloft.bits[Integer.parseInt(c[2])];
                    float d = c.length > 3 ? f(c[3]) : 1.6f;
                    world.put(b.x - b.ox * d, b.z - b.oz * d, (float) Math.atan2(b.ox, -b.oz));
                    world.y = Solid.floor(world.x, world.z, b.y + 2f);
                    world.update(0.001f);
                }
            } else if (c[0].equals("put")) {
                world.x = f(c[1]); world.z = f(c[2]); world.yaw = (float) Math.toRadians(f(c[3]));
                world.vx = world.vy = world.vz = 0f;
                world.put(world.x, world.z, world.yaw);
            } else if (c[0].equals("duty")) {
                // duty METERS: Freedie in the bed, so far along the way
                world.tale.home = true;
                world.tale.pup.away = true;
                world.foot = true;
                world.tale.step = Prologue.RIDE;
                world.cars.update(0.001f);
                world.cars.duty.take();
                world.cars.duty.car.s = f(c[1]);
                world.cars.duty.car.v = 8f;
                world.update(0.02f);
                world.tale.t = 1f;
                world.tale.dark = 0f;
            } else if (c[0].equals("row")) {
                // row X Z TURN LOOK...: cars side by side toward the west, 3.4 m apart, each turned so; till the next step they stay
                world.cars.update(0.001f);
                for (int i = 4, n = 0; i < c.length; i++) {
                    int look = Integer.parseInt(c[i]);
                    Cars.Car car = world.cars.all[look == Cars.LOOKS ? Cars.MANY : n++];
                    car.look = look;
                    car.kind = Cars.KINDS[look][0];
                    car.x = f(c[1]) + 3.4f * (i - 4);
                    car.z = f(c[2]);
                    car.y = Land.drive(car.x, car.z);
                    car.yaw = (float) Math.toRadians(f(c[3]));
                    car.pitch = car.roll = car.dip = 0f;
                }
            } else if (c[0].equals("folk")) {
                // folk X Z TURN LOOK...: people side by side toward the west, 0.9 m apart
                for (int i = 4; i < c.length; i++) for (Crowd.One one : world.crowd.all) if (one.f.look == Crowd.LOOKS[Integer.parseInt(c[i])]) {
                    Folk who = one.f;
                    who.x = f(c[1]) + 0.9f * (i - 4);
                    who.z = f(c[2]);
                    who.y = Land.drive(who.x, who.z);
                    who.gone = who.slack = false;
                    double turn = Math.toRadians(f(c[3]));
                    who.holds = 0f;
                    one.open = 0f;
                    who.yaw = (float) turn;
                    who.pace = 0f;
                    who.live(0.4f, who.x + 5f * (float) Math.sin(turn), who.z - 5f * (float) Math.cos(turn));
                    break;
                }
            } else if (c[0].equals("fare")) {
                // fare RING METERS TURN: in the bed of a pickup so far along a ring, the eye turned so
                Cars.Car one = null;
                for (int i = 0; i < Cars.COUNT[Integer.parseInt(c[1])] && one == null; i++) if (world.cars.all[Cars.FROM[Integer.parseInt(c[1])] + i].kind == Carriage.PICKUP) one = world.cars.all[Cars.FROM[Integer.parseInt(c[1])] + i];
                world.foot = true;
                world.tale.home = world.tale.rode = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                one.s = f(c[2]);
                world.cars.place(one, 0.02f);
                world.put(one.x + 1.6f, one.z, 0f);
                world.feet.place();
                one.v = 0f;
                world.cars.fare.hail(one);
                for (int i = 0; i < 240; i++) world.update(1f / 60f);
                world.cars.fare.round = (float) Math.toRadians(f(c[3]));
                for (int i = 0; i < 90; i++) world.update(1f / 60f);
                System.out.println("in it: " + world.cars.fare.on() + " at " + one.s + " of " + one.ring.n);
            } else if (c[0].equals("home")) {
                // home 0: just within the door of the house; home 1: on its sofa; home U V: there, turned to the hearth
                world.tale.home = world.tale.rode = world.house.slept = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.tale.cam = null;
                world.house.put(c.length == 2 && c[1].equals("1"));
                if (c.length > 2) { world.x = House.x(f(c[1]), f(c[2])); world.z = House.z(f(c[1]), f(c[2])); if (c.length > 3) world.yaw = Loft.lot.yaw + (float) Math.toRadians(f(c[3])); world.feet.place(); world.eye.cut(); }
                world.update(0.02f);
            } else if (c[0].equals("cruise")) {
                // cruise LINE AT WAY: at the wheel of one's own, on a street, so far along it, up it (1) or down (-1); cruise go ASIDE UP SECONDS: the thumb held so (parts of its reach)
                Truck k = world.cars.truck;
                if (c[1].equals("go")) {
                    if (!world.down) world.press(w * 0.42f, h * 0.74f);
                    world.move(world.downX + f(c[2]) * k.hand(), world.downY - f(c[3]) * k.hand());
                    for (int i = 0; i < f(c[4]) * 60; i++) world.update(1f / 60f);
                } else if (c[1].equals("let")) {
                    world.release();
                    for (int i = 0; i < f(c[2]) * 60; i++) world.update(1f / 60f);
                } else {
                    world.held5 = null;
                    world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = world.glass.done = world.rink.been = true;
                    float[] q = new float[4];
                    int l = Integer.parseInt(c[1]);
                    float way = f(c[3]);
                    Ways.at(l, f(c[2]), q);
                    k.put(q[0] - way * 2.7f * q[3], q[1] + way * 2.7f * q[2], (float) Math.atan2(way * q[2], -way * q[3]));
                    k.cabin = true;
                    k.enter();
                }
                System.out.printf("  at %.0f %.0f, %.0f km/h, thuds %d%n", k.car.x, k.car.z, k.v * 3.6f, k.thuds);
            } else if (c[0].equals("council")) {
                // council in U V Y DEG: in the town hall, there in its frame, on a floor so high; council eye U Y V TU TY TV
                Lot at = Council.lot;
                if (c[1].equals("in")) {
                    world.held5 = null;
                    world.put(at.wx(f(c[2]), f(c[3])), at.wz(f(c[2]), f(c[3])), at.yaw + (float) Math.toRadians(f(c[5])));
                    world.y = at.floor + f(c[4]) + 0.02f;
                    world.feet.place();
                    world.eye.cut();
                    for (int i = 0; i < 60; i++) world.update(1f / 60f);
                } else {
                    float ex = at.wx(f(c[2]), f(c[4])), ez = at.wz(f(c[2]), f(c[4])), qx = at.wx(f(c[5]), f(c[7])) - ex, qz = at.wz(f(c[5]), f(c[7])) - ez;
                    world.held5 = new float[]{ex, at.floor + f(c[3]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[6]) - f(c[3]), Math.sqrt(qx * qx + qz * qz))};
                    world.look5();
                }
            } else if (c[0].equals("rink")) {
                // rink: before its doors; rink eye U Y V TU TY TV: the eye in its frame; rink in V: within, so deep; rink on S: on the ice for so long; rink auto S: a robot plays; rink to A B S; rink drag X0 Y0 X1 Y1 S
                Rink k = world.rink;
                if (c.length > 1 && c[1].equals("call")) {
                    // rink call S: the five are caught, the town calls to the ice; so far into it
                    world.tale.home = world.tale.rode = world.hunt.done = true;
                    world.tale.pup.away = true;
                    world.tale.step = Prologue.OVER;
                    world.foot = true;
                    if (!k.called) k.call();
                    for (int i = 0; i < f(c[2]) * 60; i++) { world.update(1f / 60f); if (world.comic.take || i % 20 == 0) r.frame(1f / 60f); }
                } else if (c.length > 1 && c[1].equals("two")) {
                    // rink two [MINE THEIRS]: the black one is there; so many pucks in the goals
                    world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = true;
                    world.tale.pup.away = true;
                    world.tale.step = Prologue.OVER;
                    if (c.length > 3) { k.mine = Integer.parseInt(c[2]); k.theirs = Integer.parseInt(c[3]); }
                } else if (c.length == 1 || c[1].equals("in")) {
                    world.held5 = null;
                    float v = c.length == 1 ? -8f : f(c[2]);
                    world.put(Arena.lot.wx(11f, v), Arena.lot.wz(11f, v), Arena.lot.yaw + 3.14159f);
                    world.feet.place();
                    world.eye.cut();
                    for (int i = 0; i < 60; i++) world.update(1f / 60f);
                } else if (c[1].equals("eye")) {
                    float ex = Arena.lot.wx(f(c[2]), f(c[4])), ez = Arena.lot.wz(f(c[2]), f(c[4])), qx = Arena.lot.wx(f(c[5]), f(c[7])) - ex, qz = Arena.lot.wz(f(c[5]), f(c[7])) - ez;
                    world.held5 = new float[]{ex, Arena.lot.floor + f(c[3]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[6]) - f(c[3]), Math.sqrt(qx * qx + qz * qz))};
                    world.look5();
                } else if (c[1].equals("on")) {
                    world.held5 = null;
                    world.put(Rink.x(Rink.GATE_X, -Rink.L + 0.05f), Rink.z(Rink.GATE_X, -Rink.L + 0.05f), Arena.lot.yaw + 3.14159f);
                    world.feet.place();
                    world.eye.cut();
                    for (int i = 0; i < f(c[2]) * 60; i++) world.update(1f / 60f);
                } else if (c[1].equals("cheer")) {
                    // rink cheer MUCH LONG S: they are up, so much, for so long; so long after
                    world.benches.up(f(c[2]), f(c[3]));
                    for (int i = 0; i < f(c[4]) * 60; i++) world.update(1f / 60f);
                } else if (c[1].equals("puck")) {
                    // rink puck A B VA VB: the puck there, that fast
                    k.px = f(c[2]); k.pz = f(c[3]); k.vx = f(c[4]); k.vz = f(c[5]);
                } else if (c[1].equals("to")) {
                    for (int i = 0; i < f(c[4]) * 60; i++) { k.to(f(c[2]), f(c[3])); world.update(1f / 60f); }
                } else if (c[1].equals("drag")) {
                    int n = Math.round(f(c[6]) * 60);
                    world.press(f(c[2]) * w, f(c[3]) * h);
                    for (int i = 1; i <= n; i++) { world.move((f(c[2]) + (f(c[4]) - f(c[2])) * i / n) * w, (f(c[3]) + (f(c[5]) - f(c[3])) * i / n) * h); world.update(1f / 60f); }
                    world.lift();
                } else for (int i = 0; i < f(c[2]) * 60; i++) {
                    boolean behind = k.mz < k.pz - 0.06f;
                    k.to(behind ? k.px + 0.15f * k.px : k.px + (k.mx > k.px ? 0.16f : -0.16f), behind ? k.pz + 0.05f : k.pz - 0.25f);
                    world.update(1f / 60f);
                }
                if (k.on) System.out.println("  brum " + k.mx + " " + k.mz + " puck " + k.px + " " + k.pz + " high " + k.high + " goals " + k.goals + " knocks " + k.knocks);
            } else if (c[0].equals("den")) {
                // den U Y V TU TY TV: the eye in the house, looking at a place there
                float du = f(c[4]) - f(c[1]), dv = f(c[6]) - f(c[3]);
                float ex = House.x(f(c[1]), f(c[3])), ez = House.z(f(c[1]), f(c[3])), qx = House.x(f(c[4]), f(c[6])) - ex, qz = House.z(f(c[4]), f(c[6])) - ez;
                world.held5 = new float[]{ex, Loft.lot.floor + f(c[2]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[5]) - f(c[2]), Math.sqrt(du * du + dv * dv))};
                world.look5();
            } else if (c[0].equals("old")) {
                // old U Y V TU TY TV: the same in the green one's house
                Lot g = Home.lot;
                float ex = g.wx(f(c[1]), f(c[3])), ez = g.wz(f(c[1]), f(c[3])), qx = g.wx(f(c[4]), f(c[6])) - ex, qz = g.wz(f(c[4]), f(c[6])) - ez;
                world.held5 = new float[]{ex, g.floor + f(c[2]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[5]) - f(c[2]), Math.sqrt(qx * qx + qz * qz))};
                world.look5();
            } else if (c[0].equals("again") && c.length > 1) {
                // again !: the sign over the goal touched
                world.tale.again();
                for (int i = 0; i < 20; i++) world.update(1f / 60f);
            } else if (c[0].equals("dream")) {
                // dream K: at home by night, the K-th dream begun and all of the lane put down; dream to S: on, so far into it
                if (c[1].equals("to")) while (world.dream.on && world.dream.t < f(c[2])) world.update(1f / 60f);
                else {
                    world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = true;
                    world.tale.pup.away = true;
                    world.tale.step = Prologue.OVER;
                    world.tale.cam = null;
                    world.house.put(true);
                    world.mood(World.NIGHT);
                    for (int i = 0; i < 10; i++) world.update(1f / 60f);
                    world.dream.which = Integer.parseInt(c[1]);
                    world.dream.begin();
                    long from = System.nanoTime();
                    while (world.dream.looks()) { world.update(1f / 60f); r.frame(1f / 60f); }
                    System.out.printf("  a dream of %d spots, %.1f s to put down%n", world.dream.count, (System.nanoTime() - from) / 1e9);
                }
            } else if (c[0].equals("book")) {
                // book N: at home, everything over, the book open at its N-th page and that written out
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = world.glass.done = world.rink.been = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.tale.cam = null;
                if (!world.book.open) {
                    world.house.put(false);
                    world.x = House.x(9.0f, 3.6f); world.z = House.z(9.0f, 3.6f);
                    world.feet.place();
                    for (int i = 0; i < 30; i++) world.update(1f / 60f);
                    world.offer.take();
                    for (int i = 0; i < 180; i++) world.update(1f / 60f);
                }
                while (world.book.open && world.book.page < f(c[1]) - 1) { world.book.touch(1); for (int i = 0; i < 40; i++) world.update(1f / 60f); }
                for (int i = 0; i < 900; i++) world.update(1f / 60f);
            } else if (c[0].equals("called")) {
                // called SECONDS: the first evening, in the new house, the town calls: so far into it
                world.tale.home = world.tale.rode = true;
                world.house.slept = world.hunt.done = false;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.put(false);
                world.mood(World.EVENING);
                world.hunt.begin();
                for (int i = 0; i < f(c[1]) * 60; i++) { world.update(1f / 60f); if (world.comic.take || i % 20 == 0) r.frame(1f / 60f); }
            } else if (c[0].equals("near")) {
                // near WHO TURN DISTANCE UP: the eye before one of the two at the vets' door, so far round them
                Folk who = world.folk[Integer.parseInt(c[1])];
                double ang = who.yaw + Math.toRadians(f(c[2]));
                float k = f(c[3]), top = who.y + 1.66f * (c[1].equals("0") ? 1f : 0.95f), ex = who.x + k * (float) Math.sin(ang), ez = who.z - k * (float) Math.cos(ang);
                world.held5 = new float[]{ex, top + f(c[4]), ez, (float) Math.atan2(who.x - ex, ez - who.z), (float) Math.atan2(-f(c[4]), k)};
                world.look5();
            } else if (c[0].equals("tour")) {
                // tour SECONDS: the round of the new house, so far into it
                world.held5 = new float[5];
                world.house.shows(f(c[1]), world.held5);
                world.look5();
            } else if (c[0].equals("scene")) {
                // scene STEP SECONDS: one of the story's steps, so far into it
                world.tale.step = Integer.parseInt(c[1]);
                world.tale.t = f(c[2]);
                world.tale.dark = 0f;
                world.update(0.02f);
                world.tale.dark = 0f;
            } else if (c[0].equals("folder")) {
                // folder SECONDS: the second job called, so far into the call; folder race: up on the roof, off
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                if (!world.folder.on()) world.folder.begin();
                if (c[1].equals("race")) {
                    for (int i = 0; i < 1500 && world.folder.phase == Folder.CALL; i++) { world.update(1f / 60f); if (i % 40 == 39) world.tale.touch(); }
                    Racer one = world.folder.racers[1];
                    world.put(one.x, one.z, one.yaw);
                    world.y = one.y;
                    world.feet.place();
                    for (int i = 0; i < 4; i++) world.update(1f / 60f);
                } else for (float s = 0f; s < Float.parseFloat(c[1]); s += 1f / 60f) { world.update(1f / 60f); if (world.comic.take || world.comic.open && Math.round(s * 60f) % 20 == 0) r.frame(1f / 60f); }
            } else if (c[0].equals("sheet")) {
                // sheet K BACK: in the race, so far before the K-th sheet, the three about; sheet end: before the town hall
                Folder q = world.folder;
                if (c[1].equals("end")) {
                    q.phase = Folder.RACE;
                    for (int i = 0; i < Folder.MANY; i++) if (q.has[i] == 0) q.has[i] = i % 3 == 2 ? 2 : 1;
                    world.update(1f / 60f);
                    world.put(Quarter.hall.wx(Council.STAND_U + 0.6f, Council.STAND_V), Quarter.hall.wz(Council.STAND_U + 0.6f, Council.STAND_V), Quarter.hall.yaw);
                    world.y = Quarter.hall.floor + 0.02f;
                    world.feet.place();
                    for (int i = 0; i < 20; i++) world.update(1f / 60f);
                } else {
                    int k = Integer.parseInt(c[1]);
                    float[] to = q.at[k], from = q.at[k - 1];
                    float l = (float) Math.hypot(to[0] - from[0], to[2] - from[2]), b = f(c[2]) / l, yaw = (float) Math.atan2(to[0] - from[0], -(to[2] - from[2]));
                    for (int i = 0; i < k; i++) { q.has[i] = i % 3 == 2 ? 2 : 1; q.taken[i] = 9f; }
                    world.put(to[0] + (from[0] - to[0]) * b, to[2] + (from[2] - to[2]) * b, yaw);
                    world.y = Solid.floor(world.x, world.z, 95f);
                    world.feet.place();
                    for (int i = 0; i < 3; i++) { q.racers[i].put(k); if (i < 2) q.racers[i].go(); }
                }
            } else if (c[0].equals("copter")) {
                world.copter.set(Float.parseFloat(c[1]), Float.parseFloat(c[2]), Float.parseFloat(c[3]), (float) Math.toRadians(Double.parseDouble(c[4])));
                world.copter.sent = true;
                world.copter.toX = world.copter.x; world.copter.toY = world.copter.y; world.copter.toZ = world.copter.z;
            } else if (c[0].equals("hunt")) {
                // hunt SECONDS: the runaways called, so far into the call; hunt K DIST HOT: past the call, the brum so far behind that one
                world.tale.home = world.tale.rode = world.house.slept = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.tale.cam = null;
                if (c.length == 2 || !world.hunt.on()) world.hunt.begin();
                if (c.length == 2) for (int i = 0; i < f(c[1]) * 60; i++) world.update(1f / 60f);
                else {
                    for (int i = 0; i < 1500 && world.hunt.phase == Hunt.CALL; i++) { world.update(1f / 60f); if (i % 40 == 39) world.tale.touch(); }
                    world.put(Quarter.workshop.wx(17f, -11f), Quarter.workshop.wz(17f, -11f), 0f);
                    world.feet.place();
                    for (int i = 0; i < 1500 && world.hunt.phase != Hunt.ON; i++) world.update(1f / 60f);
                    world.house.sits = false;
                    Runaway one = world.hunt.all[Integer.parseInt(c[1])];
                    one.hot = f(c[3]);
                    world.put(one.x - (float) Math.sin(one.yaw) * f(c[2]), one.z + (float) Math.cos(one.yaw) * f(c[2]), one.yaw);
                    world.feet.place();
                    world.eye.cut();
                    world.press(500f, 1500f);
                    for (int i = 0; i < 40; i++) { world.yaw = (float) Math.atan2(one.x - world.x, -(one.z - world.z)); world.update(1f / 60f); }
                }
            } else if (c[0].equals("run") && c.length == 2) {
                // run SECONDS: on, all by itself; touch: a finger on the picture; tell: the sign for more; aboard: into the pickup that waits
                for (int i = 0; i < f(c[1]) * 60; i++) world.update(1f / 60f);
            } else if (c[0].equals("touch") && c.length == 1) {
                world.tale.touch();
            } else if (c[0].equals("boot")) {
                // boot: all of it got ready again, the way the phone does it; how long the lighthouse is seen, how long after all was ready
                r.created();
                r.screen(w, h);
                long from = System.nanoTime(), ready = 0;
                int n = 0;
                float was = 0f, worst = 0f;
                int late = 0;
                long last = from;
                while (!r.dawned()) {
                    if (!r.ready()) r.waiting(r.prepare()); else { if (ready == 0) { ready = System.nanoTime(); was = r.turn; } r.waiting(1f); }
                    n++;
                    android.opengl.GLES30.glFinish();
                    long now = System.nanoTime();
                    worst = Math.max(worst, (now - last) / 1e6f);
                    if (now - last > 50000000L) late++;
                    last = now;
                }
                System.out.printf("boot: the longest between two pictures %.0f ms, over 50 ms %d times%n", worst, late);
                System.out.printf("boot: %d pictures, ready after %.1f s at %.2f, over after %.1f s at %.2f%n", n, (ready - from) / 1e9, was, (System.nanoTime() - from) / 1e9, r.turn);
                check("boot");
            } else if (c[0].equals("load")) {
                // load TURN DONE WHITE NAME: the lighthouse as it is while things get ready
                r.lit(f(c[1]), f(c[2]), f(c[3]));
                save(w, h, new File(out, c[4] + ".png"), "png");
            } else if (c[0].equals("tell")) {
                world.tale.touch();
            } else if (c[0].equals("aboard")) {
                world.house.sits = false;
                world.put(world.cars.duty.car.x + 1.4f, world.cars.duty.car.z, 0f);
                world.feet.place();
                world.cars.duty.called = true;
            } else if (c[0].equals("where")) {
                for (Runaway one : world.hunt.all) System.out.println("  " + one.x + " " + one.y + " " + one.z + " state " + one.state + " hot " + one.hot + " me " + world.x + " " + world.z + " step " + world.tale.step + " foot " + world.feet.state + " fare " + world.cars.fare.on() + " eye " + world.eyeX + " " + world.eyeY + " " + world.eyeZ + " yaw " + world.eyeYaw + " pitch " + world.eyePitch + " put " + java.util.Arrays.toString(java.util.Arrays.copyOfRange(one.b.put[0], 12, 15)));
            } else if (c[0].equals("civic")) {
                // civic N U Y V TU TY TV: the eye by the hall, the concert hall, the workshop, in its own frame
                Lot one = Integer.parseInt(c[1]) == 0 ? Quarter.hall : Integer.parseInt(c[1]) == 1 ? Quarter.concert : Quarter.workshop;
                float ex = one.wx(f(c[2]), f(c[4])), ez = one.wz(f(c[2]), f(c[4])), qx = one.wx(f(c[5]), f(c[7])) - ex, qz = one.wz(f(c[5]), f(c[7])) - ez;
                world.held5 = new float[]{ex, one.floor + f(c[3]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[6]) - f(c[3]), Math.sqrt(qx * qx + qz * qz))};
                world.update(0.001f);
            } else if (c[0].equals("near")) {
                // near K DIST ROUND UP: the eye by that one
                Runaway one = world.hunt.all[Integer.parseInt(c[1])];
                float turn = one.yaw + (float) Math.toRadians(f(c[3])), ex = one.x + (float) Math.sin(turn) * f(c[2]), ez = one.z - (float) Math.cos(turn) * f(c[2]);
                world.held5 = new float[]{ex, one.y + f(c[4]), ez, (float) Math.atan2(one.x - ex, -(one.z - ez)), (float) Math.atan2(1.3 - f(c[4]), f(c[2]))};
                world.update(0.001f);
            } else if (c[0].equals("all")) {
                // all: every one of them caught but the last
                for (int i = 0; i < 4; i++) { world.hunt.all[i].state = Runaway.RUNS; world.hunt.all[i].strike(1f, 0f); }
            } else if (c[0].equals("done")) {
                world.hunt.skip();
                world.hunt.phase = Hunt.NONE;
            } else if (c[0].equals("strike")) {
                world.hunt.all[Integer.parseInt(c[1])].strike(1f, 0f);
            } else if (c[0].equals("toss")) {
                world.offer.take();
            } else if (c[0].equals("still")) {
                still = !still;
            } else if (c[0].equals("met")) {
                // met SECONDS: at the vets' door, so far into the meeting
                if (world.tale.step != Prologue.HAND) { world.tale.step = Prologue.HAND; world.tale.t = 0f; world.tale.carried = false; world.tale.pup.away = false; }
                for (float s = 0f; s < f(c[1]); s += 1f / 60f) world.update(1f / 60f);
            } else if (c[0].equals("step")) {
                world.tale.home = true;
                world.tale.pup.away = true;
                world.tale.step = Integer.parseInt(c[1]);
                world.tale.t = 0f;
                world.tale.written = 0f;
            } else if (c[0].equals("heat")) {
                // heat 0..1: how hot the phone would have the brum
                world.heat.want = f(c[1]);
            } else if (c[0].equals("roof")) {
                // roof X Z: onto the car nearest to there that is well inside
                Cars.Car on = null;
                float best = 1e9f;
                for (Cars.Car e : world.cars.all) {
                    float d = (float) Math.hypot(e.x - f(c[1]), e.z - f(c[2]));
                    if (d < best) { best = d; on = e; }
                }
                world.foot = true;
                world.put(on.x, on.z, on.yaw);
                world.x = on.x;
                world.z = on.z;
                world.y = on.y + Carriage.DIMS[on.kind][3];
                world.feet.place();
                world.y = on.y + Carriage.DIMS[on.kind][3];
                world.tale.pup.x = on.x + 2f;
                world.tale.pup.z = on.z;
                world.tale.pup.y = on.y;
                world.eye.cut();
            } else if (c[0].equals("up")) {
                // up Y: lifted there, on foot, to come down on what is under
                world.y = f(c[1]);
                world.feet.place();
                world.eye.cut();
                world.update(0.001f);
            } else if (c[0].equals("tale")) {
                // tale step t: the prologue begun and played on to so far into one of its steps
                world.tale.begin();
                int to = Integer.parseInt(c[1]);
                while (world.tale.step < to) {
                    if (to > Prologue.CALL && world.tale.step >= Prologue.CALL || world.tale.step == Prologue.CALL) { if (world.tale.free()) break; world.tale.touch(); }
                    world.update(1f / 30f);
                }
                while (world.tale.step == to && world.tale.t < f(c[2])) world.update(1f / 60f);
            } else if (c[0].equals("pup")) {
                // pup angle distance height sit run phase: looked at from there, as it stands
                Pup d = place.pup;
                d.x = 12f; d.z = -10f; d.y = Land.WALK; d.yaw = 0f; d.wet = d.swim = d.leap = d.crouch = d.shake = d.look = d.nod = d.blown = d.pitch = d.roll = 0f;
                d.sit = f(c[4]); d.run = f(c[5]); d.phase = f(c[6]);
                d.pose();
                double q = Math.toRadians(f(c[1]));
                float l = f(c[2]);
                world.held5 = new float[]{12f + (float) Math.sin(q) * l, Land.WALK + f(c[3]), -10f - (float) Math.cos(q) * l, (float) (q + Math.PI), -0.10f - (f(c[3]) - 0.33f) / l};
                world.look5();
                d.time = 0.4f;
                r.frame(dt);
                save(w, h, new File(out, c[7] + ".png"), "png");
            } else if (c[0].equals("hall")) {
                // hall call S: the fourth job called, so far into it; hall dark U V DEG: within, in the dark, there; hall board [N]: before the board, so many pieces right; hall light S: all of it alight; hall free; hall seat S: in the chair so long; hall eye U Y V TU TY TV; hall in U V DEG: there, nothing on
                Recital rec = world.recital;
                Lot at = Odeon.lot;
                // the house is made on the side: here it is waited for
                if (place.audience != null) place.audience.begin();
                for (int i = 0; i < 600 && place.audience != null && !place.audience.done; i++) Thread.sleep(100);
                for (int i = 0; i < 20 && !housed; i++) r.frame(1f / 60f);
                housed = true;
                if (c[1].equals("eye")) {
                    float ex = at.wx(f(c[2]), f(c[4])), ez = at.wz(f(c[2]), f(c[4])), qx = at.wx(f(c[5]), f(c[7])) - ex, qz = at.wz(f(c[5]), f(c[7])) - ez;
                    world.held5 = new float[]{ex, at.floor + f(c[3]), ez, (float) Math.atan2(qx, -qz), (float) Math.atan2(f(c[6]) - f(c[3]), Math.sqrt(qx * qx + qz * qz))};
                    world.look5();
                    continue;
                }
                world.held5 = null;
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = world.glass.done = world.rink.been = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.sits = false;
                world.foot = true;
                if (c[1].equals("in")) {
                    world.put(at.wx(f(c[2]), f(c[3])), at.wz(f(c[2]), f(c[3])), at.yaw + (float) Math.toRadians(f(c[4])));
                    world.y = at.floor + 0.02f;
                    world.feet.place();
                    world.eye.cut();
                    for (int i = 0; i < 60; i++) world.update(1f / 60f);
                    continue;
                }
                rec.begin();
                if (c[1].equals("call")) { world.recital.end(); rec.begin(); for (int i = 0; i < f(c[2]) * 60; i++) { world.update(1f / 60f); if (world.comic.take || i % 20 == 0) r.frame(1f / 60f); } continue; }
                for (int i = 0; i < 3000 && rec.phase == Recital.CALL; i++) { world.update(1f / 60f); if (i % 40 == 39) world.tale.touch(); }
                float du = c[1].equals("dark") ? f(c[2]) : Odeon.BOARD_U, dv = c[1].equals("dark") ? f(c[3]) : Odeon.AT_BOARD;
                world.put(at.wx(du, dv), at.wz(du, dv), at.yaw + (c[1].equals("dark") ? (float) Math.toRadians(f(c[4])) : 3.14159f));
                world.y = at.floor + 0.02f;
                world.feet.place();
                world.eye.cut();
                for (int i = 0; i < 70; i++) world.update(1f / 60f);
                if (c[1].equals("dark")) continue;
                if (rec.phase == Recital.DARK) rec.open();
                for (int i = 0; i < 60; i++) world.update(1f / 60f);
                if (c[1].equals("board")) {
                    for (int i = 0; c.length > 2 && i < f(c[2]); i++) for (int n = rec.panel.wants(i); n > 0; n--) rec.panel.turn(i);
                    for (int i = 0; i < 40; i++) world.update(1f / 60f);
                    continue;
                }
                rec.take(Offer.MALLET);
                for (int i = 0; i < 300 && rec.phase == Recital.BOARD; i++) world.update(1f / 60f);
                if (c[1].equals("light")) { for (int i = 0; i < f(c[2]) * 60; i++) world.update(1f / 60f); continue; }
                for (int i = 0; i < 600 && rec.phase == Recital.LIGHT; i++) world.update(1f / 60f);
                for (int i = 0; i < 60; i++) world.update(1f / 60f);
                if (c[1].equals("free")) continue;
                rec.take(Offer.SOFA);
                for (int i = 0; i < 2400 && rec.phase == Recital.FREE; i++) world.update(1f / 60f);
                System.out.println("  in the chair " + rec.sits);
                for (int i = 0; i < f(c[2]) * 60; i++) world.update(1f / 60f);
            } else if (c[0].equals("glass")) {
                // glass SECONDS: the third job called, so far into the call; glass load: at the crates; glass drive S: at the wheel on the boulevard, so far along it
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.sits = false;
                world.foot = true;
                if (!world.glass.on()) world.glass.begin();
                if (c[1].equals("load") || c[1].equals("drive")) {
                    for (int i = 0; i < 1500 && world.glass.phase == Glass.CALL; i++) { world.update(1f / 60f); if (i % 40 == 39) world.tale.touch(); }
                    world.put(Quarter.workshop.wx(24f, -4f), Quarter.workshop.wz(24f, -4f), 0f);
                    world.feet.place();
                    for (int i = 0; i < 30; i++) world.update(1f / 60f);
                    if (c[1].equals("drive")) {
                        for (int i = 0; i < 3; i++) { world.glass.at[i] = 2; }
                        for (int i = 0; i < 100; i++) world.update(1f / 60f);
                        float[] q = new float[4];
                        Ways.at(Ways.BOULEVARD, f(c[2]), q);
                        world.cars.truck.put(q[0] + 2.8f * q[3], q[1] - 2.8f * q[2], (float) Math.atan2(-q[2], q[3]));
                        world.cars.truck.enter();
                        for (int i = 0; i < 60; i++) world.update(1f / 60f);
                    }
                } else if (c[1].equals("done")) {
                    // glass done SECONDS: all of it alight, so far into the last of the film
                    for (int i = 0; i < 1500 && world.glass.phase == Glass.CALL; i++) { world.update(1f / 60f); if (i % 40 == 39) world.tale.touch(); }
                    world.put(Quarter.workshop.wx(24f, -4f), Quarter.workshop.wz(24f, -4f), 0f);
                    world.feet.place();
                    for (int i = 0; i < 30; i++) world.update(1f / 60f);
                    for (int i = 0; i < 3; i++) world.glass.at[i] = 2;
                    for (int i = 0; i < 100; i++) world.update(1f / 60f);
                    float[] q = new float[4];
                    Ways.at(Ways.BOULEVARD, 14f, q);
                    world.cars.truck.put(q[0] + 2.8f * q[3], q[1] - 2.8f * q[2], (float) Math.atan2(-q[2], q[3]));
                    world.cars.truck.enter();
                    for (Lamps.One l : Lamps.ALL) if (!l.glass) world.lamps.glaze(l);
                    for (float t = 0f; t < f(c[2]) + 1f; t += 1f / 60f) world.update(1f / 60f);
                } else for (float q = 0f; q < f(c[1]); q += 1f / 60f) world.update(1f / 60f);
            } else if (c[0].equals("wheel")) {
                // wheel X Z DEG: at the wheel of one's own there; gas SEC ASIDE: the finger down so long, drawn so far aside; view: from within or behind
                world.tale.home = world.tale.rode = world.house.slept = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.sits = false;
                world.tale.cam = null;
                world.held5 = null;
                world.foot = true;
                world.cars.truck.put(f(c[1]), f(c[2]), (float) Math.toRadians(f(c[3])));
                world.cars.truck.enter();
                world.update(0.02f);
            } else if (c[0].equals("ram")) {
                // ram N METERS SEC: one's own before the Nth lamp of the boulevard, so far off, and into it for so long
                int n = 0;
                Lamps.One l = null;
                for (Lamps.One q : Lamps.ALL) if (q.line == Ways.BOULEVARD && n++ == (int) f(c[1])) l = q;
                float[] q = new float[4];
                Ways.at(Ways.BOULEVARD, l.s, q);
                float bx = l.x - q[0], bz = l.z - q[1], bl = (float) Math.hypot(bx, bz), sn = -q[2] * 0.82f + bx / bl * 0.57f, cs = -q[3] * 0.82f + bz / bl * 0.57f, yaw = (float) Math.atan2(sn, -cs);
                world.tale.home = world.tale.rode = world.house.slept = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.sits = false;
                world.foot = true;
                world.cars.truck.put(l.x - sn * f(c[2]), l.z - cs * f(c[2]), yaw);
                world.cars.truck.enter();
                world.press(500f, 1500f);
                for (int i = 0; i < f(c[3]) * 60; i++) {
                    float d = (float) Math.IEEEremainder(Math.atan2(l.x - world.cars.truck.car.x, -(l.z - world.cars.truck.car.z)) - world.cars.truck.car.yaw, 2 * Math.PI);
                    if (l.state == Lamps.UP) world.move(500f + world.unit * Math.max(-1f, Math.min(1f, d * 3f)), 1500f);
                    world.update(1f / 60f);
                }
                world.release();
            } else if (c[0].equals("fells")) {
                // fells N SEC: the Nth lamp of the boulevard run down, the pickup before it, so long ago
                int n = 0;
                Lamps.One l = null;
                for (Lamps.One q : Lamps.ALL) if (q.line == Ways.BOULEVARD && n++ == (int) f(c[1])) l = q;
                float[] q = new float[4];
                Ways.at(Ways.BOULEVARD, l.s, q);
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = world.glass.done = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.sits = false;
                world.foot = true;
                float bx = l.x - q[0], bz = l.z - q[1], bl = (float) Math.hypot(bx, bz);
                world.cars.truck.put(q[0] - bx / bl * 2.8f + q[2] * 16f, q[1] - bz / bl * 2.8f + q[3] * 16f, (float) Math.atan2(q[2], -q[3]));
                world.put(q[0] - 1f * bx / bl - q[2] * 3f, q[1] - 1f * bz / bl - q[3] * 3f, (float) Math.atan2(bx + q[2] * 5f, -(bz + q[3] * 5f)));
                world.feet.place();
                world.eye.cut();
                for (int i = 0; i < 60; i++) world.update(1f / 60f);
                world.lamps.strike(l, bx / bl * 0.8f - q[2] * 0.6f, bz / bl * 0.8f - q[3] * 0.6f, 8f);
                for (int i = 0; i < f(c[2]) * 60; i++) world.update(1f / 60f);
            } else if (c[0].equals("bay")) {
                // bay U V Y TU TV TY: the eye by the garage, looking at a place there, one's own pickup at home
                world.tale.home = world.tale.rode = world.house.slept = world.hunt.done = world.folder.done = world.glass.done = true;
                world.tale.pup.away = true;
                world.tale.step = Prologue.OVER;
                world.house.put(false);
                world.cars.truck.garage();
                for (int i = 0; i < 60; i++) world.update(1f / 60f);
                float gx = Garage.wx(f(c[1]), f(c[2])), gz = Garage.wz(f(c[1]), f(c[2])), hx = Garage.wx(f(c[4]), f(c[5])) - gx, hz = Garage.wz(f(c[4]), f(c[5])) - gz;
                world.held5 = new float[]{gx, Garage.floor + f(c[3]), gz, (float) Math.atan2(hx, -hz), (float) Math.atan2(f(c[6]) - f(c[3]), Math.hypot(hx, hz))};
                world.look5();
            } else if (c[0].equals("gas")) {
                world.press(500f, 1500f);
                world.move(500f + world.unit * f(c[2]), 1500f);
                for (int i = 0; i < f(c[1]) * 60; i++) world.update(1f / 60f);
                world.release();
            } else if (c[0].equals("view")) {
                world.cars.truck.cabin = !world.cars.truck.cabin;
                world.update(0.02f);
            } else if (c[0].equals("sign")) {
                // sign: the sign that floats over the nearest thing is touched
                System.out.println("sign " + world.offer.what);
                world.offer.take();
            } else if (c[0].equals("take")) {
                // the puppy found: the machine put by it, on until it is aboard
                world.onFoot(false);
                world.put(world.tale.pup.x - 2f, world.tale.pup.z + 0.5f, 0f);
                for (int i = 0; i < 300 && world.tale.step == Prologue.GO; i++) world.update(dt);
                if (world.tale.step == Prologue.GO) {
                    // or swum to
                    world.onFoot(true);
                    for (int i = 0; i < 300 && world.tale.step == Prologue.GO; i++) {
                        if (i % 20 == 0) world.put(world.tale.pup.x + 0.6f, world.tale.pup.z, 0f);
                        world.update(dt);
                    }
                }
                System.out.println("taken: step " + world.tale.step);
            } else if (c[0].equals("room")) {
                // room 1 in, room 2 in and about the job, room 3 in and the list of all levels, room 0 out; jump K: by that list
                int in = Integer.parseInt(c[1]);
                if (in > 0) world.room.enter(); else world.room.leave();
                world.room.about = in == 2;
                world.room.levels = in == 3;
                for (int i = 0; i < 20; i++) world.update(dt);
            } else if (c[0].equals("jump")) {
                world.room.leave();
                world.tale.jump(Integer.parseInt(c[1]));
            } else if (c[0].equals("at")) {
                // what a finger at that place on the screen would find
                float x = Float.parseFloat(c[1]), y = Float.parseFloat(c[2]);
                System.out.println("at " + c[1] + " " + c[2] + ": row " + r.row(x, y) + ", button " + r.button(x, y) + ", sign " + r.sign(x, y));
            } else if (c[0].equals("zoom")) {
                Render.zoom = f(c[1]);
            } else if (c[0].equals("clean")) {
                Render.clean = true;
            } else if (c[0].equals("roll")) {
                // roll SECONDS FPS NAME: whatever the game itself films, frame after frame
                int fps = Integer.parseInt(c[2]);
                for (int i = 0, n = Math.round(f(c[1]) * fps); i < n; i++) {
                    for (int k = 0; k < 4; k++) world.update(0.25f / fps);
                    if (world.held5 != null) { world.look5(); if (c.length > 4) { world.tale.cam = world.held5; world.tale.lens = f(c[4]); } }
                    r.frame(1f / fps);
                    save(w, h, new File(out, String.format("%s-%03d.png", c[3], i)), "png");
                }
            } else if (c[0].equals("numbers")) {
                r.placed = !r.placed;
            } else if (c[0].equals("moor")) {
                // on the landing, the machine by it; moor 1, on the machine
                world.landing();
                world.update(dt);
                if (c.length > 1) world.onFoot(false);
            } else if (c[0].equals("like")) {
                world.hearts.add(Integer.parseInt(c[1]), Integer.parseInt(c[2]));
            } else if (c[0].equals("again")) {
                world.tale.again();
            } else if (c[0].equals("touch") && c.length == 1) {
                world.tale.touch();
                world.update(0.02f);
                world.tale.touch();
            } else if (c[0].equals("slide")) {
                world.feet.slide();
            } else if (c[0].equals("lift")) {
                // lift seconds: the finger lifted, and so long on
                world.lift();
                for (int i = 0, n = Math.round(f(c[1]) / dt); i < n; i++) world.update(dt);
            } else if (c[0].equals("jump")) {
                world.jump();
            } else if (c[0].equals("ride")) {
                world.onFoot(false);
            } else if (c[0].equals("foot")) {
                world.onFoot(true);
            } else if (c[0].equals("eye")) {
                // eye X Y Z YAW PITCH: held there; eye: its own again
                world.held5 = c.length < 6 ? null : new float[]{f(c[1]), f(c[2]), f(c[3]), (float) Math.toRadians(f(c[4])), f(c[5])};
                world.update(0.001f);
            } else if (c[0].equals("again")) {
                // again: the drawing surface lost and made anew
                r.created();
                r.screen(w, h);
                while (!r.ready()) r.prepare();
            } else if (c[0].equals("trial")) {
                Trial q = new Trial(world, r, "", "");
                while (!q.next()) { }
                System.out.print(q.told());
            } else if (c[0].equals("cost")) {
                // cost NAME: how long a frame takes here, whole and with one thing after another left out (only against each other: there is no phone in this)
                r.hold(1f, 0);
                StringBuilder q = new StringBuilder(c[1]);
                int[] out1 = {0, Trial.TOWN, Trial.ROCK, Trial.PLANTS, Trial.SEA, Trial.RIDER, Trial.MIRROR, Trial.PUDDLES, 255};
                String[] names = {"whole", "-town", "-land", "-plants", "-sea", "-rider", "-mirror", "-puddles", "bare"};
                for (int k = 0; k < out1.length; k++) {
                    r.without = out1[k];
                    r.frame(0f);
                    glFinish();
                    long best = Long.MAX_VALUE;
                    for (int i = 0; i < 3; i++) { long from = System.nanoTime(); r.frame(0f); glFinish(); best = Math.min(best, System.nanoTime() - from); }
                    q.append(String.format("  %s %d ms/%dk/%d", names[k], best / 1000000, r.sent / 1000, r.calls));
                }
                System.out.println(q);
                r.without = 0;
                r.hold(0f, 0);
            } else if (c[0].equals("mood")) world.mood(Integer.parseInt(c[1]));
            else if (c[0].equals("wet")) world.rain = f(c[1]);
            else if (c[0].equals("thrown")) r.thrown = c[1].equals("1");
            else if (c[0].equals("quality")) r.quality(Integer.parseInt(c[1]));
            else if (c[0].equals("on")) {
                // on seconds sx sy: the finger held on through what follows
                float unit = Math.min(w, h) * 0.34f;
                if (!world.down) world.press(500f, 500f);
                for (int i = 0, n = Math.round(f(c[1]) / dt); i < n; i++) {
                    world.move(world.downX + f(c[2]) * unit, 500f);
                    world.update(dt);
                }
                System.out.printf("%s: at %.1f %.2f %.1f speed %.1f state %d%n", line, world.x, world.y, world.z, world.speed, world.feet.state);
            } else if (c[0].equals("run") || c[0].equals("rest")) {
                int n = Math.round(f(c[1]) / dt);
                if (c[0].equals("run")) {
                    float unit = Math.min(w, h) * 0.34f;
                    world.press(500f, 500f);
                    world.move(500f + f(c[2]) * unit, 500f + f(c[3]) * unit);
                }
                for (int i = 0; i < n; i++) world.update(dt);
                world.release();
                System.out.printf("%s: at %.1f %.2f %.1f yaw %.0f speed %.1f km/h afloat %.2f pitch %.2f roll %.2f spray %d%n", line, world.x, world.y, world.z, Math.toDegrees(world.yaw), world.speed * 3.6f, world.afloat, world.pitch, world.roll, world.spray.count);
            } else if (c[0].equals("film")) {
                float unit = Math.min(w, h) * 0.34f;
                world.press(500f, 500f);
                world.move(500f + f(c[2]) * unit, 500f + f(c[3]) * unit);
                for (int i = 0, n = Math.round(f(c[1]) * 24f); i < n; i++) {
                    world.update(1f / 48f);
                    world.update(1f / 48f);
                    r.frame(1f / 24f);
                    save(w, h, new File(out, String.format("film-%04d.jpg", film++)), "jpg");
                }
                world.release();
            } else if (c[0].equals("pupnear")) {
                // near SECONDS FPS ANGLE DISTANCE HEIGHT NAME: the puppy where it is, the eye held by it, frame after frame
                int fps = Integer.parseInt(c[2]);
                Pup d = place.pup;
                for (int i = 0, n = Math.round(f(c[1]) * fps); i < n; i++) {
                    for (int k = 0; k < 4; k++) world.update(0.25f / fps);
                    double q = Math.toRadians(f(c[3]));
                    float l = f(c[4]), hx = d.x + (float) Math.sin(q) * l, hz = d.z - (float) Math.cos(q) * l, sea = world.water(d.x, d.z);
                    world.held5 = new float[]{hx, Math.max(world.water(hx, hz) + 0.35f, sea + f(c[5])), hz, (float) (q + Math.PI), (float) Math.atan2(sea + 0.15f - Math.max(world.water(hx, hz) + 0.35f, sea + f(c[5])), l)};
                    world.look5();
                    if (c.length > 7) { world.tale.cam = world.held5; world.tale.lens = f(c[7]); }
                    r.frame(1f / fps);
                    save(w, h, new File(out, String.format("%s-%03d.png", c[6], i)), "png");
                    System.out.printf("near %d y %.2f sea %.2f swim %.2f pitch %.2f roll %.2f%n", i, d.y, sea, d.swim, d.pitch, d.roll);
                }
                world.held5 = null;
            } else if (c[0].equals("shot")) {
                // a few frames, so what builds up over them is there
                long t = System.nanoTime();
                for (int i = 0; i < 2; i++) {
                    r.frame(dt);
                    if (i < 1 && !still) world.update(dt);
                }
                save(w, h, new File(out, c[1] + ".png"), "png");
                System.out.printf("%s %.1fs, %d thousand triangles%n", c[1], (System.nanoTime() - t) / 1e9, r.sent / 1000);
                check(c[1]);
            }
        }
    }

    private static int film;
    private static boolean still;

    private static void save(int w, int h, File to, String kind) throws Exception {
        ByteBuffer b = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder());
        glReadPixels(0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, b);
        java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int o = ((h - 1 - y) * w + x) * 4;
            im.setRGB(x, y, ((b.get(o) & 255) << 16) | ((b.get(o + 1) & 255) << 8) | (b.get(o + 2) & 255));
        }
        javax.imageio.ImageIO.write(im, kind, to);
    }

    private static float f(String s) { return Float.parseFloat(s); }

    private static void check(String at) {
        for (int e; (e = glGetError()) != 0; ) System.out.println("GL error at " + at + ": 0x" + Integer.toHexString(e));
    }
}
