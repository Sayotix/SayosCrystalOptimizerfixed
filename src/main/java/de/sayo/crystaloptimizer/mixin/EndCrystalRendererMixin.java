package de.sayo.crystaloptimizer.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.sayo.crystaloptimizer.config.ConfigManager;
import de.sayo.crystaloptimizer.feature.CrystalBreakOptimizer;
import de.sayo.crystaloptimizer.feature.CrystalVisuals;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Unique
    private boolean sco$scaled;

    @Inject(method = "shouldRender(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;"
            + "Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z", at = @At("HEAD"), cancellable = true)
    private void sco$hidePredicted(EndCrystal crystal, Frustum frustum, double x, double y, double z,
                                   CallbackInfoReturnable<Boolean> cir) {
        if (CrystalBreakOptimizer.isHidden(crystal)) cir.setReturnValue(false);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;"
            + "Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;F)V", at = @At("TAIL"))
    private void sco$visuals(EndCrystal crystal, EndCrystalRenderState state, float partialTick, CallbackInfo ci) {
        CrystalVisuals.apply(crystal, state);
    }

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void sco$push(EndCrystalRenderState state, PoseStack pose, SubmitNodeCollector collector,
                          CameraRenderState camera, CallbackInfo ci) {
        CrystalVisuals.markRendered();
        float scale = ConfigManager.settings.crystalScale / 100f;
        sco$scaled = scale != 1f;
        if (sco$scaled) {
            pose.pushPose();
            pose.scale(scale, scale, scale);
        }
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void sco$pop(EndCrystalRenderState state, PoseStack pose, SubmitNodeCollector collector,
                         CameraRenderState camera, CallbackInfo ci) {
        if (sco$scaled) pose.popPose();
    }

    // require = 0: passt der Aufruf nicht, meldet das Menü "nicht verfügbar", statt abzustürzen.
    @Redirect(method = SUBMIT, require = 0, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel("
            + "Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/rendertype/RenderType;III"
            + "Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private <S> void sco$transparency(SubmitNodeCollector collector, Model<? super S> model, S state, PoseStack pose,
                                      RenderType type, int light, int overlay, int outline,
                                      ModelFeatureRenderer.CrumblingOverlay crumbling) {
        CrystalVisuals.markTransparencyHooked();
        int transparency = ConfigManager.settings.crystalTransparency;
        if (transparency <= 0) {
            collector.submitModel(model, state, pose, type, light, overlay, outline, crumbling);
            return;
        }
        int alpha = Math.round(255 * (100 - transparency) / 100f);
        RenderType translucent = RenderTypes.entityTranslucent(
                Identifier.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png"));
        collector.submitModel(model, state, pose, translucent, light, overlay,
                alpha << 24 | 0xFFFFFF, null, outline, crumbling);
    }
}
