package de.sayo.crystaloptimizer.config;

/** Einstellungen, die pro Profil gespeichert werden. */
public class Settings {
    // Crystal Break
    public boolean zeroPing = true;
    public boolean breakPrediction = true;
    public boolean breakFeedback = true;
    public boolean duplicateAttackGuard = false;
    // Ping
    public boolean pingMonitoring = true;
    public boolean precisePing = true;
    public boolean autoCompensation = true;
    public int compensationStrength = 50;
    public boolean spikeProtection = true;
    public boolean highPingMode = false;
    // Explosions-FPS
    public boolean explosionOptimizer = true;
    public boolean explosionParticles = true;
    public int particleAmount = 100;
    public boolean dynamicReduction = true;
    public boolean lowFpsProtection = true;
    public int targetFps = 60;
    public boolean minimalExplosion = false;
    public boolean blockDebris = true;
    // Darstellung
    public boolean staticCrystals = false;
    public int rotationSpeed = 100;
    public boolean reverseRotation = false;
    public boolean smoothRotation = true;
    public int crystalScale = 100;
    public int crystalTransparency = 0;
    public boolean crystalGlow = false;
    public boolean crystalBeam = true;
    public boolean crystalBase = true;
    public int explosionSize = 100;
    public boolean shortExplosion = false;
    // Audio
    public int soundPreset = 0;
    public boolean explosionSound = true;
    public int explosionVolume = 100;
    public int explosionPitch = 100;
    // Eingabe
    public boolean inputFilter = false;
    public int filterTicks = 1;
    public boolean duplicateInput = false;
    public boolean inputDebug = false;
    public int cpsWindow = 1;\n    public boolean holdToPlaceCrystals = false;\n    public int crystalPlaceCps = 5;
}
