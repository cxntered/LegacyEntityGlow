package dev.cxntered.legacyentityglow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cxntered.legacyentityglow.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class WorldRendererMixin_ForceGlow {
    @Shadow @Final private MinecraftClient client;
    @Shadow private Framebuffer entityOutlineFramebuffer;
    @Shadow private ShaderEffect entityOutlineShader;

    @Unique private boolean legacyentityglow$outlineVisible;
    @Unique private boolean legacyentityglow$vanillaOutline;
    @Unique private boolean legacyentityglow$forceSelfGlow;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void updateOutlineVisibility(Entity camera, CameraView cameraView, float tickDelta, CallbackInfo ci) {
        legacyentityglow$forceSelfGlow = ModConfig.forceSelfGlow.get();
        legacyentityglow$outlineVisible = ModConfig.enabled.get()
                && this.entityOutlineFramebuffer != null
                && this.entityOutlineShader != null
                && legacyentityglow$hasVisibleGlowingPlayer(camera, cameraView, tickDelta);
    }

    @ModifyReturnValue(method = "isEntityOutline", at = @At("RETURN"))
    private boolean forceEntityOutline(boolean original) {
        legacyentityglow$vanillaOutline = original;
        return original || (legacyentityglow$outlineVisible
                && this.entityOutlineFramebuffer != null
                && this.entityOutlineShader != null);
    }

    @ModifyExpressionValue(method = "renderEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;shouldRender(DDD)Z", ordinal = 1))
    private boolean filterOutlineEntities(boolean original, @Local(ordinal = 2) Entity entity3) {
        return original && (legacyentityglow$vanillaOutline || legacyentityglow$isGlowing(entity3));
    }

    // only force glow if there is a visible glowing player
    @Unique
    private boolean legacyentityglow$hasVisibleGlowingPlayer(Entity camera, CameraView cameraView, float tickDelta) {
        if (this.client.world == null || this.client.player == null) {
            return false;
        }

        double cameraX = camera.prevX + (camera.x - camera.prevX) * tickDelta;
        double cameraY = camera.prevY + (camera.y - camera.prevY) * tickDelta;
        double cameraZ = camera.prevZ + (camera.z - camera.prevZ) * tickDelta;

        boolean selfVisible = camera != this.client.player
                || this.client.options.perspective != 0
                || this.client.player.isSleeping();

        for (PlayerEntity player : this.client.world.playerEntities) {
            if (player == this.client.player && !selfVisible) continue;

            if (legacyentityglow$isGlowing(player)
                    && player.shouldRender(cameraX, cameraY, cameraZ)
                    && legacyentityglow$isVisible(player, cameraView)) {
                return true;
            }
        }

        return false;
    }

    @Unique
    private boolean legacyentityglow$isGlowing(Entity entity) {
        return ((EntityInvoker) entity).legacyentityglow$getFlag(6)
                || (legacyentityglow$forceSelfGlow && entity == this.client.player);
    }

    @Unique
    private boolean legacyentityglow$isVisible(PlayerEntity player, CameraView cameraView) {
        return player.ignoreCameraFrustum
                || cameraView.isBoxInFrustum(player.getBoundingBox())
                || player.rider == this.client.player;
    }
}
