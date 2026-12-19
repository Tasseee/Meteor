package dev.nightfall.modules;

import dev.nightfall.mixin.KeyBindingAccessor;
import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;
import net.minecraft.class_304;

public final class AutoClicker extends Module {
   private final NumberSetting cps = this.add(new NumberSetting("CPS", 12.0, 1.0, 250.0, 1.0));
   private final ModeSetting button = this.add(new ModeSetting("Taste", "Links", "Links", "Rechts", "Beides"));
   private long nextClickNanos;

   public AutoClicker() {
      super("AutoClicker", "Erzeugt echte Minecraft-Tastendruecke fuer Links- und Rechtsklick mit einstellbarer CPS-Rate.", Category.MISC);
   }

   @Override
   protected void onEnable() {
      this.nextClickNanos = 0L;
   }

   @Override
   protected void onDisable() {
      this.nextClickNanos = 0L;
   }

   @Override
   public void onWorldLeave() {
      this.nextClickNanos = 0L;
   }

   private void press(class_304 binding) {
      if (binding != null) {
         class_304.method_1420(((KeyBindingAccessor)(Object)binding).nightfall$getBoundKey());
      }
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || mc.field_1690 == null) {
         this.nextClickNanos = 0L;
         return;
      }

      long now = System.nanoTime();
      if (this.nextClickNanos == 0L) this.nextClickNanos = now;

      int targetCps = this.cps.getInt();
      long interval = Math.max(1L, 1_000_000_000L / targetCps);
      if (now < this.nextClickNanos) return;

      long elapsed = now - this.nextClickNanos;
      int due = 1 + (int)Math.min(31L, elapsed / interval);
      this.nextClickNanos += (long)due * interval;

      // KeyBinding.onKeyPressed queues presses for Minecraft's normal input loop.
      // Minecraft/server attack cooldowns can still limit successful actions.
      for (int i = 0; i < due; i++) {
         if (this.button.is("Links") || this.button.is("Beides")) {
            this.press(mc.field_1690.field_1886);
         }
         if (this.button.is("Rechts") || this.button.is("Beides")) {
            this.press(mc.field_1690.field_1904);
         }
      }
   }
}
