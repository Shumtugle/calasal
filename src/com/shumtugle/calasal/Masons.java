package com.shumtugle.calasal;

/**
 * Puts houses up away from the drawing, one at a time, as they are asked for. It works while there
 * is work and then goes home; the next order calls it back.
 */
final class Masons {
    private Lot order, done;
    private Mesh made;
    private final int[] parts = new int[3];
    private boolean here;

    /** Whether it can take an order: none in hand, none made and not fetched. */
    synchronized boolean free() { return order == null && done == null; }

    synchronized void build(Lot a) {
        order = a;
        if (here) {
            notifyAll();
            return;
        }
        here = true;
        Thread t = new Thread("masons") {
            @Override
            public void run() { work(); }
        };
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        t.start();
    }

    /** The house that is ready, its corners and how many of each part; null, none is. */
    synchronized Lot fetch(Mesh[] into, int[] many) {
        if (done == null) return null;
        Lot a = done;
        into[0] = made;
        System.arraycopy(parts, 0, many, 0, 3);
        done = null;
        made = null;
        return a;
    }

    /** Waits for the one in hand. */
    synchronized void await() {
        while (order != null) try { wait(); } catch (InterruptedException e) { return; }
    }

    private void work() {
        int[] many = new int[3];
        while (true) {
            Lot a;
            synchronized (this) {
                if (order == null) try { wait(4000); } catch (InterruptedException e) { }
                if (order == null) {
                    here = false;
                    return;
                }
                a = order;
            }
            Mesh m = Town.house(a, many);
            synchronized (this) {
                made = m;
                System.arraycopy(many, 0, parts, 0, 3);
                done = a;
                order = null;
                notifyAll();
            }
        }
    }
}
