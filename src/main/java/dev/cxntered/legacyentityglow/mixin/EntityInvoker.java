package dev.cxntered.legacyentityglow.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityInvoker {
    @Invoker("getFlag")
    boolean legacyentityglow$getFlag(int index);
}
