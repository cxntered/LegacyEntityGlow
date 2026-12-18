package dev.cxntered.legacyentityglow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cxntered.legacyentityglow.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.PostChain;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class WorldRendererMixin_ForceGlow {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private RenderTarget entityOutlineRenderTarget;
    @Shadow private PostChain entityOutline;

    @Unique private boolean legacyentityglow$outlineVisible;
    @Unique private boolean legacyentityglow$vanillaOutline;
    @Unique private boolean legacyentityglow$forceSelfGlow;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void updateOutlineVisibility(Entity camera, Culler culler, float tickDelta, CallbackInfo ci) {
        legacyentityglow$forceSelfGlow = ModConfig.forceSelfGlow.get();
        legacyentityglow$outlineVisible = ModConfig.enabled.get()
                && this.entityOutlineRenderTarget != null
                && this.entityOutline != null
                && legacyentityglow$hasVisibleGlowingPlayer(camera, culler, tickDelta);
    }

    @ModifyReturnValue(method = "shouldRenderEntityOutlines", at = @At("RETURN"))
    private boolean forceEntityOutline(boolean original) {
        legacyentityglow$vanillaOutline = original;
        return original || (legacyentityglow$outlineVisible
                && this.entityOutlineRenderTarget != null
                && this.entityOutline != null);
    }

    @ModifyExpressionValue(method = "renderEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;shouldRender(DDD)Z", ordinal = 1))
    private boolean filterOutlineEntities(boolean original, @Local(ordinal = 2) Entity entity) {
        return original && (legacyentityglow$vanillaOutline || legacyentityglow$isGlowing(entity));
    }

    // only force glow if there is a visible glowing player
    @Unique
    private boolean legacyentityglow$hasVisibleGlowingPlayer(Entity camera, Culler culler, float tickDelta) {
        if (this.minecraft.world == null || this.minecraft.player == null) {
            return false;
        }

        double cameraX = camera.lastX + (camera.x - camera.lastX) * tickDelta;
        double cameraY = camera.lastY + (camera.y - camera.lastY) * tickDelta;
        double cameraZ = camera.lastZ + (camera.z - camera.lastZ) * tickDelta;

        boolean selfVisible = camera != this.minecraft.player
                || this.minecraft.options.perspective != 0
                || this.minecraft.player.isSleeping();

        for (PlayerEntity player : this.minecraft.world.players) {
            if (player == this.minecraft.player && !selfVisible) continue;

            if (legacyentityglow$isGlowing(player)
                    && player.shouldRender(cameraX, cameraY, cameraZ)
                    && legacyentityglow$isVisible(player, culler)) {
                return true;
            }
        }

        return false;
    }

    @Unique
    private boolean legacyentityglow$isGlowing(Entity entity) {
        return ((EntityInvoker) entity).legacyentityglow$getFlag(6)
                || (legacyentityglow$forceSelfGlow && entity == this.minecraft.player);
    }

    @Unique
    private boolean legacyentityglow$isVisible(PlayerEntity player, Culler culler) {
        return player.ignoreCameraFrustum
                || culler.isVisible(player.getShape())
                || player.rider == this.minecraft.player;
    }
}
