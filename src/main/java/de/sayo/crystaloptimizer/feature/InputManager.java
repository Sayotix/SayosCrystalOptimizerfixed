package de.sayo.crystaloptimizer.feature;

import com.mojang.blaze3d.platform.InputConstants;
import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import de.sayo.crystaloptimizer.util.Cps;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.HashMap;
import java.util.Map;

/** Zählt und filtert Crystal-Eingaben, einschließlich der optionalen Haltefunktion. */
public final class InputManager {
    public static final Cps PLACE_CLICKS = new Cps();
    public static final Cps PLACE_CONFIRMED = new Cps();
    public static final Cps BREAK_CLICKS = new Cps();
    public static final Cps BREAKS_CONFIRMED = new Cps();

    /** Zielblock eines erwarteten Crystals -> Ablaufzeit */
    private static final Map<Long, Long> EXPECTED = new HashMap<>();
    private static long lastUse;
    private static long lastAttack;
    private static long useStamp;
    private static long attackStamp;
    private static double latencyMs = -1;
    private static int filtered;

    private InputManager() {}

    private static boolean holdsCrystal(Player player) {
        return player.getMainHandItem().is(Items.END_CRYSTAL) || player.getOffhandItem().is(Items.END_CRYSTAL);
    }

    /** @return false, wenn der Klick als Doppeleingabe verworfen werden soll */
    public static boolean onClick(InputConstants.Key key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return true;
        boolean place = key.equals(KeyBindingHelper.getBoundKeyOf(mc.options.keyUse)) && holdsCrystal(mc.player);
        boolean attack = key.equals(KeyBindingHelper.getBoundKeyOf(mc.options.keyAttack))
                && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof EndCrystal;
        if (!place && !attack) return true;

        if (place && CrystalPlaceRepeater.isGenerating()) {
            lastUse = System.currentTimeMillis();
            useStamp = System.nanoTime();
            PLACE_CLICKS.add();
            return true;
        }

        Settings s = ConfigManager.settings;
        long now = System.currentTimeMillis();
        long minimum = s.duplicateInput ? 20 : 0;
        if (s.inputFilter) minimum = Math.max(minimum, s.filterTicks * 50L);
        if (now - (place ? lastUse : lastAttack) < minimum) {
            filtered++;
            return false;
        }
        if (place) {
            lastUse = now;
            useStamp = System.nanoTime();
            PLACE_CLICKS.add();
        } else {
            lastAttack = now;
            attackStamp = System.nanoTime();
            BREAK_CLICKS.add();
        }
        return true;
    }

    private static void measure(long stamp) {
        if (stamp == 0) return;
        double ms = (System.nanoTime() - stamp) / 1_000_000.0;
        if (ms < 1000) latencyMs = ms;
    }

    public static void onUseProcessed(Minecraft mc) {
        measure(useStamp);
        useStamp = 0;
        if (mc.player != null && holdsCrystal(mc.player) && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            EXPECTED.put(hit.getBlockPos().above().asLong(),
                    System.currentTimeMillis() + PingMonitor.timeoutMs() + 500);
        }
    }

    public static void onAttackProcessed() {
        measure(attackStamp);
        attackStamp = 0;
    }

    public static void onEntityLoad(Entity entity) {
        if (!(entity instanceof EndCrystal)) return;
        Long deadline = EXPECTED.remove(entity.blockPosition().asLong());
        if (deadline != null && System.currentTimeMillis() < deadline) PLACE_CONFIRMED.add();
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        EXPECTED.values().removeIf(deadline -> now >= deadline);
        PLACE_CLICKS.sample();
        PLACE_CONFIRMED.sample();
        BREAK_CLICKS.sample();
        BREAKS_CONFIRMED.sample();
    }

    public static double latencyMs() {
        return latencyMs;
    }

    public static int filtered() {
        return filtered;
    }

    public static void clear() {
        EXPECTED.clear();
        PLACE_CLICKS.clear();
        PLACE_CONFIRMED.clear();
        BREAK_CLICKS.clear();
        BREAKS_CONFIRMED.clear();
        latencyMs = -1;
        filtered = 0;
        lastUse = 0L;
        lastAttack = 0L;
        useStamp = 0L;
        attackStamp = 0L;
        CrystalPlaceRepeater.reset();
    }
}
