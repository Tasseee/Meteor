package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_332;
import net.minecraft.class_7923;

public final class HugosmpStorageEsp extends Module {
   private static final String STONE_ID = "minecraft:stone";
   private static final int EXCLUDED_MIN_Y = -5;
   private static final int EXCLUDED_MAX_Y = 5;
   private static final int EXCLUDED_BELOW_Y = -58;
   private static final int[][] NEIGHBORS = {
      {1, 0, 0}, {-1, 0, 0},
      {0, 1, 0}, {0, -1, 0},
      {0, 0, 1}, {0, 0, -1}
   };

   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 10.0, 1.0, 64.0, 1.0));
   private final ColorSetting deepslateColor = this.add(new ColorSetting("Deepslate-Farbe", 0xA78BFA));
   private final ColorSetting stoneColor = this.add(new ColorSetting("Stein-Farbe", 0x62D8FF));
   // Positions are deliberately retained after discovery, even if the server changes
   // the block at that location. They are cleared only when leaving the world/module.
   private final Map<class_2338, String> remembered = new HashMap<>();
   private final List<MarkedBlock> visible = new ArrayList<>();
   private int timer;

   public HugosmpStorageEsp() {
      super("HugoSMP Storage ESP",
         "Merkt sich einzelne Deepslate- und Stein-Bloecke, auch wenn sie spaeter veraendert werden.",
         Category.VISUALS);
   }

   private String blockId(class_2338 pos) {
      class_2248 block = mc.field_1687.method_8320(pos).method_26204();
      return class_7923.field_41175.method_10221(block).toString();
   }

   private String kindForId(String id) {
      if (STONE_ID.equals(id)) return "Stein";
      if (id.startsWith("minecraft:") && id.contains("deepslate")
         && !id.endsWith("_ore") && !id.endsWith("_deepslate_ore")) {
         return "Deepslate";
      }
      return null;
   }

   private boolean hasSameNeighbor(class_2338 pos, String kind) {
      for (int[] direction : NEIGHBORS) {
         class_2338 neighbor = pos.method_10069(direction[0], direction[1], direction[2]);
         int y = neighbor.method_10264();
         if (y < mc.field_1687.method_31607() || y >= mc.field_1687.method_31600()) continue;
         if (mc.field_1687.method_2935().method_21730(neighbor.method_10263() >> 4, neighbor.method_10260() >> 4) == null) continue;
         if (kind.equals(this.kindForId(this.blockId(neighbor)))) return true;
      }
      return false;
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null) return;
      if (this.timer-- > 0) {
         this.updateVisible();
         return;
      }
      this.timer = 10;

      class_2338 player = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int r2 = r * r;
      int minY = Math.max(mc.field_1687.method_31607(), player.method_10264() - r);
      int maxY = Math.min(mc.field_1687.method_31600() - 1, player.method_10264() + r);

      for (int x = player.method_10263() - r; x <= player.method_10263() + r && this.remembered.size() < 4096; x++) {
         for (int z = player.method_10260() - r; z <= player.method_10260() + r && this.remembered.size() < 4096; z++) {
            if (mc.field_1687.method_2935().method_21730(x >> 4, z >> 4) == null) continue;
            for (int y = minY; y <= maxY && this.remembered.size() < 4096; y++) {
               int dx = x - player.method_10263();
               int dy = y - player.method_10264();
               int dz = z - player.method_10260();
               if (dx * dx + dy * dy + dz * dz > r2) continue;

               if ((y >= EXCLUDED_MIN_Y && y <= EXCLUDED_MAX_Y) || y <= EXCLUDED_BELOW_Y) continue;
               class_2338 pos = new class_2338(x, y, z);
               if (this.remembered.containsKey(pos)) continue;
               String kind = this.kindForId(this.blockId(pos));
               if (kind == null || this.hasSameNeighbor(pos, kind)) continue;
               this.remembered.put(pos.method_10062(), kind);
            }
         }
      }
      this.updateVisible();
   }

   private void updateVisible() {
      this.visible.clear();
      if (mc.field_1724 == null) return;
      class_2338 player = mc.field_1724.method_24515();
      double maxDistanceSquared = (double)this.range.getInt() * this.range.getInt();
      for (Map.Entry<class_2338, String> entry : this.remembered.entrySet()) {
         class_2338 pos = entry.getKey();
         int y = pos.method_10264();
         if ((y >= EXCLUDED_MIN_Y && y <= EXCLUDED_MAX_Y) || y <= EXCLUDED_BELOW_Y) continue;
         double dx = pos.method_10263() - player.method_10263();
         double dy = pos.method_10264() - player.method_10264();
         double dz = pos.method_10260() - player.method_10260();
         if (dx * dx + dy * dy + dz * dz > maxDistanceSquared) continue;
         this.visible.add(new MarkedBlock(new class_238(pos), entry.getValue()));
      }
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (!Projection.valid()) return;
      for (MarkedBlock marked : this.visible) {
         int rgb = "Deepslate".equals(marked.kind()) ? this.deepslateColor.rgb() : this.stoneColor.rgb();
         Draw.box(ctx, marked.box(), 0xFF000000 | rgb, 2, true);
      }
   }

   @Override
   public void onWorldLeave() {
      this.remembered.clear();
      this.visible.clear();
      this.timer = 0;
   }

   private record MarkedBlock(class_238 box, String kind) {
   }
}
