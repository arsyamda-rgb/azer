package dev.zenova.one.mixin;

import dev.zenova.one.config.ZenovaConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Full Bright: report a very high gamma for the vanilla gamma option only. Stored option value is untouched. */
@Mixin(SimpleOption.class)
public class SimpleOptionMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void zenova$fullBright(CallbackInfoReturnable<Object> cir) {
        if (!ZenovaConfig.get().fullBright) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.options != null && (Object) this == mc.options.getGamma()) {
            cir.setReturnValue(15.0);
        }
    }
}
