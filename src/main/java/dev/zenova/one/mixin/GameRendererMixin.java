package dev.zenova.one.mixin;

import dev.zenova.one.feature.PhotoMode;
import dev.zenova.one.feature.ZoomHandler;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zenova$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        float m = ZoomHandler.multiplier();
        if (m != 1f) cir.setReturnValue(cir.getReturnValue() * m);
    }

    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    private void zenova$hideHand(Camera camera, float tickDelta, Matrix4f matrix, CallbackInfo ci) {
        if (PhotoMode.hideHand()) ci.cancel();
    }
}
