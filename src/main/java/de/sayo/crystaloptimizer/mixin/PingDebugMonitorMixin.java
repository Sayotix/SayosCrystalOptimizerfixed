package de.sayo.crystaloptimizer.mixin;

import de.sayo.crystaloptimizer.feature.PingMonitor;
import net.minecraft.client.multiplayer.PingDebugMonitor;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PingDebugMonitor.class)
public class PingDebugMonitorMixin {
    @Inject(method = "onPongReceived", at = @At("HEAD"))
    private void sco$pong(ClientboundPongResponsePacket packet, CallbackInfo ci) {
        PingMonitor.onPong(packet.time());
    }
}
