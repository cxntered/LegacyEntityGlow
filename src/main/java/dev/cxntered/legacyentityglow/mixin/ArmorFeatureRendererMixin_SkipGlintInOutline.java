package dev.cxntered.legacyentityglow.mixin;

import dev.cxntered.legacyentityglow.util.RenderUtils;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
abstract class ArmorFeatureRendererMixin_SkipGlintInOutline {
    @Inject(method = "renderGlint", at = @At("HEAD"), cancellable = true)
    private void skipGlintInOutline(CallbackInfo ci) {
        if (RenderUtils.isSolidRendering()) {
            ci.cancel();
        }
    }
}
