package de.sayo.crystaloptimizer.feature;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/**
 * Passt nur den Explosionssound an (minecraft:entity.generic.explode).
 * Denselben Sound nutzen auch TNT, Betten und Anker.
 */
public final class AudioManager {
    public static final String[] PRESETS = {"Default", "Soft", "Low", "Sharp"};
    private static boolean playingExplosion;

    private AudioManager() {}

    public static void applyPreset(int preset) {
        Settings s = ConfigManager.settings;
        s.soundPreset = preset;
        s.explosionVolume = preset == 1 ? 40 : 100;
        s.explosionPitch = switch (preset) {
            case 1 -> 90;
            case 2 -> 80;
            case 3 -> 135;
            default -> 100;
        };
    }

    private static boolean isExplosion(SoundInstance sound) {
        return sound.getIdentifier().equals(SoundEvents.GENERIC_EXPLODE.value().location());
    }

    public static void begin(SoundInstance sound) {
        playingExplosion = isExplosion(sound);
    }

    public static void end() {
        playingExplosion = false;
    }

    public static float volume(float original) {
        if (!playingExplosion) return original;
        Settings s = ConfigManager.settings;
        return s.explosionSound ? original * s.explosionVolume / 100f : 0f;
    }

    public static float pitch(SoundInstance sound, float original) {
        int percent = ConfigManager.settings.explosionPitch;
        if (percent == 100 || !isExplosion(sound)) return original;
        return Mth.clamp(original * percent / 100f, 0.5f, 2f);
    }

    public static void preview() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.GENERIC_EXPLODE.value(), 0.7f, 1f));
    }
}
