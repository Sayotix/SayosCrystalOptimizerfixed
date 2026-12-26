package de.sayo.crystaloptimizer.gui;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import de.sayo.crystaloptimizer.config.UiSettings;
import de.sayo.crystaloptimizer.feature.AudioManager;
import de.sayo.crystaloptimizer.feature.CrystalVisuals;
import de.sayo.crystaloptimizer.hud.HudManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

import java.util.List;

final class OptionList {
    record Category(String name, List<Option> options) {}

    private OptionList() {}

    static List<Category> create(ClickGuiScreen screen) {
        Option.Binder<Settings> p = new Option.Binder<>(
                () -> ConfigManager.settings, () -> ConfigManager.preset(ConfigManager.ui.profile));
        Option.Binder<UiSettings> u = new Option.Binder<>(() -> ConfigManager.ui, UiSettings::new);
        Minecraft mc = Minecraft.getInstance();

        return List.of(
                new Category("Crystal Break", List.of(
                        p.toggle("Zero-Ping-Optimierung", "Hauptschalter für die optischen Break-Hilfen. Der echte Ping bleibt gleich.",
                                s -> s.zeroPing, (s, v) -> s.zeroPing = v),
                        p.toggle("Visuelle Break-Vorhersage", "Blendet den getroffenen Crystal sofort aus. Er bleibt anvisierbar, bis der Server ihn entfernt, und erscheint ohne Bestätigung wieder.",
                                s -> s.breakPrediction, (s, v) -> s.breakPrediction = v),
                        p.toggle("Break-Feedback", "Punkt am Fadenkreuz: gelb = gesendet, grün = bestätigt, rot = nicht bestätigt.",
                                s -> s.breakFeedback, (s, v) -> s.breakFeedback = v),
                        p.toggle("Doppelangriffe sperren", "Verwirft weitere Angriffe auf einen Crystal, solange die Antwort aussteht.",
                                s -> s.duplicateAttackGuard, (s, v) -> s.duplicateAttackGuard = v))),
                new Category("Ping", List.of(
                        p.toggle("Ping-Monitoring", "Misst aktuellen und mittleren Ping und zählt Spikes.",
                                s -> s.pingMonitoring, (s, v) -> s.pingMonitoring = v),
                        p.toggle("Genaue Messung", "Sendet 1 Vanilla-Ping-Paket pro Sekunde. Aus: Tab-Listen-Wert, den der Server nur selten aktualisiert.",
                                s -> s.precisePing, (s, v) -> s.precisePing = v),
                        p.toggle("Automatische Kompensation", "Passt an den gemessenen Ping an, wie lange die Vorhersage auf Bestätigung wartet.",
                                s -> s.autoCompensation, (s, v) -> s.autoCompensation = v),
                        p.slider("Kompensationsstärke", "Mehr = längere Wartezeit, bevor ein Crystal wieder erscheint.", 0, 100, 5, " %",
                                s -> s.compensationStrength, (s, v) -> s.compensationStrength = v),
                        p.toggle("Spike-Schutz", "Rechnet bei Spikes mit dem höheren aktuellen Ping statt mit dem Mittel.",
                                s -> s.spikeProtection, (s, v) -> s.spikeProtection = v),
                        p.toggle("High-Ping-Modus", "Zusätzliche 250 ms Wartezeit.",
                                s -> s.highPingMode, (s, v) -> s.highPingMode = v))),
                new Category("FPS", List.of(
                        p.toggle("Explosions-Optimizer", "Begrenzt Partikel aller Explosionen (auch TNT, Betten, Anker).",
                                s -> s.explosionOptimizer, (s, v) -> s.explosionOptimizer = v),
                        p.toggle("Explosions-Partikel", "Aus: keine Explosionspartikel.",
                                s -> s.explosionParticles, (s, v) -> s.explosionParticles = v),
                        p.slider("Partikelmenge", "Anteil der erzeugten Explosionspartikel.", 0, 100, 5, " %",
                                s -> s.particleAmount, (s, v) -> s.particleAmount = v),
                        p.toggle("Dynamische Reduktion", "Regelt die Menge schrittweise, wenn die FPS unter das Ziel fallen.",
                                s -> s.dynamicReduction, (s, v) -> s.dynamicReduction = v),
                        p.toggle("Low-FPS-Schutz", "Unter 60 % der Ziel-FPS gar keine Explosionspartikel.",
                                s -> s.lowFpsProtection, (s, v) -> s.lowFpsProtection = v),
                        p.slider("Ziel-FPS", "Sollte unter deinem FPS-Limit liegen.", 30, 360, 10, "",
                                s -> s.targetFps, (s, v) -> s.targetFps = v),
                        p.toggle("Minimale Explosion", "Eine einzelne Wolke statt der Wolkenkette.",
                                s -> s.minimalExplosion, (s, v) -> s.minimalExplosion = v),
                        p.toggle("Block-Trümmerpartikel", "Kleine Rauch- und Staubpartikel an zerstörten Blöcken.",
                                s -> s.blockDebris, (s, v) -> s.blockDebris = v))),
                new Category("Visuals", visuals(p)),
                new Category("Audio", List.of(
                        p.choice("Sound-Preset", "Default, Soft, Low oder Sharp.", AudioManager.PRESETS,
                                s -> s.soundPreset, (s, v) -> AudioManager.applyPreset(v)),
                        p.toggle("Explosionssound", "Gilt auch für TNT, Betten und Anker (gleicher Sound).",
                                s -> s.explosionSound, (s, v) -> s.explosionSound = v),
                        p.slider("Lautstärke", "100 % ist das Maximum, das Minecraft abspielt.", 0, 100, 5, " %",
                                s -> s.explosionVolume, (s, v) -> s.explosionVolume = v),
                        p.slider("Tonhöhe", "Minecraft begrenzt die Tonhöhe auf 0,5 bis 2,0.", 50, 200, 5, " %",
                                s -> s.explosionPitch, (s, v) -> s.explosionPitch = v),
                        Option.button(() -> "Sound testen", "Spielt den Explosionssound mit deinen Einstellungen ab.",
                                AudioManager::preview))),
                new Category("Input", List.of(
                        p.toggle("Rechtsklick halten: Crystals platzieren",
                                "Wiederholt den normalen Rechtsklick, solange du einen Endkristall hältst. Funktioniert nur bei gehaltenem Rechtsklick.",
                                s -> s.holdToPlaceCrystals, (s, v) -> s.holdToPlaceCrystals = v),
                        p.slider("Crystal-Platziergeschwindigkeit",
                                "Wiederholrate beim Halten: 5 bis 10 Klicks pro Sekunde.",
                                5, 10, 1, " CPS",
                                s -> s.crystalPlaceCps, (s, v) -> s.crystalPlaceCps = v),
                        p.toggle("Eingabefilter", "Verwirft Crystal-Klicks, die schneller als das Intervall aufeinander folgen.",
                                s -> s.inputFilter, (s, v) -> s.inputFilter = v),
                        p.slider("Filterintervall", "In Ticks (1 Tick = 50 ms).", 0, 10, 1, " Ticks",
                                s -> s.filterTicks, (s, v) -> s.filterTicks = v),
                        p.toggle("Doppelklick-Schutz", "Verwirft Prellen der Maustaste (unter 20 ms).",
                                s -> s.duplicateInput, (s, v) -> s.duplicateInput = v),
                        p.toggle("Debug-Overlay", "Zeigt Verarbeitungszeit, verworfene Klicks und offene Breaks.",
                                s -> s.inputDebug, (s, v) -> s.inputDebug = v),
                        p.slider("CPS-Messfenster", "Zeitraum für den CPS-Wert.", 1, 5, 1, " s",
                                s -> s.cpsWindow, (s, v) -> s.cpsWindow = v))),
                new Category("HUD", List.of(
                        u.toggle("HUD anzeigen", "Schaltet alle HUD-Elemente.", s -> s.hudEnabled, (s, v) -> s.hudEnabled = v),
                        Option.button(() -> "HUD-Editor öffnen", "Elemente frei verschieben.",
                                () -> mc.setScreen(new HudEditorScreen(screen))),
                        u.slider("Skalierung", "Größe des HUDs.", 50, 200, 10, " %", s -> s.hudScale, (s, v) -> s.hudScale = v),
                        u.slider("Transparenz", "Transparenz des HUDs.", 0, 100, 5, " %",
                                s -> s.hudTransparency, (s, v) -> s.hudTransparency = v),
                        u.toggle("Hintergrund", "Dunkler Kasten hinter dem Text.", s -> s.hudBackground, (s, v) -> s.hudBackground = v),
                        u.choice("Textfarbe", "Farbe des HUD-Texts.", HudManager.COLOR_NAMES,
                                s -> s.hudColor, (s, v) -> s.hudColor = v),
                        u.toggle("FPS", "Aktuelle und mittlere FPS.", s -> s.showFps, (s, v) -> s.showFps = v),
                        u.toggle("Ping", "Ping, Mittelwert und Spikes.", s -> s.showPing, (s, v) -> s.showPing = v),
                        u.toggle("Place-CPS", "Echte Klicks und vom Server bestätigte Crystals.",
                                s -> s.showPlaceCps, (s, v) -> s.showPlaceCps = v),
                        u.toggle("Break-CPS", "Echte Klicks und bestätigte Breaks.",
                                s -> s.showBreakCps, (s, v) -> s.showBreakCps = v),
                        u.toggle("Ø CPS", "Durchschnitt über aktive Phasen.", s -> s.showAverageCps, (s, v) -> s.showAverageCps = v),
                        u.toggle("Max CPS", "Höchster Wert dieser Sitzung.", s -> s.showPeakCps, (s, v) -> s.showPeakCps = v),
                        u.toggle("Latenz", "Klick-Verarbeitung und letzte Server-Antwort.",
                                s -> s.showLatency, (s, v) -> s.showLatency = v),
                        u.toggle("Aktiver Modus", "Profil und Vorhersage-Status.", s -> s.showMode, (s, v) -> s.showMode = v))),
                new Category("Allgemein", general(screen, u, mc)));
    }

