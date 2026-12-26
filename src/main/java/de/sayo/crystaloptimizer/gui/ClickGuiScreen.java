package de.sayo.crystaloptimizer.gui;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.util.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private static final int W = 420, H = 238, SIDE = 108, ROW = 17, TOP = 28, ROWS = 11, TRACK = 80;
    private static int category;

    private final List<OptionList.Category> categories;
    private final Map<Option, Float> knobs = new HashMap<>();
    private String search = "";
    private String status = "";
    private int scroll;
    private Option dragging;
    private float dragScale = 1f;
    private boolean confirmReset;
    private long lastFrame = System.nanoTime();

    public ClickGuiScreen() {
        super(Component.literal("Sayo's Crystal Optimizer"));
        this.categories = OptionList.create(this);
    }

    void status(String message) {
        status = message;
    }

    boolean confirmingReset() {
        return confirmReset;
    }

    void resetAll() {
        if (confirmReset) {
            ConfigManager.resetAll();
            status = "Alles zurückgesetzt";
        }
        confirmReset = !confirmReset;
    }

    /** Während eines Slider-Zugs bleibt die Größe fest, sonst springt der GUI-Größe-Regler. */
    private float uiScale() {
        if (dragging != null) return dragScale;
        return Math.min(ConfigManager.ui.guiScale / 100f, Math.min((width - 4f) / W, (height - 4f) / H));
    }

    private double localX(double x) {
        return (x - width / 2.0) / uiScale() + W / 2.0;
    }

    private double localY(double y) {
        return (y - height / 2.0) / uiScale() + H / 2.0;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private List<Option> visibleOptions() {
        if (search.isEmpty()) return categories.get(category).options();
        String query = search.toLowerCase(Locale.ROOT);
        return categories.stream()
                .flatMap(c -> c.options().stream())
                .filter(o -> o.label().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;

        float scale = uiScale();
        double mx = localX(mouseX), my = localY(mouseY);
        int accent = Draw.accent();
        int alpha = 255 * (100 - ConfigManager.ui.backgroundTransparency) / 100;

        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f);
        g.pose().scale(scale, scale);
        g.pose().translate(-W / 2f, -H / 2f);

        Draw.rounded(g, 0, 0, W, H, 8, Draw.argb(alpha, 0x101016));
        Draw.rounded(g, 4, TOP - 4, SIDE - 4, H - TOP, 6, Draw.argb(alpha, 0x181822));
        g.drawString(font, "Sayo's Crystal Optimizer", 10, 9, accent);
        Draw.rounded(g, W - 148, 5, 140, 15, 4, 0xFF20202C);
        g.drawString(font, search.isEmpty() ? "Suchen: einfach tippen" : search + "_", W - 143, 9,
                search.isEmpty() ? 0xFF6C6C7A : 0xFFFFFFFF);

        for (int i = 0; i < categories.size(); i++) {
            int y = TOP + i * 20;
            boolean active = i == category && search.isEmpty();
            if (active || inside(mx, my, 8, y, SIDE - 12, 18)) {
                Draw.rounded(g, 8, y, SIDE - 12, 18, 5, active ? accent : 0xFF2A2A38);
            }
            g.drawString(font, categories.get(i).name(), 14, y + 5, 0xFFFFFFFF);
        }
        boolean resetHover = inside(mx, my, 8, H - 24, SIDE - 12, 18);
        Draw.rounded(g, 8, H - 24, SIDE - 12, 18, 5, resetHover ? 0xFF4A2C34 : 0xFF2A1E24);
        g.drawString(font, "Zurücksetzen", 14, H - 19, 0xFFFFB0B8);

        List<Option> options = visibleOptions();
        scroll = Math.max(0, Math.min(scroll, options.size() - ROWS));
        Option hovered = null;
        for (int i = 0; i < ROWS && i + scroll < options.size(); i++) {
            Option option = options.get(i + scroll);
            int y = TOP + i * ROW;
            boolean hover = inside(mx, my, SIDE + 6, y, W - SIDE - 14, ROW);
            if (hover) hovered = option;
            renderRow(g, option, y, hover, accent, dt);
        }
        if (options.size() > ROWS) {
            int track = ROWS * ROW;
            int thumb = Math.max(12, track * ROWS / options.size());
            int thumbY = TOP + (track - thumb) * scroll / (options.size() - ROWS);
            Draw.rounded(g, W - 6, thumbY, 3, thumb, 1, 0xFF6C6C7A);
        }
        g.drawString(font, status, SIDE + 10, H - 14, 0xFF9A9AAB);
        g.pose().popMatrix();

        if (hovered != null && dragging == null) {
            g.setTooltipForNextFrame(font, font.split(Component.literal(hovered.tooltip()), 220), mouseX, mouseY);
        }
    }

    private void renderRow(GuiGraphics g, Option option, int y, boolean hover, int accent, float dt) {
        int x = SIDE + 6, w = W - SIDE - 14, right = x + w - 4;
        String label = option.label();
        if (option.type() == Option.Type.BUTTON) {
            Draw.rounded(g, x, y, w, ROW - 2, 5, hover ? accent : 0xFF262634);
            g.drawString(font, label, x + (w - font.width(label)) / 2, y + 4, 0xFFFFFFFF);
            return;
        }
        if (hover) Draw.rounded(g, x, y, w, ROW - 1, 4, 0xFF1F1F2B);
        g.drawString(font, label, x + 4, y + 4, 0xFFE8E8F0);

        switch (option.type()) {
            case TOGGLE -> {
                float target = option.value();
                float speed = ConfigManager.ui.animationSpeed / 100f * 14f;
                float knob = knobs.getOrDefault(option, target);
                knob = speed <= 0 ? target : knob + (target - knob) * Math.min(1f, dt * speed);
                knobs.put(option, knob);
                Draw.rounded(g, right - 22, y + 2, 22, 11, 5, target == 1 ? accent : 0xFF3A3A48);
                Draw.rounded(g, right - 20 + Math.round(knob * 11), y + 4, 7, 7, 3, 0xFFFFFFFF);
            }
            case SLIDER -> {
                int trackX = right - TRACK;
                int filled = Math.round(TRACK * (option.value() - option.min()) / (float) (option.max() - option.min()));
                Draw.rounded(g, trackX, y + 6, TRACK, 3, 1, 0xFF3A3A48);
                g.fill(trackX, y + 6, trackX + filled, y + 9, accent);
                Draw.rounded(g, trackX + filled - 3, y + 3, 7, 9, 3, 0xFFFFFFFF);
                String text = option.display();
                g.drawString(font, text, trackX - 8 - font.width(text), y + 4, 0xFFB8B8C8);
            }
            case CHOICE -> {
                String text = "< " + option.display() + " >";
                g.drawString(font, text, right - font.width(text), y + 4, accent);
            }
            default -> { }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return false;
        double mx = localX(event.x()), my = localY(event.y());
        for (int i = 0; i < categories.size(); i++) {
            if (inside(mx, my, 8, TOP + i * 20, SIDE - 12, 18)) {
                category = i;
                search = "";
                scroll = 0;
                confirmReset = false;
                return true;
            }
        }
        if (inside(mx, my, 8, H - 24, SIDE - 12, 18)) {
            categories.get(category).options().forEach(Option::reset);
            status = "Kategorie zurückgesetzt";
            ConfigManager.save();
            return true;
        }
        List<Option> options = visibleOptions();
        int row = (int) Math.floor((my - TOP) / ROW);
        if (mx < SIDE + 6 || mx > W - 8 || row < 0 || row >= ROWS || row + scroll >= options.size()) return false;
        Option option = options.get(row + scroll);
        switch (option.type()) {
            case TOGGLE -> option.set(1 - option.value());
            case CHOICE -> option.set((option.value() + 1) % (option.max() + 1));
            case BUTTON -> option.action().run();
            case SLIDER -> {
                if (mx < W - 12 - TRACK - 6) return true;
                dragScale = uiScale();
                dragging = option;
                drag(mx);
            }
        }
        return true;
    }

    private void drag(double mx) {
        int trackX = W - 12 - TRACK;
        double fraction = Math.max(0, Math.min(1, (mx - trackX) / TRACK));
        int steps = (int) Math.round(fraction * (dragging.max() - dragging.min()) / dragging.step());
        dragging.set(dragging.min() + steps * dragging.step());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return false;
        drag(localX(event.x()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        ConfigManager.save();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!search.isEmpty() && event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        if (!search.isEmpty() && event.key() == GLFW.GLFW_KEY_ESCAPE) {
            search = "";
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int code = event.codepoint();
        if (code < 32 || code == 127 || code == 167 || search.length() >= 22) return false;
        search += Character.toString(code);
        scroll = 0;
        return true;
    }

    @Override
    public void removed() {
        dragging = null;
        ConfigManager.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
