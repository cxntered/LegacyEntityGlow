package dev.cxntered.legacyentityglow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cxntered.legacyentityglow.config.ModConfig;
import net.minecraft.client.MinecraftClient;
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

    @Unique private boolean legacyentityglow$outlineVisible;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void cullOutlinePass(Entity camera, CameraView cameraView, float tickDelta, CallbackInfo ci) {
        legacyentityglow$outlineVisible = ModConfig.enabled.get() && legacyentityglow$hasVisibleGlowingPlayer(cameraView, camera);
    }

    @ModifyExpressionValue(method = "isEntityOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/ClientPlayerEntity;isSpectator()Z"))
    private boolean bypassSpectatorCheck(boolean original) {
        return original || legacyentityglow$outlineVisible;
    }

    @ModifyExpressionValue(method = "isEntityOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z"))
    private boolean bypassKeyPressCheck(boolean original) {
        return original || legacyentityglow$outlineVisible;
    }

    @ModifyExpressionValue(method = "renderEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;shouldRender(DDD)Z", ordinal = 1))
    private boolean forceRenderGlow(boolean original, Entity entity, @Local(ordinal = 2) Entity entity3) {
        boolean showSpectatorOutline = this.client.player.isSpectator() && this.client.options.spectatorOutlines.isPressed();
        boolean isEntityGlowing = ModConfig.enabled.get() && (((EntityInvoker) entity3).legacyentityglow$getFlag(6) || (ModConfig.forceSelfGlow.get() && entity3 == this.client.player));
        return original && (isEntityGlowing || showSpectatorOutline);
    }

    // only force glow if there is a visible glowing player
    @Unique
    private boolean legacyentityglow$hasVisibleGlowingPlayer(CameraView cameraView, Entity camera) {
        if (this.client.world == null || this.client.player == null) {
            return false;
        }

        boolean selfVisible = camera != this.client.player
                || this.client.options.perspective != 0
                || this.client.player.isSleeping();
        if (ModConfig.forceSelfGlow.get() && selfVisible && legacyentityglow$isVisible(this.client.player, cameraView)) {
            return true;
        }

        for (PlayerEntity player : this.client.world.playerEntities) {
            if (player == this.client.player && !selfVisible) {
                continue;
            }
            if (((EntityInvoker) player).legacyentityglow$getFlag(6) && legacyentityglow$isVisible(player, cameraView)) {
                return true;
            }
        }

        return false;
    }

    @Unique
    private boolean legacyentityglow$isVisible(PlayerEntity player, CameraView cameraView) {
        return player.ignoreCameraFrustum
                || cameraView.isBoxInFrustum(player.getBoundingBox())
                || player.rider == this.client.player;
    }
}
