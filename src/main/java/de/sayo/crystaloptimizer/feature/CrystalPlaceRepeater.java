package de.sayo.crystaloptimizer.feature;

import com.mojang.blaze3d.platform.InputConstants;
import de.sayo.crystaloptimizer.config.ConfigManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * Wiederholt die Use-Eingabe nur, solange die rechte Maustaste gehalten wird
 * und ein Endkristall gehalten wird. Die Frequenz ist auf 5 bis 10 CPS begrenzt.
 */
public final class CrystalPlaceRepeater {
    private static long nextClickAt;
    private static boolean wasHeld;
    private static boolean generating;

    private CrystalPlaceRepeater() {}

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.screen != null
                || !ConfigManager.settings.holdToPlaceCrystals) {
            reset();
            return;
        }

        boolean crystalHeld = mc.player.getMainHandItem().is(Items.END_CRYSTAL)
                || mc.player.getOffhandItem().is(Items.END_CRYSTAL);
        boolean rightMouseDown = GLFW.glfwGetMouseButton(
                mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean held = crystalHeld && rightMouseDown;

        if (!held) {
            reset();
            return;
        }

        long now = System.nanoTime();
        if (!wasHeld) {
            wasHeld = true;
            nextClickAt = now + intervalNanos();
            return; // Der erste normale Rechtsklick wurde bereits verarbeitet.
        }

        if (now >= nextClickAt) {
            InputConstants.Key useKey = KeyBindingHelper.getBoundKeyOf(mc.options.keyUse);
            generating = true;
            try {
                KeyMapping.click(useKey);
            } finally {
                generating = false;
            }
            nextClickAt = now + intervalNanos();
        }
    }

    private static long intervalNanos() {
        int cps = Math.max(5, Math.min(10, ConfigManager.settings.crystalPlaceCps));
        return 1_000_000_000L / cps;
    }

    public static boolean isGenerating() {
        return generating;
    }

    public static void reset() {
        wasHeld = false;
        nextClickAt = 0L;
        generating = false;
    }
}
