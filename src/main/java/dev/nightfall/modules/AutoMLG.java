package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_239.class_240;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_3965;

public final class AutoMLG extends Module {
   private final NumberSetting minFall = this.add(new NumberSetting("Mindest-Fallhoehe", 20.0, 5.0, 100.0, 1.0));
   private final NumberSetting placementDistance = this.add(new NumberSetting("Platzierdistanz", 2.8, 1.5, 4.0, 0.1));

   private double fallStartY;
   private boolean falling;
   private boolean armed;
   private float savedYaw;
   private float savedPitch;
   private int savedSlot = -1;

   public AutoMLG() {
      super("AutoMLG", "Dreht bei einem langen Fall nach unten und platziert automatisch einen Wassereimer.", Category.MOVEMENT);
   }

   @Override
   protected void onEnable() {
      this.resetState();
   }

   @Override
   protected void onDisable() {
      this.restoreViewAndSlot();
      this.resetState();
   }

   @Override
   public void onWorldLeave() {
      this.restoreViewAndSlot();
      this.resetState();
   }

   private void resetState() {
      this.falling = false;
      this.armed = false;
      this.fallStartY = 0.0;
      this.savedSlot = -1;
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null) {
         return;
      }

      class_1657 player = mc.field_1724;

      if (player.method_24828() || player.method_6128() || player.method_5799() || player.method_5771()) {
         if (this.armed) {
            this.restoreViewAndSlot();
         }
         this.resetState();
         return;
      }

      double verticalVelocity = player.method_18798().field_1351;

      if (verticalVelocity < -0.02) {
         if (!this.falling) {
            this.falling = true;
            this.fallStartY = player.method_23318();
         }

         double distanceFallen = this.fallStartY - player.method_23318();
         if (!this.armed && distanceFallen >= this.minFall.get()) {
            int waterSlot = this.findWaterBucket();
            if (waterSlot >= 0) {
               this.armed = true;
               this.savedYaw = player.method_36454();
               this.savedPitch = player.method_36455();
               this.savedSlot = player.method_31548().method_67532();
               player.method_36457(90.0F);
               player.method_31548().method_61496(waterSlot);
            }
         }

         if (this.armed) {
            this.tryPlaceWater(player);
         }
      } else if (verticalVelocity >= -0.02 && !this.armed) {
         this.falling = false;
      }
   }

   private void tryPlaceWater(class_1657 player) {
      class_243 eye = player.method_5836(1.0F);
      class_243 end = eye.method_1019(new class_243(0.0, -6.0, 0.0));

      class_239 hit = mc.field_1687.method_17742(new class_3959(
         eye,
         end,
         class_3960.field_17558,
         class_242.field_1348,
         player
      ));

      if (!(hit instanceof class_3965 blockHit) || blockHit.method_17783() != class_240.field_1333) {
         return;
      }

      class_2338 support = blockHit.method_17777();
      double distanceFromFeet = player.method_23318() - blockHit.method_17784().field_1351;

      if (distanceFromFeet < 0.0 || distanceFromFeet > this.placementDistance.get()) {
         return;
      }

      int waterSlot = this.findWaterBucket();
      if (waterSlot < 0) {
         this.restoreViewAndSlot();
         this.resetState();
         return;
      }

      player.method_36457(-90.0F);
      player.method_31548().method_61496(waterSlot);

      class_243 hitPos = blockHit.method_17784();
      class_3965 placeHit = new class_3965(hitPos, blockHit.method_17780(), support, false);

      boolean accepted = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, placeHit).method_23665();
      if (accepted) {
         mc.field_1724.method_6104(class_1268.field_5808);
         this.restoreViewAndSlot();
         this.resetState();
      }
   }

   private int findWaterBucket() {
      class_1792 waterBucket = class_1802.field_8705;

      for (int slot = 0; slot < 9; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_31574(waterBucket)) {
            return slot;
         }
      }

      return -1;
   }

   private void restoreViewAndSlot() {
      if (mc.field_1724 == null) {
         return;
      }

      if (this.savedSlot >= 0 && this.savedSlot < 9) {
         mc.field_1724.method_31548().method_61496(this.savedSlot);
      }

      if (this.armed) {
         mc.field_1724.method_36456(this.savedYaw);
         mc.field_1724.method_36457(this.savedPitch);
      }
   }
}
