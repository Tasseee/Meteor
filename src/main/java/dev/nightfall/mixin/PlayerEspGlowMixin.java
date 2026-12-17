package dev.nightfall.mixin;

import dev.nightfall.modules.PlayerEsp;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies PlayerESP's client-only outline and configured outline color. */
@Mixin(class_1297.class)
public abstract class PlayerEspGlowMixin {
   @Inject(method = "method_5851()Z", at = @At("HEAD"), cancellable = true)
   private void nightfall$playerEspGlow(CallbackInfoReturnable<Boolean> cir) {
      if (PlayerEsp.shouldGlowLocal((class_1297)(Object)this)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "method_22861()I", at = @At("HEAD"), cancellable = true)
   private void nightfall$playerEspGlowColor(CallbackInfoReturnable<Integer> cir) {
      class_1297 entity = (class_1297)(Object)this;
      if (PlayerEsp.shouldGlowLocal(entity)) {
         // At HEAD the original method has not returned yet, so its value is null.
         // Use vanilla white as the fallback instead of unboxing getReturnValue().
         cir.setReturnValue(PlayerEsp.colorFor(entity, 0xFFFFFF));
      }
   }
}
