package dev.cxntered.legacyentityglow.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import dev.cxntered.legacyentityglow.config.ModConfig;
import dev.cxntered.legacyentityglow.util.RenderUtils;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin_RenderGlow<T extends LivingEntity> extends EntityRenderer<T> {
    @Shadow protected abstract void renderFeatures(T livingEntity, float f, float g, float h, float i, float j, float k, float l);
    @Shadow protected boolean field_11124;

    @SuppressWarnings("unused")
    protected LivingEntityRendererMixin_RenderGlow(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    @Expression("? = (float) (? >> 16 & 255) / 255.0")
    @Inject(method = "method_10257", at = @At("MIXINEXTRAS:EXPRESSION"), cancellable = true)
    private void setupSolidState(T livingEntity, CallbackInfoReturnable<Boolean> cir, @Local int color) {
        if (legacyentityglow$outlineLayersDisabled()) return;

        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);

        RenderUtils.setSolidRendering(true);
        GlStateManager.enableColorMaterial();
        RenderUtils.setupSolidRenderingTextureCombine(color);

        cir.setReturnValue(true);
    }

    @Inject(method = "method_10252", at = @At("HEAD"), cancellable = true)
    private void prepareSolidLayer(T livingEntity, float tickDelta, boolean combineTextures, CallbackInfoReturnable<Boolean> cir) {
        if (!RenderUtils.isSolidRendering()) return;

        // reset the texture state that a previous layer may have changed
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.enableTexture();

        // skip vanilla's per-layer overlay so it doesn't change the outline's color
        cir.setReturnValue(false);
    }

    @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;renderModel(Lnet/minecraft/entity/LivingEntity;FFFFFF)V", ordinal = 0))
    private void outlineLayers(LivingEntityRenderer<T> instance, T livingEntity, float f, float g, float h, float i, float j, float k, Operation<Void> original, @Local(argsOnly = true, ordinal = 1) float tickDelta) {
        original.call(instance, livingEntity, f, g, h, i, j, k);

        if (legacyentityglow$outlineLayersDisabled()) return;

        if (!(livingEntity instanceof PlayerEntity player) || !player.isSpectator()) {
            this.renderFeatures(livingEntity, f, g, tickDelta, h, i, j, k);
        }

        RenderUtils.tearDownSolidRenderingTextureCombine();
        GlStateManager.disableColorMaterial();
        RenderUtils.setSolidRendering(false);
    }

    @ModifyExpressionValue(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isInvisible()Z"))
    private boolean outlineInvisible(boolean original) {
        return original && !this.field_11124;
    }

    @WrapMethod(method = "method_10259")
    private void tearDownSolidState(Operation<Void> original) {
        if (legacyentityglow$outlineLayersDisabled()) {
            original.call();
            return;
        }

        GlStateManager.enableLighting();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    @Unique
    private boolean legacyentityglow$outlineLayersDisabled() {
        return !ModConfig.enabled.get() || !ModConfig.outlineLayers.get();
    }
}
