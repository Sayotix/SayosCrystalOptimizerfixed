package de.sayo.crystaloptimizer.feature;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import de.sayo.crystaloptimizer.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** Ändert ausschließlich den Render-Zustand, nie die Entity oder ihre Hitbox. */
public final class CrystalVisuals {
    private static boolean rendered;
    private static boolean transparencyHooked;

    private CrystalVisuals() {}

    public static void apply(EndCrystal crystal, EndCrystalRenderState state) {
        Settings s = ConfigManager.settings;
        state.ageInTicks = animationTime(state.ageInTicks);
        state.showsBottom &= s.crystalBase;
        if (!s.crystalBeam) {
            state.beamOffset = null;
        } else if (state.beamOffset != null) {
            state.beamOffset = state.beamOffset.scale(100.0 / s.crystalScale);
        }
        // Nur bei Sichtkontakt: ein Leuchten durch Wände wäre ein ESP-Cheat.
        LocalPlayer player = Minecraft.getInstance().player;
        if (s.crystalGlow && player != null && player.hasLineOfSight(crystal)) {
            state.outlineColor = Draw.accent();
        }
    }

    private static float animationTime(float age) {
        Settings s = ConfigManager.settings;
        if (s.staticCrystals) return 0f;
        float time = s.smoothRotation ? age : (float) Math.floor(age);
        time *= s.rotationSpeed / 100f;
        return s.reverseRotation ? -time : time;
    }

    public static void markRendered() {
        rendered = true;
    }

    public static void markTransparencyHooked() {
        transparencyHooked = true;
    }

    public static boolean transparencyUnavailable() {
        return rendered && !transparencyHooked;
    }
}
