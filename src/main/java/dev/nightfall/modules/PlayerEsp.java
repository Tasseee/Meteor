package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;

/**
 * Displays player information beside player nameplates.
 * The actual nameplate augmentation is handled by PlayerEspNameplateMixin.
 */
public final class PlayerEsp extends Module {
   public final BoolSetting showHealth = this.add(new BoolSetting("Leben", true));
   public final BoolSetting showArmor = this.add(new BoolSetting("Ruestung", true));
   public final BoolSetting showPing = this.add(new BoolSetting("Ping", true));
   public final BoolSetting showDistance = this.add(new BoolSetting("Distanz", true));
   public final BoolSetting showHeldItem = this.add(new BoolSetting("Item in Hand", false));
   public final BoolSetting onlyInFront = this.add(new BoolSetting("Nur vor mir", true));

   public PlayerEsp() {
      super("PlayerESP", "Zeigt Leben, Ruestung, Ping, Distanz und gehaltenes Item neben Spielernamen.", Category.VISUALS);
   }
}
