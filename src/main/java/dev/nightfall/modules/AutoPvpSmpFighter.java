package dev.nightfall.modules;

import dev.nightfall.module.HudModule;
import dev.nightfall.module.ModuleManager;
import dev.nightfall.util.CombatUtil;
import dev.nightfall.util.Theme;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_332;

/**
 * Read-only SMP combat awareness display. This module never changes input,
 * inventory, selected slots, or shield state.
 */
public final class AutoPvpSmpFighter extends HudModule {
   public AutoPvpSmpFighter() {
      super("AutoPvP SMP Fighter", "Statusanzeige fuer Axt-Gegner und AutoShield.");
   }

   @Override
   protected int[] defaultPos(int sw, int sh) {
      return new int[]{sw / 2 + 12, sh / 2 + 58};
   }

   @Override
   protected void draw(class_332 ctx) {
      class_1657 target = CombatUtil.nearestPlayer(8.0);
      boolean axe = target != null && isAxe(target.method_6047().method_7909());
      boolean shieldEnabled = ModuleManager.get(AutoShield.class).isEnabled();

      String targetLine = target == null
         ? "Kein Gegner in Reichweite"
         : target.method_5477().getString() + (axe ? " - AXT ERKANNT" : " - keine Axt");
      String shieldLine = "AutoShield: " + (shieldEnabled ? "AN" : "AUS");
      String warning = axe ? "ACHTUNG: Schild gegen Axt gefaehrdet" : "Axt-Warnung: keine";

      this.w = Math.max(150, Math.min(230, Math.max(
         mc.field_1772.method_1727(targetLine),
         Math.max(mc.field_1772.method_1727(shieldLine), mc.field_1772.method_1727(warning))
      ) + 14));
      this.h = 42;
      ctx.method_25294(0, 0, this.w, this.h, Theme.HUD_PANEL);
      ctx.method_25294(0, 0, 2, this.h, Theme.ACCENT);
      ctx.method_51433(mc.field_1772, targetLine, 7, 4, axe ? -256 : Theme.TEXT, false);
      ctx.method_51433(mc.field_1772, shieldLine, 7, 16, shieldEnabled ? Theme.TEXT : Theme.TEXT_DIM, false);
      ctx.method_51433(mc.field_1772, warning, 7, 28, axe ? -256 : Theme.TEXT_DIM, false);
   }

   private static boolean isAxe(net.minecraft.class_1792 item) {
      return item == class_1802.field_22025
         || item == class_1802.field_8556
         || item == class_1802.field_8475;
   }
}
