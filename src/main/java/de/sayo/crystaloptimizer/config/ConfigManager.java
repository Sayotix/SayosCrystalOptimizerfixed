package de.sayo.crystaloptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;

public final class ConfigManager {
    public static final String[] PROFILES = {"Default", "Performance", "High Ping", "Custom"};
    private static final Logger LOG = LoggerFactory.getLogger("sayoscrystaloptimizer");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Settings settings = new Settings();
    public static UiSettings ui = new UiSettings();

    private ConfigManager() {}

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("sayoscrystaloptimizer");
    }

    private static Path profileFile(String name) {
        return dir().resolve("profiles").resolve(name + ".json");
    }

    public static void load() {
        ui = read(dir().resolve("ui.json"), UiSettings.class, new UiSettings());
        sanitizeUi();
        for (String name : PROFILES) {
            if (!Files.exists(profileFile(name))) write(profileFile(name), preset(name));
        }
        settings = read(profileFile(ui.profile), Settings.class, preset(ui.profile));
        sanitize();
    }

    public static void save() {
        write(dir().resolve("ui.json"), ui);
        write(profileFile(ui.profile), settings);
    }

    public static void switchProfile(String name) {
        save();
        ui.profile = name;
        settings = read(profileFile(name), Settings.class, preset(name));
        sanitize();
        save();
    }

    public static Settings preset(String name) {
        Settings s = new Settings();
        if (name.equals("Performance")) {
            s.particleAmount = 30;
            s.minimalExplosion = true;
            s.blockDebris = false;
            s.shortExplosion = true;
            s.crystalBase = false;
            s.crystalBeam = false;
        } else if (name.equals("High Ping")) {
            s.highPingMode = true;
            s.compensationStrength = 75;
        }
        return s;
    }

    public static void resetAll() {
        String profile = ui.profile;
        ui = new UiSettings();
        ui.profile = profile;
        settings = preset(profile);
        save();
    }

    public static String exportProfile() {
        return GSON.toJson(settings);
    }

    public static boolean importProfile(String json) {
        try {
            JsonObject object = JsonParser.parseString(json).getAsJsonObject();
            if (!object.has("zeroPing")) return false;
            settings = GSON.fromJson(object, Settings.class);
            sanitize();
            save();
            return true;
        } catch (JsonParseException | IllegalStateException | UnsupportedOperationException e) {
            return false;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void sanitize() {
        Settings s = settings;
        s.compensationStrength = clamp(s.compensationStrength, 0, 100);
        s.particleAmount = clamp(s.particleAmount, 0, 100);
        s.targetFps = clamp(s.targetFps, 30, 360);
        s.rotationSpeed = clamp(s.rotationSpeed, 0, 500);
        s.crystalScale = clamp(s.crystalScale, 25, 200);
        s.crystalTransparency = clamp(s.crystalTransparency, 0, 100);
        s.explosionSize = clamp(s.explosionSize, 0, 200);
        s.soundPreset = clamp(s.soundPreset, 0, 3);
        s.explosionVolume = clamp(s.explosionVolume, 0, 100);
        s.explosionPitch = clamp(s.explosionPitch, 50, 200);
        s.filterTicks = clamp(s.filterTicks, 0, 10);
        s.cpsWindow = clamp(s.cpsWindow, 1, 5);\n        s.crystalPlaceCps = clamp(s.crystalPlaceCps, 5, 10);
    }

    private static void sanitizeUi() {
        if (!List.of(PROFILES).contains(ui.profile)) ui.profile = "Default";
        if (ui.hudPositions == null) ui.hudPositions = new HashMap<>();
        ui.hudPositions.values().removeIf(p -> p == null || p.length != 2);
        ui.guiScale = clamp(ui.guiScale, 50, 150);
        ui.animationSpeed = clamp(ui.animationSpeed, 0, 200);
        ui.backgroundTransparency = clamp(ui.backgroundTransparency, 0, 100);
        ui.hudScale = clamp(ui.hudScale, 50, 200);
        ui.hudTransparency = clamp(ui.hudTransparency, 0, 100);
        ui.hudColor = clamp(ui.hudColor, 0, 5);
    }

    private static <T> T read(Path path, Class<T> type, T fallback) {
        if (!Files.exists(path)) return fallback;
        try {
            T value = GSON.fromJson(Files.readString(path), type);
            return value != null ? value : fallback;
        } catch (IOException | JsonParseException e) {
            LOG.warn("Konfiguration {} ist unlesbar, nutze Standardwerte", path, e);
            try {
                Files.copy(path, path.resolveSibling(path.getFileName() + ".defekt"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                LOG.warn("Sicherungskopie von {} fehlgeschlagen", path);
            }
            return fallback;
        }
    }

    private static void write(Path path, Object value) {
        try {
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(value));
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Konfiguration {} konnte nicht gespeichert werden", path, e);
        }
    }
}
