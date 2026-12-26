package de.sayo.crystaloptimizer.feature;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

import java.util.HashMap;
import java.util.Map;

/**
 * Trennt strikt zwischen "gesendet" (nur optisch vorhergesagt) und "bestätigt"
 * (der Server hat den Crystal entfernt). Die Entity selbst bleibt unangetastet.
 */
public final class CrystalBreakOptimizer {
    public enum Marker { SENT, CONFIRMED, FAILED }

    /** Entity-ID -> {Zeitpunkt des Angriffs, Ablauf der Vorhersage} */
    private static final Map<Integer, long[]> PENDING = new HashMap<>();
    private static Marker marker;
    private static long markerUntil;
    private static long lastResponseMs = -1;

    private CrystalBreakOptimizer() {}

    public static InteractionResult onAttack(Player player, Level level, InteractionHand hand,
                                             Entity entity, EntityHitResult hit) {
        if (!level.isClientSide() || player.isSpectator() || !(entity instanceof EndCrystal)) {
            return InteractionResult.PASS;
        }
        Settings s = ConfigManager.settings;
        long now = System.currentTimeMillis();
        long[] open = PENDING.get(entity.getId());
        if (open != null && now < open[1]) {
            return s.zeroPing && s.duplicateAttackGuard ? InteractionResult.FAIL : InteractionResult.PASS;
        }
        PENDING.put(entity.getId(), new long[]{now, now + PingMonitor.timeoutMs()});
        mark(Marker.SENT);
        return InteractionResult.PASS;
    }

    public static boolean isHidden(Entity entity) {
        Settings s = ConfigManager.settings;
        if (!s.zeroPing || !s.breakPrediction) return false;
        long[] open = PENDING.get(entity.getId());
        return open != null && System.currentTimeMillis() < open[1];
    }

    public static void onRemoved(Entity entity) {
        long[] open = PENDING.remove(entity.getId());
        if (open == null) return;
        lastResponseMs = System.currentTimeMillis() - open[0];
        InputManager.BREAKS_CONFIRMED.add();
        mark(Marker.CONFIRMED);
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        PENDING.values().removeIf(open -> {
            if (now < open[1]) return false;
            mark(Marker.FAILED);
            return true;
        });
    }

    private static void mark(Marker value) {
        marker = value;
        markerUntil = System.currentTimeMillis() + 400;
    }

    /** @return der aktuell anzuzeigende Marker oder null */
    public static Marker marker() {
        Settings s = ConfigManager.settings;
        boolean visible = s.zeroPing && s.breakFeedback && System.currentTimeMillis() < markerUntil;
        return visible ? marker : null;
    }

    public static long lastResponseMs() {
        return lastResponseMs;
    }

    public static int pendingCount() {
        return PENDING.size();
    }

    public static void clear() {
        PENDING.clear();
        marker = null;
        lastResponseMs = -1;
    }
}
