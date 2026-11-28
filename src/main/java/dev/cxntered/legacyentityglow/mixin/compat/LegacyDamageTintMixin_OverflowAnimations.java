package dev.cxntered.legacyentityglow.mixin.compat;

import dev.cxntered.legacyentityglow.util.RenderUtils;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.polyfrost.overflowanimations.legacy.tint.LegacyDamageTint", remap = false)
abstract class LegacyDamageTintMixin_OverflowAnimations {
    @Inject(method = "beginFlatPass", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skipInOutline(Entity entity, float tickDelta, CallbackInfoReturnable<Boolean> cir) {
        if (RenderUtils.isSolidRendering()) {
            cir.setReturnValue(false);
        }
    }
}
