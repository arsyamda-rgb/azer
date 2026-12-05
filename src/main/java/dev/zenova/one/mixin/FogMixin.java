package dev.zenova.one.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.zenova.one.config.ZenovaConfig;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("RETURN"))
    private static void zenova$noFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance,
                                     boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (!ZenovaConfig.get().noFog) return;
        // Leave special fluid fog (water/lava/powder snow) and blindness alone: only push terrain/sky fog out.
        if (camera.getSubmersionType() != net.minecraft.client.render.CameraSubmersionType.NONE) return;
        if (camera.getFocusedEntity() instanceof net.minecraft.entity.LivingEntity le
                && le.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS)) return;
        RenderSystem.setShaderFogStart(1_000_000f);
        RenderSystem.setShaderFogEnd(1_000_001f);
    }
}
