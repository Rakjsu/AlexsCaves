package com.github.alexmodguy.alexscaves.server.misc;

import java.util.ArrayList;
import java.util.List;

/** Spreads long searches over the time left in each server tick, as NeoForge did up to 1.21.1. */
public class WorldWorkerManager {
    private static final List<IWorker> workers = new ArrayList<>();
    private static long startTime = -1;
    private static int index = 0;

    public static void tick(boolean start) {
        if (start) {
            startTime = System.currentTimeMillis();
            return;
        }

        index = 0;
        IWorker task = getNext();
        if (task == null) {
            return;
        }

        // when ticks are lagging there are still at least 10ms to do something
        long time = Math.max(50 - (System.currentTimeMillis() - startTime), 10) + System.currentTimeMillis();

        while (System.currentTimeMillis() < time && task != null) {
            boolean again = task.doWork();

            if (!task.hasWork()) {
                remove(task);
                task = getNext();
            } else if (!again) {
                task = getNext();
            }
        }
    }

    public static synchronized void addWorker(IWorker worker) {
        workers.add(worker);
    }

    private static synchronized IWorker getNext() {
        return workers.size() > index ? workers.get(index++) : null;
    }

    private static synchronized void remove(IWorker worker) {
        workers.remove(worker);
        index--;
    }

    public static synchronized void clear() {
        workers.clear();
    }

    public interface IWorker {
        boolean hasWork();

        /** Returns true to be called again in this tick if there is time left, false to wait for the next one. */
        boolean doWork();
    }
}
