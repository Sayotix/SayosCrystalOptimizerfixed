package de.sayo.crystaloptimizer.mixin;

import de.sayo.crystaloptimizer.feature.AudioManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"))
    private void sco$begin(SoundInstance sound, CallbackInfoReturnable<?> cir) {
        AudioManager.begin(sound);
    }

    @Inject(method = "play", at = @At("RETURN"))
    private void sco$end(SoundInstance sound, CallbackInfoReturnable<?> cir) {
        AudioManager.end();
    }

    @Inject(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", at = @At("RETURN"), cancellable = true)
    private void sco$volume(float volume, SoundSource source, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(AudioManager.volume(cir.getReturnValueF()));
    }

    @Inject(method = "calculatePitch", at = @At("RETURN"), cancellable = true)
    private void sco$pitch(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(AudioManager.pitch(sound, cir.getReturnValueF()));
    }
}
