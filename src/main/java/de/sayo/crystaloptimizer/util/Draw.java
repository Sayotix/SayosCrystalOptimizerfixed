package de.sayo.crystaloptimizer.util;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.UiSettings;
import net.minecraft.client.gui.GuiGraphics;

public final class Draw {
    private Draw() {}

    public static int argb(int alpha, int rgb) {
        return (alpha & 0xFF) << 24 | (rgb & 0xFFFFFF);
    }

    public static int accent() {
        UiSettings ui = ConfigManager.ui;
        return argb(255, (ui.accentRed & 0xFF) << 16 | (ui.accentGreen & 0xFF) << 8 | (ui.accentBlue & 0xFF));
    }

    public static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }
}