    private static List<Option> visuals(Option.Binder<Settings> p) {
        Option transparency = p.slider("Transparenz", "Durchsichtigkeit des Crystals.", 0, 100, 5, " %",
                s -> s.crystalTransparency, (s, v) -> s.crystalTransparency = v);
        if (CrystalVisuals.transparencyUnavailable()) {
            transparency = Option.button(() -> "Transparenz: hier nicht verfügbar",
                    "Der Render-Hook greift in dieser Umgebung nicht.", () -> {});
        }
        return List.of(
                p.toggle("Statische Crystals", "Keine Drehung und kein Auf-und-ab.",
                        s -> s.staticCrystals, (s, v) -> s.staticCrystals = v),
                p.slider("Animationstempo", "Tempo von Drehung und Auf-und-ab.", 0, 500, 10, " %",
                        s -> s.rotationSpeed, (s, v) -> s.rotationSpeed = v),
                p.toggle("Rückwärts drehen", "Kehrt die Animation um.",
                        s -> s.reverseRotation, (s, v) -> s.reverseRotation = v),
                p.toggle("Flüssige Rotation", "Aus: Animation nur in Tick-Schritten.",
                        s -> s.smoothRotation, (s, v) -> s.smoothRotation = v),
                p.slider("Größe", "Nur optisch, die Hitbox bleibt gleich.", 25, 200, 5, " %",
                        s -> s.crystalScale, (s, v) -> s.crystalScale = v),
                transparency,
                p.toggle("Glow", "Umriss in Akzentfarbe, nur bei Sichtkontakt.",
                        s -> s.crystalGlow, (s, v) -> s.crystalGlow = v),
                p.toggle("Strahl anzeigen", "Heilstrahl der Crystals im End.",
                        s -> s.crystalBeam, (s, v) -> s.crystalBeam = v),
                p.toggle("Sockel anzeigen", "Aus: minimales Rendering ohne Sockel.",
                        s -> s.crystalBase, (s, v) -> s.crystalBase = v),
                p.slider("Explosionsgröße", "Größe der Explosionswolken.", 0, 200, 10, " %",
                        s -> s.explosionSize, (s, v) -> s.explosionSize = v),
                p.toggle("Kurze Explosion", "Wolken verschwinden schon nach 4 Ticks.",
                        s -> s.shortExplosion, (s, v) -> s.shortExplosion = v));
    }

