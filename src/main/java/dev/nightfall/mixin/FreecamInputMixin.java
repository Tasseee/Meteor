package dev.nightfall.mixin;

import dev.nightfall.modules.FreecamController;
import net.minecraft.class_304;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_304.class)
public abstract class FreecamInputMixin {
   @Inject(method = {"method_1434", "method_1436"}, at = @At("HEAD"), cancellable = true)
   private void nightfall$blockPlayerKeyBindings(CallbackInfoReturnable<Boolean> cir) {
      if (FreecamController.isActive()) {
         cir.setReturnValue(false);
      }
   }
}
