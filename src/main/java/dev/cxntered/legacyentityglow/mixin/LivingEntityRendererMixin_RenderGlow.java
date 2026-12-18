package dev.cxntered.legacyentityglow.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cxntered.legacyentityglow.config.ModConfig;
import dev.cxntered.legacyentityglow.util.RenderUtils;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin_RenderGlow<T extends LivingEntity> extends EntityRenderer<T> {
    @Shadow protected abstract void renderLayers(T entity, float walkAnimationProgress, float walkAnimationSpeed, float tickDelta, float bob, float yaw, float pitch, float scale);
    @Shadow protected boolean renderMarker;

    @SuppressWarnings("unused")
    protected LivingEntityRendererMixin_RenderGlow(EntityRenderDispatcher dispatcher) {
        super(dispatcher);
    }

    @Expression("? = (float) (? >> 16 & 255) / 255.0")
    @Inject(method = "setupSolidState", at = @At("MIXINEXTRAS:EXPRESSION"), cancellable = true)
    private void setupSolidState(T entity, CallbackInfoReturnable<Boolean> cir, @Local int color) {
        if (legacyentityglow$outlineLayersDisabled()) return;

        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);

        RenderUtils.setSolidRendering(true);
        GlStateManager.enableColorMaterial();
        RenderUtils.setupSolidRenderingTextureCombine(color);

        cir.setReturnValue(true);
    }

    @Inject(method = "setupOverlayColor(Lnet/minecraft/entity/living/LivingEntity;FZ)Z", at = @At("HEAD"), cancellable = true)
    private void prepareSolidLayer(T entity, float tickDelta, boolean alwaysRender, CallbackInfoReturnable<Boolean> cir) {
        if (!RenderUtils.isSolidRendering()) return;

        // reset the texture state that a previous layer may have changed
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableTexture();

        // skip vanilla's per-layer overlay so it doesn't change the outline's color
        cir.setReturnValue(false);
    }

    @WrapOperation(method = "render(Lnet/minecraft/entity/living/LivingEntity;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;renderModel(Lnet/minecraft/entity/living/LivingEntity;FFFFFF)V", ordinal = 0))
    private void outlineLayers(LivingEntityRenderer<T> instance, T entity, float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Operation<Void> original, T livingEntity, double dx, double dy, double dz, float entityYaw, float tickDelta) {
        original.call(instance, entity, walkAnimationProgress, walkAnimationSpeed, bob, yaw, pitch, scale);

        if (legacyentityglow$outlineLayersDisabled()) return;

        try {
            if (!(entity instanceof PlayerEntity player) || !player.isSpectator()) {
                this.renderLayers(entity, walkAnimationProgress, walkAnimationSpeed, tickDelta, bob, yaw, pitch, scale);
            }
        } finally {
            RenderUtils.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
            RenderUtils.setSolidRendering(false);
        }
    }

    @ModifyExpressionValue(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/LivingEntity;isInvisible()Z"))
    private boolean outlineInvisible(boolean original) {
        return original && !this.renderMarker;
    }

    @Unique
    private boolean legacyentityglow$outlineLayersDisabled() {
        return !ModConfig.enabled.get() || !ModConfig.outlineLayers.get();
    }
}
