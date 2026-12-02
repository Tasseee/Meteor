package dev.nightfall.mixin;

import dev.nightfall.modules.FreecamController;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public abstract class FreecamPlayerMovementMixin {
   @Inject(method = "method_6007", at = @At("HEAD"), cancellable = true)
   private void nightfall$stopRealPlayerMovement(CallbackInfo ci) {
      if (FreecamController.isActive()) {
         ci.cancel();
      }
   }
}
