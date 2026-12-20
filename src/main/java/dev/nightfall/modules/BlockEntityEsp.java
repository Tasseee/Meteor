package dev.nightfall.modules;

import dev.nightfall.util.Projection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2818;
import net.minecraft.class_332;
import net.minecraft.class_4184;

public abstract class BlockEntityEsp extends EspBase {
   private final List<class_2338> cache = new ArrayList<>();
   private final List<class_238> boxes = new ArrayList<>();
   private final List<Integer> groupCounts = new ArrayList<>();
   private int timer;

   protected BlockEntityEsp(String n, String d, int r, int mr, int rgb) {
      super(n, d, r, mr, rgb);
   }

   protected abstract boolean accept(class_2586 be);
   protected abstract String nameOf(class_2586 be);

   /** Subclasses may combine directly adjacent accepted block entities into one ESP box. */
   protected boolean mergeAdjacent() { return false; }

   /** Scale factor for this module's labels. */
   protected float labelScale() { return 1.0F; }

   protected boolean acceptChunk(class_2818 chunk) {
      return true;
   }

   @Override
   protected void onDisable() {
      this.cache.clear();
      this.boxes.clear();
      this.groupCounts.clear();
   }

   @Override
   public void onWorldLeave() {
      this.cache.clear();
      this.boxes.clear();
      this.groupCounts.clear();
      this.timer = 0;
   }

   @Override
   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null && this.timer-- <= 0) {
         this.timer = 10;
         this.cache.clear();
         this.boxes.clear();
         this.groupCounts.clear();
         int r = this.range.getInt();
         class_4184 camera = mc.field_1773.method_19418();
         class_243 origin = camera != null && camera.method_19332() ? camera.method_71156() : mc.field_1724.method_33571();
         double px = origin.field_1352;
         double py = origin.field_1351;
         double pz = origin.field_1350;
         int pcx = (int)Math.floor(px) >> 4;
         int pcz = (int)Math.floor(pz) >> 4;
         int cr = (r >> 4) + 1;
         double r2 = (double)r * r;

         for (int dz = -cr; dz <= cr; dz++) {
            for (int dx = -cr; dx <= cr; dx++) {
               class_2818 ch = mc.field_1687.method_2935().method_21730(pcx + dx, pcz + dz);
               if (ch != null && this.acceptChunk(ch)) {
                  for (class_2586 be : ch.method_12214().values()) {
                     if (this.accept(be)) {
                        class_2338 bp = be.method_11016();
                        if (!(bp.method_40081(px, py, pz) > r2)) {
                           this.cache.add(bp.method_10062());
                           this.boxes.add(new class_238(bp));
                           this.groupCounts.add(1);
                        }
                     }
                  }
               }
            }
         }

         List<Integer> order = new ArrayList<>(this.cache.size());
         for (int i = 0; i < this.cache.size(); i++) order.add(i);
         order.sort(Comparator.comparingDouble(ix -> this.cache.get(ix).method_40081(px, py, pz)));
         if (!order.isEmpty()) {
            List<class_2338> sortedPositions = new ArrayList<>(this.cache.size());
            List<class_238> sortedBoxes = new ArrayList<>(this.boxes.size());
            for (int i : order) {
               sortedPositions.add(this.cache.get(i));
               sortedBoxes.add(this.boxes.get(i));
            }
            this.cache.clear();
            this.cache.addAll(sortedPositions);
            this.boxes.clear();
            this.boxes.addAll(sortedBoxes);
         }

         if (this.mergeAdjacent() && this.cache.size() > 1) {
            this.mergeConnected();
         }
      }
   }

   private void mergeConnected() {
      Set<class_2338> remaining = new HashSet<>(this.cache);
      List<class_2338> mergedPositions = new ArrayList<>();
      List<class_238> mergedBoxes = new ArrayList<>();
      List<Integer> mergedCounts = new ArrayList<>();
      int[][] directions = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};

      for (class_2338 seed : this.cache) {
         if (!remaining.remove(seed)) continue;
         ArrayDeque<class_2338> queue = new ArrayDeque<>();
         queue.add(seed);
         int minX = seed.method_10263(), minY = seed.method_10264(), minZ = seed.method_10260();
         int maxX = minX, maxY = minY, maxZ = minZ;
         int count = 0;

         while (!queue.isEmpty()) {
            class_2338 current = queue.removeFirst();
            count++;
            minX = Math.min(minX, current.method_10263());
            minY = Math.min(minY, current.method_10264());
            minZ = Math.min(minZ, current.method_10260());
            maxX = Math.max(maxX, current.method_10263());
            maxY = Math.max(maxY, current.method_10264());
            maxZ = Math.max(maxZ, current.method_10260());

            for (int[] dir : directions) {
               class_2338 neighbor = current.method_10069(dir[0], dir[1], dir[2]);
               if (remaining.remove(neighbor)) queue.addLast(neighbor);
            }
         }

         mergedPositions.add(seed);
         mergedBoxes.add(new class_238(minX, minY, minZ, maxX + 1.0, maxY + 1.0, maxZ + 1.0));
         mergedCounts.add(count);
      }

      this.cache.clear();
      this.cache.addAll(mergedPositions);
      this.boxes.clear();
      this.boxes.addAll(mergedBoxes);
      this.groupCounts.clear();
      this.groupCounts.addAll(mergedCounts);
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (mc.field_1687 != null && mc.field_1724 != null && Projection.valid()) {
         int n = this.cache.size();
         int shown = 0;
         for (int i = 0; i < n && shown < this.maxObjects.getInt() && !this.capReached(); i++) {
            class_2338 bp = this.cache.get(i);
            class_2586 be = mc.field_1687.method_8321(bp);
            if (be != null && this.accept(be)) {
               double d = Math.sqrt(bp.method_40081(Projection.eyeX(), Projection.eyeY(), Projection.eyeZ()));
               int count = i < this.groupCounts.size() ? this.groupCounts.get(i) : 1;
               String name = count > 1 ? count + " Blöcke" : this.nameOf(be);
               this.drawTarget(ctx, this.boxes.get(i), this.label(name, d), this.color.rgb());
               shown++;
            }
         }
      }
   }

   @Override
   protected void drawCleanLabel(class_332 ctx, String label, float centerX, float topY) {
      super.drawCleanLabel(ctx, label, centerX, topY, this.labelScale());
   }
}
