package de.sayo.crystaloptimizer.feature;

import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.Deque;

/** Misst den Ping. Verändert nichts am Netzwerk, steuert nur die Dauer der optischen Vorhersage. */
public final class PingMonitor {
    private static final int WINDOW = 30;
    private static final Deque<Integer> SAMPLES = new ArrayDeque<>();
    private static int current = -1;
    private static int spikes;
    private static int ticks;

    private PingMonitor() {}

    public static void tick(Minecraft mc) {
        Settings s = ConfigManager.settings;
        ClientPacketListener connection = mc.getConnection();
        if (!s.pingMonitoring || connection == null || mc.player == null || ++ticks % 20 != 0) return;
        if (s.precisePing) {
            connection.send(new ServerboundPingRequestPacket(Util.getMillis()));
        } else {
            PlayerInfo info = connection.getPlayerInfo(mc.player.getUUID());
            if (info != null) add(info.getLatency());
        }
    }

    public static void onPong(long sentAt) {
        Settings s = ConfigManager.settings;
        if (s.pingMonitoring && s.precisePing) add((int) Math.max(0, Util.getMillis() - sentAt));
    }

    private static synchronized void add(int ms) {
        if (SAMPLES.size() >= 5 && ms > average() * 1.5 + 30) spikes++;
        current = ms;
        SAMPLES.addLast(ms);
        if (SAMPLES.size() > WINDOW) SAMPLES.removeFirst();
    }

    public static synchronized int current() {
        return current;
    }

    public static synchronized int average() {
        if (SAMPLES.isEmpty()) return -1;
        long sum = 0;
        for (int v : SAMPLES) sum += v;
        return (int) (sum / SAMPLES.size());
    }

    public static synchronized int spikes() {
        return spikes;
    }

    /** Wie lange ein getroffener Crystal höchstens ausgeblendet bleibt, ohne bestätigt zu sein. */
    public static synchronized long timeoutMs() {
        Settings s = ConfigManager.settings;
        long timeout;
        if (s.autoCompensation && s.pingMonitoring && current >= 0) {
            int basis = s.spikeProtection ? Math.max(current, average()) : average();
            timeout = basis + 100 + s.compensationStrength * 3L;
        } else {
            timeout = 200 + s.compensationStrength * 8L;
        }
        return s.highPingMode ? timeout + 250 : timeout;
    }

    public static synchronized void clear() {
        SAMPLES.clear();
        current = -1;
        spikes = 0;
    }
}
