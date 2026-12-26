package de.sayo.crystaloptimizer.hud;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.UiSettings;
import de.sayo.crystaloptimizer.feature.CrystalBreakOptimizer;
import de.sayo.crystaloptimizer.feature.InputManager;
import de.sayo.crystaloptimizer.feature.PingMonitor;
import de.sayo.crystaloptimizer.gui.HudEditorScreen;
import de.sayo.crystaloptimizer.util.Cps;
import de.sayo.crystaloptimizer.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class HudManager {
    public record Element(String id, BooleanSupplier visible, Supplier<String> text, int defaultY) {}

    public static final String[] COLOR_NAMES = {"Akzent", "Weiß", "Grün", "Rot", "Gelb", "Cyan"};
    private static final int[] COLORS = {0, 0xFFFFFF, 0x55FF55, 0xFF5555, 0xFFFF55, 0x55FFFF};
    private static final ArrayDeque<Integer> FPS = new ArrayDeque<>();
    private static int ticks;

    public static final List<Element> ELEMENTS = List.of(
            new Element("fps", () -> ui().showFps, HudManager::fpsText, 4),
            new Element("ping", () -> ui().showPing, HudManager::pingText, 19),
            new Element("place", () -> ui().showPlaceCps,
                    () -> cpsText("Place", InputManager.PLACE_CLICKS, InputManager.PLACE_CONFIRMED), 34),
            new Element("break", () -> ui().showBreakCps,
                    () -> cpsText("Break", InputManager.BREAK_CLICKS, InputManager.BREAKS_CONFIRMED), 49),
            new Element("latency", () -> ui().showLatency, HudManager::latencyText, 64),
            new Element("mode", () -> ui().showMode, HudManager::modeText, 79));

    private HudManager() {}

    private static UiSettings ui() {
        return ConfigManager.ui;
    }

    public static void tick(Minecraft mc) {
        if (++ticks % 20 != 0 || mc.getFps() <= 0) return;
        FPS.addLast(mc.getFps());
        if (FPS.size() > 60) FPS.removeFirst();
    }

    private static String fpsText() {
        int average = (int) FPS.stream().mapToInt(Integer::intValue).average().orElse(0);
        return "FPS " + Minecraft.getInstance().getFps() + " · Ø " + average;
    }

    private static String pingText() {
        if (!ConfigManager.settings.pingMonitoring || PingMonitor.current() < 0) return "Ping –";
        return "Ping " + PingMonitor.current() + " ms · Ø " + PingMonitor.average()
                + " · Spikes " + PingMonitor.spikes();
    }

    private static String cpsText(String name, Cps clicks, Cps confirmed) {
        String text = String.format(Locale.ROOT, "%s %.1f CPS · bestätigt %.1f/s",
                name, clicks.rate(), confirmed.rate());
        if (ui().showAverageCps) text += String.format(Locale.ROOT, " · Ø %.1f", clicks.average());
        if (ui().showPeakCps) text += String.format(Locale.ROOT, " · max %.1f", clicks.peak());
        return text;
    }

    private static String latencyText() {
        double input = InputManager.latencyMs();
        long response = CrystalBreakOptimizer.lastResponseMs();
        return "Input " + (input < 0 ? "–" : Math.round(input) + " ms")
                + " · Server-Antwort " + (response < 0 ? "–" : response + " ms");
    }

    private static String modeText() {
        boolean prediction = ConfigManager.settings.zeroPing && ConfigManager.settings.breakPrediction;
        return "Profil " + ui().profile + " · Vorhersage " + (prediction ? "an" : "aus");
    }

    /** @return {x, y, Breite, Höhe} in GUI-Pixeln, auf den Bildschirm begrenzt */
    public static int[] bounds(Element element) {
        Minecraft mc = Minecraft.getInstance();
        int[] position = position(element);
        float scale = ui().hudScale / 100f;
        int w = Math.round((mc.font.width(element.text().get()) + 8) * scale);
        int h = Math.round(13 * scale);
        int x = Math.max(0, Math.min(position[0], mc.getWindow().getGuiScaledWidth() - w));
        int y = Math.max(0, Math.min(position[1], mc.getWindow().getGuiScaledHeight() - h));
        return new int[]{x, y, w, h};
    }

    public static int[] position(Element element) {
        return ui().hudPositions.computeIfAbsent(element.id(), id -> new int[]{4, element.defaultY()});
    }

    public static void draw(GuiGraphics g, Element element) {
        Minecraft mc = Minecraft.getInstance();
        String text = element.text().get();
        int[] b = bounds(element);
        float scale = ui().hudScale / 100f;
        int alpha = 255 * (100 - ui().hudTransparency) / 100;
        int rgb = ui().hudColor == 0 ? Draw.accent() : COLORS[ui().hudColor];
        g.pose().pushMatrix();
        g.pose().translate(b[0], b[1]);
        g.pose().scale(scale, scale);
        if (ui().hudBackground) {
            Draw.rounded(g, 0, 0, mc.font.width(text) + 8, 13, 3, Draw.argb(alpha * 140 / 255, 0x101014));
        }
        g.drawString(mc.font, text, 4, 3, Draw.argb(alpha, rgb));
        g.pose().popMatrix();
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;

        if (ui().hudEnabled) {
            for (Element element : ELEMENTS) {
                if (element.visible().getAsBoolean()) draw(g, element);
            }
        }

        CrystalBreakOptimizer.Marker marker = CrystalBreakOptimizer.marker();
        if (marker != null) {
            int color = switch (marker) {
                case SENT -> 0xFFFFCC33;
                case CONFIRMED -> 0xFF44DD66;
                case FAILED -> 0xFFFF4455;
            };
            int x = g.guiWidth() / 2 + 5;
            int y = g.guiHeight() / 2 - 8;
            g.fill(x, y, x + 3, y + 3, color);
        }

        if (ConfigManager.settings.inputDebug) {
            double latency = InputManager.latencyMs();
            String[] lines = {
                    "Klick bis Verarbeitung: " + (latency < 0 ? "–" : String.format(Locale.ROOT, "%.1f ms", latency)),
                    "Verworfene Klicks: " + InputManager.filtered(),
                    "Unbestätigte Breaks: " + CrystalBreakOptimizer.pendingCount()
            };
            for (int i = 0; i < lines.length; i++) {
                g.drawString(mc.font, lines[i], g.guiWidth() - mc.font.width(lines[i]) - 4, 4 + i * 10, 0xFFFFFFFF);
            }
        }
    }
}
