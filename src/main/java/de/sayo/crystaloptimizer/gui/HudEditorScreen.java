package de.sayo.crystaloptimizer.gui;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.hud.HudManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudManager.Element dragging;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD-Editor"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        String hint = "Elemente mit der Maus ziehen · ESC = zurück";
        g.drawString(font, hint, (width - font.width(hint)) / 2, height / 2 - 20, 0xFFFFFFFF);
        for (HudManager.Element element : HudManager.ELEMENTS) {
            if (!element.visible().getAsBoolean()) continue;
            int[] b = HudManager.bounds(element);
            g.fill(b[0] - 1, b[1] - 1, b[0] + b[2] + 1, b[1] + b[3] + 1, 0x60FFFFFF);
            HudManager.draw(g, element);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (HudManager.Element element : HudManager.ELEMENTS) {
            if (!element.visible().getAsBoolean()) continue;
            int[] b = HudManager.bounds(element);
            if (event.x() >= b[0] && event.x() < b[0] + b[2] && event.y() >= b[1] && event.y() < b[1] + b[3]) {
                dragging = element;
                offsetX = (int) event.x() - b[0];
                offsetY = (int) event.y() - b[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return false;
        int[] position = HudManager.position(dragging);
        position[0] = Math.max(0, (int) event.x() - offsetX);
        position[1] = Math.max(0, (int) event.y() - offsetY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        ConfigManager.save();
        return true;
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
