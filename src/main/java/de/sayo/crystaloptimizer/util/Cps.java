package de.sayo.crystaloptimizer.util;

import de.sayo.crystaloptimizer.config.ConfigManager;

import java.util.ArrayDeque;

public final class Cps {
    private final ArrayDeque<Long> times = new ArrayDeque<>();
    private float peak;
    private double sum;
    private int samples;

    public void add() {
        times.addLast(System.currentTimeMillis());
    }

    public float rate() {
        long window = ConfigManager.settings.cpsWindow * 1000L;
        long now = System.currentTimeMillis();
        while (!times.isEmpty() && now - times.peekFirst() >= window) times.removeFirst();
        return times.size() * 1000f / window;
    }

    /** Einmal pro Tick: Spitzenwert und Durchschnitt über aktive Phasen. */
    public void sample() {
        float rate = rate();
        if (rate <= 0) return;
        peak = Math.max(peak, rate);
        sum += rate;
        samples++;
    }

    public float peak() {
        return peak;
    }

    public float average() {
        return samples == 0 ? 0 : (float) (sum / samples);
    }

    public void clear() {
        times.clear();
        peak = 0;
        sum = 0;
        samples = 0;
    }
}
