package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_746;

public final class AutoShield extends Module {
   private boolean ownsUseKey;
   private boolean previousUsePressed;

   public AutoShield() {
      super("AutoShield", "Haelt ein Schild in der Offhand dauerhaft hoch, ohne Angriffe zu blockieren.", Category.COMBAT);
   }

   /** Compatibility hook for the existing network mixin; blocking is now continuous. */
   public void onAttackAnimation(class_1657 attacker) {
   }

   private boolean hasOffhandShield(class_746 player) {
      return player.method_6079().method_31574(class_1802.field_8255);
   }

   @Override
   public void onTick() {
      class_746 player = mc.field_1724;
      if (player != null && mc.field_1690 != null && mc.field_1755 == null && this.hasOffhandShield(player)) {
         if (!this.ownsUseKey) {
            this.previousUsePressed = mc.field_1690.field_1904.method_1434();
            this.ownsUseKey = true;
         }
         mc.field_1690.field_1904.method_23481(true);
      } else {
         this.release();
      }
   }

   private void release() {
      if (this.ownsUseKey && mc.field_1690 != null) {
         mc.field_1690.field_1904.method_23481(this.previousUsePressed);
      }

      this.ownsUseKey = false;
   }

   private void resetState() {
      this.release();
   }

   @Override
   protected void onDisable() {
      this.resetState();
   }

   @Override
   public void onWorldLeave() {
      this.resetState();
   }
}
