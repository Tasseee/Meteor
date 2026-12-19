package dev.nightfall.modules;

import dev.nightfall.module.ModuleManager;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Projection;
import dev.nightfall.util.CombatUtil;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_4184;

import java.awt.Color;

/**
 * Player ESP: draws player tracers and information on nameplates, plus the
 * native Minecraft glowing outline. All effects are client-side only.
 */
public final class PlayerEsp extends EntityScanEsp {
   public final BoolSetting showHealth = this.add(new BoolSetting("Leben", true));
   public final BoolSetting showArmor = this.add(new BoolSetting("Ruestung", true));
   public final BoolSetting showPing = this.add(new BoolSetting("Ping", true));
   public final BoolSetting showDistance = this.add(new BoolSetting("Distanz", true));
   public final BoolSetting showHeldItem = this.add(new BoolSetting("Item in Hand", false));
   public final BoolSetting onlyInFront = this.add(new BoolSetting("Nur vor mir", true));

   public final BoolSetting glowOutline = this.add(new BoolSetting("Glow-Umrandung", true));
   public final BoolSetting throughWalls = this.add(new BoolSetting("Durch Waende", true));
   public final BoolSetting rainbow = this.add(new BoolSetting("Regenbogen", false));
   public final NumberSetting rainbowSpeed = this.add(new NumberSetting("Regenbogen-Tempo", 5.0, 1.0, 10.0, 1.0));
   public final NumberSetting glowRange = this.add(new NumberSetting("Glow-Reichweite (0 = unbegrenzt)", 0.0, 0.0, 256.0, 8.0));
   public final ColorSetting glowColor = this.add(new ColorSetting("Glow-Farbe", 0xFF0050));

   public PlayerEsp() {
      super("PlayerESP", "Spieler mit Tracern, Glow-Umrandung und Informationen anzeigen.", 256, 512, 0xFF0050, 1);
      this.tracers.set(true);
   }

   @Override
   protected int colorForEntity(class_1297 entity) {
      return entity instanceof class_1657 player && CombatUtil.isFriend(player) ? 0x55FF55 : super.colorForEntity(entity);
   }

   @Override
   protected boolean accept(class_1297 entity) {
      return entity instanceof class_1657 && entity != mc.field_1724 && !entity.method_7325();
   }

   public boolean shouldGlow(class_1297 entity) {
      if (!this.isEnabled() || !this.glowOutline.get() || mc.field_1724 == null || mc.field_1687 == null
         || entity == null || entity == mc.field_1724 || !(entity instanceof class_1657) || entity.method_7325()) {
         return false;
      }

      BaseFinder baseFinder = ModuleManager.get(BaseFinder.class);
      if (baseFinder.isFakeChunk(entity.method_31477() >> 4, entity.method_31479() >> 4)) {
         return false;
      }

      class_4184 camera = mc.field_1773.method_19418();
      class_243 cameraPos = camera != null && camera.method_19332()
         ? camera.method_71156()
         : mc.field_1724.method_33571();

      double maxDistance = this.glowRange.get();
      if (maxDistance > 0.0
         && entity.method_5649(cameraPos.field_1352, cameraPos.field_1351, cameraPos.field_1350) > maxDistance * maxDistance) {
         return false;
      }

      return this.throughWalls.get() || Projection.canSeeFromCamera(mc, entity);
   }

   public int outlineRgb() {
      if (this.rainbow.get()) {
         float cycleMs = 12000.0f / Math.max(1, this.rainbowSpeed.getInt());
         float hue = (System.currentTimeMillis() % (long) cycleMs) / cycleMs;
         return Color.HSBtoRGB(hue, 1.0f, 1.0f) & 0xFFFFFF;
      }
      return this.glowColor.rgb();
   }

   public static boolean shouldGlowLocal(class_1297 entity) {
      try {
         return ModuleManager.get(PlayerEsp.class).shouldGlow(entity);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public static int colorFor(class_1297 entity, int fallback) {
      try {
         if (entity instanceof class_1657 player && CombatUtil.isFriend(player)) return 0x55FF55;
         PlayerEsp esp = ModuleManager.get(PlayerEsp.class);
         return esp.shouldGlow(entity) ? esp.outlineRgb() : fallback;
      } catch (Throwable ignored) {
         return fallback;
      }
   }
}
