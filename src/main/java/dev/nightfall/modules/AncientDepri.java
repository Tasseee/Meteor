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
   private final NumberSetting scanBudget = this.add(new NumberSetting("Positionen pro Scan", 6000.0, 1000.0, 50000.0, 1000.0));
   private final ModeSetting display = this.add(new ModeSetting("Darstellung", "3D", "3D", "2D", "Aus"));
   private final List<class_238> found = new ArrayList<>();
   private final Set<class_2338> visited = new HashSet<>();
   private int timer;
   private int minX, minY, minZ, sizeX, sizeY, sizeZ;
   private long scanIndex;
   private long scanVolume;
   private int originX, originY, originZ;
   private boolean scanStarted;

   public AncientDepri() {
      super("Ancient Depri", "Findet vom Server als echte Ancient Debris gelieferte Bloecke; zeigt nur Adern bis 8 Bloecke.", Category.VISUALS);
   }

   private boolean isRealAncientDebris(class_2248 block) {
      class_2378 registry = (class_2378)class_7923.field_41175;
      return ANCIENT_DEBRIS_ID.equals(registry.method_10221(block).toString());
   }

   private void beginScan() {
      class_2338 player = mc.field_1724.method_24515();
      int r = this.range.getInt();
      this.originX = player.method_10263();
      this.originY = player.method_10264();
      this.originZ = player.method_10260();
      this.minX = this.originX - r;
      this.minY = Math.max(mc.field_1687.method_31607(), this.originY - r);
      this.minZ = this.originZ - r;
      int maxX = this.originX + r;
      int maxY = Math.min(mc.field_1687.method_31600() - 1, this.originY + r);
      int maxZ = this.originZ + r;
      this.sizeX = maxX - this.minX + 1;
      this.sizeY = maxY - this.minY + 1;
      this.sizeZ = maxZ - this.minZ + 1;
      this.scanVolume = (long)this.sizeX * this.sizeY * this.sizeZ;
      this.scanIndex = 0L;
      this.visited.clear();
      this.found.clear();
      this.scanStarted = true;
   }

   private Vein scanVein(class_2338 start, class_2248 debris) {
      ArrayDeque<class_2338> pending = new ArrayDeque<>();
      Set<class_2338> vein = new HashSet<>();
      pending.add(start);
      vein.add(start);
      int minVX = start.method_10263(), minVY = start.method_10264(), minVZ = start.method_10260();
      int maxVX = minVX, maxVY = minVY, maxVZ = minVZ;

      while (!pending.isEmpty()) {
         class_2338 current = pending.removeFirst();
         int x = current.method_10263(), y = current.method_10264(), z = current.method_10260();
         minVX = Math.min(minVX, x); minVY = Math.min(minVY, y); minVZ = Math.min(minVZ, z);
         maxVX = Math.max(maxVX, x); maxVY = Math.max(maxVY, y); maxVZ = Math.max(maxVZ, z);

         for (int[] direction : NEIGHBORS) {
            class_2338 neighbor = current.method_10069(direction[0], direction[1], direction[2]);
            if (vein.contains(neighbor)) continue;
            int nx = neighbor.method_10263(), ny = neighbor.method_10264(), nz = neighbor.method_10260();
            if (ny < mc.field_1687.method_31607() || ny >= mc.field_1687.method_31600()) continue;
            if (mc.field_1687.method_2935().method_21730(nx >> 4, nz >> 4) == null) continue;
            if (mc.field_1687.method_8320(neighbor).method_26204() == debris) {
               vein.add(neighbor);
               pending.addLast(neighbor);
            }
         }
      }

      this.visited.addAll(vein);
      class_238 bounds = new class_238(minVX, minVY, minVZ, maxVX + 1.0, maxVY + 1.0, maxVZ + 1.0);
      return new Vein(bounds, vein.size());
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null) return;
      if (this.timer-- > 0) return;
      this.timer = 2;

      class_2338 player = mc.field_1724.method_24515();
      if (!this.scanStarted
         || Math.abs(player.method_10263() - this.originX) > 8
         || Math.abs(player.method_10264() - this.originY) > 8
         || Math.abs(player.method_10260() - this.originZ) > 8) {
         this.beginScan();
      }

      long budget = this.scanBudget.getInt();
      long processed = 0L;
      while (this.scanIndex < this.scanVolume && processed < budget) {
         long index = this.scanIndex++;
         processed++;
         int x = this.minX + (int)(index % this.sizeX);
         int z = this.minZ + (int)((index / this.sizeX) % this.sizeZ);
         int y = this.minY + (int)(index / ((long)this.sizeX * this.sizeZ));
         int chunkX = x >> 4, chunkZ = z >> 4;
         if (mc.field_1687.method_2935().method_21730(chunkX, chunkZ) == null) continue;

         class_2338 pos = new class_2338(x, y, z);
         if (this.visited.contains(pos)) continue;
         class_2248 block = mc.field_1687.method_8320(pos).method_26204();
         if (!this.isRealAncientDebris(block)) continue;

         Vein vein = this.scanVein(pos, block);
         if (vein.size() <= 8) this.found.add(vein.bounds());
      }

      if (this.scanIndex >= this.scanVolume) {
         this.scanStarted = false;
      }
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
   protected void onDisable() {
      this.found.clear();
      this.visited.clear();
      this.scanStarted = false;
      this.scanIndex = 0L;
   }

   @Override
   public void onWorldLeave() {
      this.onDisable();
      this.timer = 0;
   }

   private record Vein(class_238 bounds, int size) {
   }
}
