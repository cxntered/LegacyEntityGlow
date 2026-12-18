package dev.cxntered.legacyentityglow.mixin;

import dev.cxntered.legacyentityglow.util.RenderUtils;
import net.minecraft.client.render.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin_SkipGlintInOutline {
    @Inject(method = "renderEnchantmentGlint", at = @At("HEAD"), cancellable = true)
    private void skipGlintInOutline(CallbackInfo ci) {
        if (RenderUtils.isSolidRendering()) {
            ci.cancel();
        }
    }
}
