package dev.zenova.one.mixin;

import dev.zenova.one.feature.PhotoMode;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void zenova$hideHud(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        if (PhotoMode.hideHud()) ci.cancel();
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void zenova$hideCrosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        if (PhotoMode.hideCrosshair()) ci.cancel();
    }
}
