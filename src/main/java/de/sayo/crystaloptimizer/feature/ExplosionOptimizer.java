package de.sayo.crystaloptimizer.feature;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;

import java.util.Random;

/** Begrenzt Explosionspartikel. Wirkt auf alle Explosionen, nicht nur auf Crystals. */
public final class ExplosionOptimizer {
    private static final Random RANDOM = new Random();
    private static float dynamicFactor = 1f;
    private static int fps;

    private ExplosionOptimizer() {}

    public static void tick(Minecraft mc) {
        Settings s = ConfigManager.settings;
        fps = mc.getFps();
        if (!s.explosionOptimizer || !s.dynamicReduction) {
            dynamicFactor = 1f;
        } else if (fps > 0 && fps < s.targetFps) {
            dynamicFactor = Math.max(0.1f, dynamicFactor - 0.02f);
        } else if (fps > s.targetFps * 1.1f) {
            dynamicFactor = Math.min(1f, dynamicFactor + 0.005f);
        }
    }

    /** Anteil der Explosionspartikel, die erzeugt werden (0 bis 1). */
    public static float factor() {
        Settings s = ConfigManager.settings;
        if (!s.explosionParticles) return 0f;
        if (!s.explosionOptimizer) return 1f;
        if (s.lowFpsProtection && fps > 0 && fps < s.targetFps * 0.6f) return 0f;
        return s.particleAmount / 100f * (s.dynamicReduction ? dynamicFactor : 1f);
    }

    public static boolean allow() {
        float factor = factor();
        return factor >= 1f || RANDOM.nextFloat() < factor;
    }

    public static boolean allowDebris() {
        Settings s = ConfigManager.settings;
        if (!s.explosionParticles) return false;
        return !s.explosionOptimizer || (s.blockDebris && allow());
    }

    public static boolean minimal() {
        Settings s = ConfigManager.settings;
        return s.explosionOptimizer && s.minimalExplosion;
    }

    public static void style(Particle particle) {
        Settings s = ConfigManager.settings;
        if (s.explosionSize != 100) particle.scale(s.explosionSize / 100f);
        if (s.shortExplosion) particle.setLifetime(4);
    }
}
