package de.sayo.crystaloptimizer.mixin;

import de.sayo.crystaloptimizer.feature.ExplosionOptimizer;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void sco$limit(ParticleOptions options, double x, double y, double z, double xa, double ya, double za,
                           CallbackInfoReturnable<Particle> cir) {
        if (options.getType() == ParticleTypes.EXPLOSION_EMITTER) {
            if (ExplosionOptimizer.factor() <= 0f) {
                cir.setReturnValue(null);
            } else if (ExplosionOptimizer.minimal()) {
                cir.setReturnValue(((ParticleEngine) (Object) this)
                        .createParticle(ParticleTypes.EXPLOSION, x, y, z, 0, 0, 0));
            }
        } else if (options.getType() == ParticleTypes.EXPLOSION && !ExplosionOptimizer.allow()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "createParticle", at = @At("RETURN"))
    private void sco$style(ParticleOptions options, double x, double y, double z, double xa, double ya, double za,
                           CallbackInfoReturnable<Particle> cir) {
        Particle particle = cir.getReturnValue();
        if (particle != null && options.getType() == ParticleTypes.EXPLOSION) ExplosionOptimizer.style(particle);
    }
}