    private static List<Option> general(ClickGuiScreen screen, Option.Binder<UiSettings> u, Minecraft mc) {
        Option profile = new Option(Option.Type.CHOICE, () -> "Profil", "Wechselt die PvP-Einstellungen.",
                0, ConfigManager.PROFILES.length - 1, 1,
                () -> List.of(ConfigManager.PROFILES).indexOf(ConfigManager.ui.profile),
                v -> ConfigManager.switchProfile(ConfigManager.PROFILES[v]),
                null, v -> ConfigManager.PROFILES[v], null);
        return List.of(
                profile,
                u.slider("GUI-Größe", "Größe dieses Menüs.", 50, 150, 5, " %", s -> s.guiScale, (s, v) -> s.guiScale = v),
                u.slider("Animationstempo", "0 % schaltet Animationen ab.", 0, 200, 10, " %",
                        s -> s.animationSpeed, (s, v) -> s.animationSpeed = v),
                u.slider("Hintergrund-Transparenz", "Durchsichtigkeit des Menüs.", 0, 100, 5, " %",
                        s -> s.backgroundTransparency, (s, v) -> s.backgroundTransparency = v),
                u.slider("Akzent Rot", "Akzentfarbe.", 0, 255, 1, "", s -> s.accentRed, (s, v) -> s.accentRed = v),
                u.slider("Akzent Grün", "Akzentfarbe.", 0, 255, 1, "", s -> s.accentGreen, (s, v) -> s.accentGreen = v),
                u.slider("Akzent Blau", "Akzentfarbe.", 0, 255, 1, "", s -> s.accentBlue, (s, v) -> s.accentBlue = v),
                Option.button(() -> "Profil exportieren", "Kopiert das Profil als JSON in die Zwischenablage.", () -> {
                    mc.keyboardHandler.setClipboard(ConfigManager.exportProfile());
                    screen.status("Profil in die Zwischenablage kopiert");
                }),
                Option.button(() -> "Profil importieren", "Überschreibt das aktive Profil mit JSON aus der Zwischenablage.", () ->
                        screen.status(ConfigManager.importProfile(mc.keyboardHandler.getClipboard())
                                ? "Profil importiert" : "Zwischenablage enthält kein gültiges Profil")),
                Option.button(() -> "Tastenbelegung öffnen", "Hier änderst du die Menü-Taste (Standard: K).",
                        () -> mc.setScreen(new KeyBindsScreen(screen, mc.options))),
                Option.button(() -> "Speichern", "Gespeichert wird auch automatisch.", () -> {
                    ConfigManager.save();
                    screen.status("Gespeichert");
                }),
                Option.button(() -> screen.confirmingReset() ? "Wirklich? Nochmal klicken" : "Alles zurücksetzen",
                        "Setzt Menü, HUD und das aktive Profil zurück.", screen::resetAll));
    }
}
