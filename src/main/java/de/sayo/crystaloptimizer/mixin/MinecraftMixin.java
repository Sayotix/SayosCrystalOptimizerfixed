package de.sayo.crystaloptimizer.mixin;

import de.sayo.crystaloptimizer.feature.InputManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Liest nur mit: nichts wird vorgezogen, wiederholt oder verändert. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void sco$use(CallbackInfo ci) {
        InputManager.onUseProcessed((Minecraft) (Object) this);
    }

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void sco$attack(CallbackInfoReturnable<Boolean> cir) {
        InputManager.onAttackProcessed();
    }
}
