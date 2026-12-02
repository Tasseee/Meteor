package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import net.minecraft.class_243;
import net.minecraft.class_746;

public final class BowPrediction extends Module {
   public BowPrediction() {
      super("Bow Prediction", "Zeigt die voraussichtliche Flugbahn eines gespannten Bogens an, ohne automatisch zu zielen.", Category.VISUALS);
   }

   public boolean isBowDrawn() {
      class_746 player = mc.field_1724;
      if (player == null || !player.method_6047().method_7909().toString().toLowerCase().contains("bow")) {
         return false;
      }
      return player.method_6047().method_7907() > 0;
   }

   public class_243 start() {
      class_746 player = mc.field_1724;
      return player.method_5836(1.0F);
   }

   public class_243 direction() {
      class_746 player = mc.field_1724;
      float yaw = player.method_36454();
      float pitch = player.method_36455();
      double yawRad = Math.toRadians(yaw);
      double pitchRad = Math.toRadians(pitch);
      double x = -Math.sin(yawRad) * Math.cos(pitchRad);
      double y = -Math.sin(pitchRad);
      double z = Math.cos(yawRad) * Math.cos(pitchRad);
      return new class_243(x, y, z);
   }
}
