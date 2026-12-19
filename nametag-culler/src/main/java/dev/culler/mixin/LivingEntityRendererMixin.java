package dev.culler.mixin;

import dev.culler.NametagCuller;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    /** Bricht ab, bevor Label/Text überhaupt aufgebaut wird -> spart die komplette Nametag-Arbeit. */
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void culler$hasLabel(LivingEntity entity, double distSq, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof AbstractClientPlayerEntity
                && !NametagCuller.isAllowed(entity.getId())) {
            cir.setReturnValue(false);
        }
    }
}
