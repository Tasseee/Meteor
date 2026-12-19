package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Esp2DRenderer;
import dev.nightfall.util.Projection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_332;
import net.minecraft.class_7923;

public final class AncientDepri extends Module {
   private static final String ANCIENT_DEBRIS_ID = "minecraft:ancient_debris";
   private static final int[][] NEIGHBORS = {
      {1, 0, 0}, {-1, 0, 0},
      {0, 1, 0}, {0, -1, 0},
      {0, 0, 1}, {0, 0, -1}
   };

   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 48.0, 8.0, 96.0, 4.0));
   private final NumberSetting maxBlocks = this.add(new NumberSetting("Max Debris pro Scan", 500.0, 20.0, 1000.0, 20.0));
   private final ModeSetting display = this.add(new ModeSetting("Darstellung", "3D", "3D", "2D", "Aus"));
   private final List<class_238> found = new ArrayList<>();
   private int timer;

   public AncientDepri() {
      super("Ancient Depri", "Zeigt echte Ancient-Debris-Adern mit maximal 8 zusammenhaengenden Bloecken.", Category.VISUALS);
   }

   private String blockId(class_2248 block) {
      class_2378 registry = (class_2378)class_7923.field_41175;
      return registry.method_10221(block).toString();
   }

   private boolean isRealAncientDebris(class_2248 block) {
      return ANCIENT_DEBRIS_ID.equals(this.blockId(block));
   }

   private class_238 collectVein(class_2338 start, class_2248 debris, Set<class_2338> visited) {
      ArrayDeque<class_2338> pending = new ArrayDeque<>();
      pending.add(start);
      visited.add(start);

      int minX = start.method_10263(), minY = start.method_10264(), minZ = start.method_10260();
      int maxX = minX, maxY = minY, maxZ = minZ;
      int count = 0;
      int bottomY = mc.field_1687.method_31607();
      int topY = mc.field_1687.method_31600();

      while (!pending.isEmpty()) {
         class_2338 current = pending.removeFirst();
         int x = current.method_10263(), y = current.method_10264(), z = current.method_10260();
         count++;
         minX = Math.min(minX, x);
         minY = Math.min(minY, y);
         minZ = Math.min(minZ, z);
         maxX = Math.max(maxX, x);
         maxY = Math.max(maxY, y);
         maxZ = Math.max(maxZ, z);

         for (int[] direction : NEIGHBORS) {
            class_2338 neighbor = current.method_10069(direction[0], direction[1], direction[2]);
            if (visited.contains(neighbor)) continue;

            int nx = neighbor.method_10263(), ny = neighbor.method_10264(), nz = neighbor.method_10260();
            if (ny < bottomY || ny >= topY) continue;
            // Never load chunks just to finish a vein.
            if (mc.field_1687.method_2935().method_21730(nx >> 4, nz >> 4) == null) continue;

            if (mc.field_1687.method_8320(neighbor).method_26204() == debris) {
               visited.add(neighbor);
               pending.addLast(neighbor);
            }
         }
      }

      return new class_238(minX, minY, minZ, maxX + 1.0, maxY + 1.0, maxZ + 1.0);
   }

   private int countVein(class_2338 start, class_2248 debris, Set<class_2338> visited) {
      ArrayDeque<class_2338> pending = new ArrayDeque<>();
      pending.add(start);
      visited.add(start);
      int count = 0;
      int bottomY = mc.field_1687.method_31607();
      int topY = mc.field_1687.method_31600();

      while (!pending.isEmpty()) {
         class_2338 current = pending.removeFirst();
         count++;
         for (int[] direction : NEIGHBORS) {
            class_2338 neighbor = current.method_10069(direction[0], direction[1], direction[2]);
            if (visited.contains(neighbor)) continue;
            int nx = neighbor.method_10263(), ny = neighbor.method_10264(), nz = neighbor.method_10260();
            if (ny < bottomY || ny >= topY) continue;
            if (mc.field_1687.method_2935().method_21730(nx >> 4, nz >> 4) == null) continue;
            if (mc.field_1687.method_8320(neighbor).method_26204() == debris) {
               visited.add(neighbor);
               pending.addLast(neighbor);
            }
         }
      }
      return count;
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || this.timer-- > 0) return;
      this.timer = 12;
      this.found.clear();

      class_2338 player = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int cap = this.maxBlocks.getInt();
      int minY = Math.max(mc.field_1687.method_31607(), player.method_10264() - r);
      int maxY = Math.min(mc.field_1687.method_31600(), player.method_10264() + r);
      int minX = player.method_10263() - r, maxX = player.method_10263() + r;
      int minZ = player.method_10260() - r, maxZ = player.method_10260() + r;
      int scanned = 0;
      Set<class_2338> visited = new HashSet<>();

      for (int cx = minX >> 4; cx <= maxX >> 4 && scanned < cap; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4 && scanned < cap; cz++) {
            if (mc.field_1687.method_2935().method_21730(cx, cz) == null) continue;
            int sx = Math.max(minX, cx << 4), ex = Math.min(maxX, (cx << 4) + 15);
            int sz = Math.max(minZ, cz << 4), ez = Math.min(maxZ, (cz << 4) + 15);
            for (int x = sx; x <= ex && scanned < cap; x++) {
               for (int z = sz; z <= ez && scanned < cap; z++) {
                  for (int y = minY; y <= maxY && scanned < cap; y++) {
                     class_2338 pos = new class_2338(x, y, z);
                     if (visited.contains(pos)) continue;
                     class_2248 block = mc.field_1687.method_8320(pos).method_26204();
                     if (!this.isRealAncientDebris(block)) continue;

                     Set<class_2338> vein = new HashSet<>();
                     int veinSize = this.countVein(pos, block, vein);
                     visited.addAll(vein);
                     scanned += veinSize;

                     // Show only veins containing at most eight connected real debris blocks.
                     if (veinSize <= 8) {
                        this.found.add(this.boundsForVein(vein));
                     }
                  }
               }
            }
         }
      }
   }

   private class_238 boundsForVein(Set<class_2338> vein) {
      int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
      for (class_2338 pos : vein) {
         minX = Math.min(minX, pos.method_10263());
         minY = Math.min(minY, pos.method_10264());
         minZ = Math.min(minZ, pos.method_10260());
         maxX = Math.max(maxX, pos.method_10263());
         maxY = Math.max(maxY, pos.method_10264());
         maxZ = Math.max(maxZ, pos.method_10260());
      }
      return new class_238(minX, minY, minZ, maxX + 1.0, maxY + 1.0, maxZ + 1.0);
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (Projection.valid() && !this.display.is("Aus")) {
         for (class_238 box : this.found) {
            if (this.display.is("2D")) {
               Esp2DRenderer.draw(ctx, box, 0xFFFF9A35, 2, 35, true);
            } else {
               Draw.box(ctx, box, 0xFFFF9A35, 2, true);
            }
         }
      }
   }

   @Override
   protected void onDisable() { this.found.clear(); }

   @Override
   public void onWorldLeave() { this.found.clear(); this.timer = 0; }
}
