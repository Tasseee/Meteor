package dev.nightfall.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_239;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(net.minecraft.class_757.class)
public abstract class GameRendererMixin {
   @Redirect(
      method = "method_3190",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1297;method_5745(DFZ)Lnet/minecraft/class_239;"),
      require = 0
   )
   private class_239 nightfall$vanillaRaycast(class_1297 entity, double maxDistance, float tickDelta, boolean includeFluids) {
      return entity.method_5745(maxDistance, tickDelta, includeFluids);
   }
}
