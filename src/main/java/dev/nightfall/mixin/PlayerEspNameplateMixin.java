package dev.nightfall.mixin;

import dev.nightfall.module.ModuleManager;
import dev.nightfall.modules.PlayerEsp;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_5250;
import net.minecraft.class_310;
import net.minecraft.class_640;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds read-only player information to the normal player nameplate. */
@Mixin(class_1007.class)
public abstract class PlayerEspNameplateMixin {
   @Inject(
      method = "method_4213(Lnet/minecraft/class_10055;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
      at = @At("HEAD")
   )
   private void nightfall$appendPlayerInfo(class_10055 state, net.minecraft.class_4587 matrices,
      net.minecraft.class_11659 queue, net.minecraft.class_12075 camera, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 == null || mc.field_1687 == null || state == null || state.field_53525 == null) return;

      PlayerEsp module;
      try {
         module = ModuleManager.get(PlayerEsp.class);
      } catch (RuntimeException ignored) {
         return;
      }
      if (!module.isEnabled()) return;

      class_1657 target = null;
      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player.method_5667().equals(state.field_53528)) {
            target = player;
            break;
         }
      }
      if (target == null || target == mc.field_1724) return;

      if (module.onlyInFront.get()) {
         class_243 eye = mc.field_1724.method_33571();
         class_243 center = new class_243(target.method_23317(),
            target.method_23318() + target.method_17682() * 0.5, target.method_23321());
         class_243 direction = center.method_1020(eye);
         double length = direction.method_1033();
         if (length < 0.001) return;
         double dot = mc.field_1724.method_5720(1.0F).method_1025(direction.method_1029());
         double minDot = length < 6.0 ? 0.93 : 0.985;
         if (dot <= minDot) return;
      }

      class_5250 info = class_2561.method_43470("");
      boolean hasPart = false;

      if (module.showHealth.get()) {
         float health = target.method_6032();
         float absorption = target.method_6067();
         append(info, "\u2764 " + String.format(java.util.Locale.ROOT, "%.1f", health)
            + (absorption > 0.0F ? " +" + String.format(java.util.Locale.ROOT, "%.1f", absorption) : ""), 0xFFFF5555, hasPart);
         hasPart = true;
      }
      if (module.showArmor.get()) {
         append(info, "Ruestung " + target.method_6096(), 0xFF55FFFF, hasPart);
         hasPart = true;
      }
      if (module.showPing.get()) {
         int ping = findPing(mc, target);
         append(info, ping < 0 ? "Ping: N/A" : ping + " ms", ping >= 0 && ping < 80 ? 0xFF55FF55 : (ping >= 0 && ping < 150 ? 0xFFFFFF55 : 0xFFFF5555), hasPart);
         hasPart = true;
      }
      if (module.showDistance.get()) {
         append(info, String.format(java.util.Locale.ROOT, "%.1f m", mc.field_1724.method_5739(target)), 0xFFFFFFFF, hasPart);
         hasPart = true;
      }
      if (module.showHeldItem.get()) {
         class_1799 stack = target.method_6047();
         if (!stack.method_7960()) {
            append(info, stack.method_7964().getString(), 0xFF55FF55, hasPart);
            hasPart = true;
         }
      }

      if (hasPart) {
         class_5250 combined = class_2561.method_43470("");
         combined.method_10852(state.field_53525);
         combined.method_10852(class_2561.method_43470("  "));
         combined.method_10852(info);
         state.field_53525 = combined;
      }
   }

   private static void append(class_5250 out, String text, int color, boolean separator) {
      if (separator) out.method_10852(class_2561.method_43470(" | ").method_54663(0xFF777777));
      out.method_10852(class_2561.method_43470(text).method_54663(color));
   }

   private static int findPing(class_310 mc, class_1657 target) {
      if (mc.method_1562() == null) return -1;
      for (class_640 entry : mc.method_1562().method_45732()) {
         if (entry != null && entry.method_2966() != null
            && target.method_7334().name().equalsIgnoreCase(entry.method_2966().name())) {
            return Math.max(0, entry.method_2959());
         }
      }
      return -1;
   }
}
