package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_332;

/**
 * Ancient Debris ESP. Connected veins larger than eight blocks are filtered
 * out as likely anti-xray decoys. Only the block state currently sent by the
 * server can be inspected; hidden server-side states cannot be reconstructed.
 */
public final class AncientDepri extends Module {
   private static final int MAX_VEIN_SIZE = 8;
   private static final int[][] NEIGHBORS = {
      {1, 0, 0}, {-1, 0, 0},
      {0, 1, 0}, {0, -1, 0},
      {0, 0, 1}, {0, 0, -1}
   };

   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 48.0, 8.0, 64.0, 4.0));
   private final List<class_238> found = new ArrayList<>();
   private int timer;

   public AncientDepri() {
      super("Ancient Depri", "Zeigt Ancient-Debris-Adern bis 8 Bloecke; groessere Adern werden gefiltert.", Category.VISUALS);
   }

   /**
    * Collects one six-directionally connected Ancient-Debris vein.
    * Only checks already-loaded chunks and positions inside the scan range.
    */
   private int collectVein(class_2338 start, Set<class_2338> visited,
                           int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
      ArrayDeque<class_2338> pending = new ArrayDeque<>();
      pending.add(start);
      visited.add(start);
      int size = 0;

      while (!pending.isEmpty()) {
         class_2338 current = pending.removeFirst();
         size++;

         for (int[] direction : NEIGHBORS) {
            class_2338 neighbor = current.method_10069(direction[0], direction[1], direction[2]);
            int x = neighbor.method_10263();
            int y = neighbor.method_10264();
            int z = neighbor.method_10260();

            if (x < minX || x > maxX || y < minY || y > maxY || z < minZ || z > maxZ) continue;
            if (visited.contains(neighbor)) continue;
            if (mc.field_1687.method_2935().method_21730(x >> 4, z >> 4) == null) continue;

            if (mc.field_1687.method_8320(neighbor).method_26204() == class_2246.field_22109) {
               visited.add(neighbor);
               pending.addLast(neighbor);
            }
         }
      }

      return size;
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null || this.timer-- > 0) return;
      this.timer = 12;
      this.found.clear();

      class_2338 player = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int minX = player.method_10263() - r;
      int maxX = player.method_10263() + r;
      int minZ = player.method_10260() - r;
      int maxZ = player.method_10260() + r;
      int minY = Math.max(mc.field_1687.method_31607(), player.method_10264() - r);
      int maxY = Math.min(mc.field_1687.method_31600(), player.method_10264() + r);

      Set<class_2338> visited = new HashSet<>();

      for (int cx = minX >> 4; cx <= maxX >> 4 && this.found.size() < 600; cx++) {
         for (int cz = minZ >> 4; cz <= maxZ >> 4 && this.found.size() < 600; cz++) {
            if (mc.field_1687.method_2935().method_21730(cx, cz) == null) continue;

            int startX = Math.max(minX, cx << 4);
            int endX = Math.min(maxX, (cx << 4) + 15);
            int startZ = Math.max(minZ, cz << 4);
            int endZ = Math.min(maxZ, (cz << 4) + 15);

            for (int x = startX; x <= endX && this.found.size() < 600; x++) {
               for (int z = startZ; z <= endZ && this.found.size() < 600; z++) {
                  for (int y = minY; y <= maxY && this.found.size() < 600; y++) {
                     class_2338 pos = new class_2338(x, y, z);
                     if (visited.contains(pos)) continue;
                     if (mc.field_1687.method_8320(pos).method_26204() != class_2246.field_22109) continue;

                     int veinSize = this.collectVein(pos, visited, minX, maxX, minY, maxY, minZ, maxZ);
                     if (veinSize <= MAX_VEIN_SIZE) {
                        this.found.add(new class_238(pos));
                     }
                  }
               }
            }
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
