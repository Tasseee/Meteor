package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_332;
import net.minecraft.class_7923;

/** Marks player-placeable light sources and invisible light blocks through walls. */
public final class LightEsp extends Module {
   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 32.0, 4.0, 64.0, 4.0));
   private final NumberSetting height = this.add(new NumberSetting("Hoehenbereich", 24.0, 4.0, 64.0, 4.0));
   private final NumberSetting scanInterval = this.add(new NumberSetting("Scan-Intervall", 20.0, 1.0, 100.0, 1.0));
   private final NumberSetting maxResults = this.add(new NumberSetting("Max. Markierungen", 1500.0, 50.0, 3000.0, 50.0));
   private final NumberSetting lineWidth = this.add(new NumberSetting("Linienstaerke", 2.5, 1.0, 5.0, 0.5));
   private final ColorSetting lightBlockColor = this.add(new ColorSetting("Lichtblock-Farbe", 0xFF00FF));
   private final ColorSetting otherLightColor = this.add(new ColorSetting("Lichtquellen-Farbe", 0xFFDD33));
   private final List<class_238> lightBlocks = new ArrayList<>();
   private final List<Integer> colors = new ArrayList<>();
   private int timer;

   public LightEsp() {
      super("Light ESP", "Markiert platzierbare Lichtquellen und unsichtbare Lichtbloecke durch Waende.", Category.VISUALS);
   }

   private boolean isPlaceableLight(String id) {
      int separator = id.indexOf(':');
      String name = separator >= 0 ? id.substring(separator + 1) : id;
      return name.equals("light")
         || name.endsWith("torch")
         || name.endsWith("lantern")
         || name.endsWith("candle")
         || name.endsWith("campfire")
         || name.endsWith("froglight")
         || name.endsWith("copper_bulb")
         || name.equals("glowstone")
         || name.equals("shroomlight")
         || name.equals("end_rod")
         || name.equals("redstone_lamp")
         || name.equals("beacon");
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.clearResults();
         return;
      }
      if (this.timer-- > 0) return;
      this.timer = this.scanInterval.getInt();
      this.scan();
   }

   private void scan() {
      this.clearResults();
      class_2338 center = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int h = this.height.getInt();
      int max = this.maxResults.getInt();
      int minY = Math.max(mc.field_1687.method_31607(), center.method_10264() - h);
      int maxY = Math.min(mc.field_1687.method_31600() - 1, center.method_10264() + h);
      int minX = center.method_10263() - r;
      int maxX = center.method_10263() + r;
      int minZ = center.method_10260() - r;
      int maxZ = center.method_10260() + r;

      for (int cx = minX >> 4; cx <= maxX >> 4 && this.lightBlocks.size() < max; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4 && this.lightBlocks.size() < max; cz++) {
            if (mc.field_1687.method_2935().method_21730(cx, cz) == null) continue;
            int sx = Math.max(minX, cx << 4);
            int ex = Math.min(maxX, (cx << 4) + 15);
            int sz = Math.max(minZ, cz << 4);
            int ez = Math.min(maxZ, (cz << 4) + 15);

            for (int x = sx; x <= ex && this.lightBlocks.size() < max; x++) {
               for (int z = sz; z <= ez && this.lightBlocks.size() < max; z++) {
                  int dx = x - center.method_10263();
                  int dz = z - center.method_10260();
                  if (dx * dx + dz * dz > r * r) continue;
                  for (int y = minY; y <= maxY && this.lightBlocks.size() < max; y++) {
                     class_2338 pos = new class_2338(x, y, z);
                     class_2248 block = mc.field_1687.method_8320(pos).method_26204();
                     String id = class_7923.field_41175.method_10221(block).toString();
                     if (!this.isPlaceableLight(id)) continue;
                     boolean invisibleLight = id.endsWith(":light");
                     this.lightBlocks.add(new class_238(pos));
                     this.colors.add(invisibleLight ? this.lightBlockColor.rgb() : this.otherLightColor.rgb());
                  }
               }
            }
         }
      }
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (!Projection.valid()) return;
      int thickness = this.lineWidth.getInt();
      for (int i = 0; i < this.lightBlocks.size(); i++) {
         int argb = 0xFF000000 | this.colors.get(i);
         Draw.box(ctx, this.lightBlocks.get(i), argb, thickness, true, true);
      }
   }

   private void clearResults() {
      this.lightBlocks.clear();
      this.colors.clear();
   }

   @Override
   protected void onDisable() {
      this.clearResults();
   }

   @Override
   public void onWorldLeave() {
      this.clearResults();
      this.timer = 0;
   }
}
