package dev.nightfall.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1657;

/**
 * Read-only player ESP. Rendering, range checks, box styles, labels and tracers
 * are handled by EntityScanEsp/EspBase so this module uses the same HUD
 * projection path as the other entity ESP modules.
 */
public final class PlayerEsp extends EntityScanEsp {
   public PlayerEsp() {
      super("PlayerESP", "Zeigt andere Spieler mit Boxen, Namen, Distanz und optionalen Tracern.", 256, 512, 0xEF5BFF, 2);
   }

   @Override
   protected boolean accept(class_1297 entity) {
      return entity instanceof class_1657 && entity != mc.field_1724;
   }
}
