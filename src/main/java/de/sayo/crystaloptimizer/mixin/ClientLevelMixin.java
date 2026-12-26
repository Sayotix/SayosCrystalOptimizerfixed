package de.sayo.crystaloptimizer.mixin;

import de.sayo.crystaloptimizer.feature.ExplosionOptimizer;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "trackExplosionEffects", at = @At("HEAD"), cancellable = true)
    private void sco$debris(CallbackInfo ci) {
        if (!ExplosionOptimizer.allowDebris()) ci.cancel();
    }
}
