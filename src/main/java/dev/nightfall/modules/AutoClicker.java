package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;

public final class AutoClicker extends Module {
   private final NumberSetting cps = this.add(new NumberSetting("CPS", 120.0, 1.0, 250.0, 1.0));
   private final ModeSetting button = this.add(new ModeSetting("Taste", "Links", "Links", "Rechts", "Beides"));
   private long nextClickNanos;

   public AutoClicker() {
      super("AutoClicker", "Fuehrt einstellbare Links- und Rechtsklicks aus; hohe CPS werden als Tick-Bursts gesendet.", Category.MISC);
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

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null) return;

      long now = System.nanoTime();
      if (this.nextClickNanos == 0L) this.nextClickNanos = now;
      if (now < this.nextClickNanos) return;

      int targetCps = this.cps.getInt();
      long interval = 1_000_000_000L / targetCps;
      long elapsed = now - this.nextClickNanos;
      int due = 1 + (int)Math.min(24L, elapsed / interval);
      this.nextClickNanos += (long)due * interval;

      // Module ticks run at 20 TPS. Multiple calls in one tick provide high-CPS
      // bursts; the game/server may still apply its own attack/use cooldowns.
      for (int i = 0; i < due; i++) {
         if (this.button.is("Links") || this.button.is("Beides")) {
            mc.method_1536();
         }
         if (this.button.is("Rechts") || this.button.is("Beides")) {
            mc.method_1583();
         }
      }
   }
}
