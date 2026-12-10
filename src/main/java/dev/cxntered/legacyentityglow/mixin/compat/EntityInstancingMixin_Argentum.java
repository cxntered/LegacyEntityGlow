package dev.cxntered.legacyentityglow.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cxntered.legacyentityglow.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.rdh.argentum.impl.render.entity.instancing.EntityInstancing", remap = false)
abstract class EntityInstancingMixin_Argentum {
    @ModifyReturnValue(method = "capturesOutlines", at = @At("RETURN"), require = 0)
    private boolean skipOutlineCapture(boolean original) {
        if (ModConfig.enabled.get() && ModConfig.outlineLayers.get()) {
            return false;
        }

        return original;
    }
}
