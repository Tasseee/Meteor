package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_332;

/**
 * Ancient Depri: Ancient Debris ESP with a heuristic filter for fake layers.
 * A chunk's horizontal Y-layer is hidden when it contains an implausibly
 * high number of Ancient Debris blocks. This detects common uniform decoy
 * layers, but cannot reveal server-hidden block states with certainty.
 */
public final class AncientDepri extends Module {
   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 48.0, 8.0, 64.0, 4.0));
   private final NumberSetting fakeLayerThreshold = this.add(new NumberSetting("Fake-Layer ab", 3.0, 2.0, 16.0, 1.0));
   private final List<class_238> found = new ArrayList<>();
   private int timer;

   private record LayerKey(int chunkX, int chunkZ, int y) {}

   public AncientDepri() {
      super("Ancient Depri", "Ancient-Debris-ESP; blendet kuenstliche Ancient-Debris-Layer aus.", Category.VISUALS);
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || this.timer-- > 0) return;
      this.timer = 12;
      this.found.clear();

      class_2338 p = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int minX = p.method_10263() - r, maxX = p.method_10263() + r;
      int minZ = p.method_10260() - r, maxZ = p.method_10260() + r;
      int minY = Math.max(mc.field_1687.method_31607(), p.method_10264() - r);
      int maxY = Math.min(mc.field_1687.method_31600(), p.method_10264() + r);

      List<class_2338> candidates = new ArrayList<>();
      Map<LayerKey, Integer> counts = new HashMap<>();

      for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
            if (mc.field_1687.method_2935().method_21730(cx, cz) == null) continue;
            int sx = Math.max(minX, cx << 4), ex = Math.min(maxX, (cx << 4) + 15);
            int sz = Math.max(minZ, cz << 4), ez = Math.min(maxZ, (cz << 4) + 15);
            for (int x = sx; x <= ex; x++) {
               for (int z = sz; z <= ez; z++) {
                  for (int y = minY; y <= maxY; y++) {
                     class_2338 pos = new class_2338(x, y, z);
                     if (mc.field_1687.method_8320(pos).method_26204() == class_2246.field_22109) {
                        candidates.add(pos);
                        counts.merge(new LayerKey(cx, cz, y), 1, Integer::sum);
                     }
                  }
               }
            }
         }
      }

      int threshold = this.fakeLayerThreshold.getInt();
      for (class_2338 pos : candidates) {
         LayerKey key = new LayerKey(pos.method_10263() >> 4, pos.method_10260() >> 4, pos.method_10264());
         if (counts.getOrDefault(key, 0) < threshold && this.found.size() < 600) {
            this.found.add(new class_238(pos));
         }
      }
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (Projection.valid()) {
         for (class_238 box : this.found) {
            Draw.box(ctx, box, 0xFFFF8A32, 2, true, true, 24);
         }
      }
   }

   @Override
   protected void onDisable() {
      this.found.clear();
   }

   @Override
   public void onWorldLeave() {
      this.found.clear();
      this.timer = 0;
   }
}
