package de.sayo.crystaloptimizer.config;

import java.util.HashMap;
import java.util.Map;

/** GUI- und HUD-Einstellungen, gelten für alle Profile. */
public class UiSettings {
    public String profile = "Default";
    public int guiScale = 100;
    public int animationSpeed = 100;
    public int backgroundTransparency = 10;
    public int accentRed = 139;
    public int accentGreen = 92;
    public int accentBlue = 246;
    public boolean hudEnabled = true;
    public int hudScale = 100;
    public int hudTransparency = 0;
    public boolean hudBackground = true;
    public int hudColor = 1;
    public boolean showFps = true;
    public boolean showPing = true;
    public boolean showPlaceCps = true;
    public boolean showBreakCps = true;
    public boolean showLatency = false;
    public boolean showMode = false;
    public boolean showAverageCps = false;
    public boolean showPeakCps = false;
    public Map<String, int[]> hudPositions = new HashMap<>();
}
