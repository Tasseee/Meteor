package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
   private final NumberSetting minPatternBlocks = this.add(new NumberSetting("Min. Musterbloecke", 9.0, 9.0, 64.0, 1.0));
   private final ColorSetting deepslateColor = this.add(new ColorSetting("Deepslate-Muster", 0xA78BFA));
   private final ColorSetting stoneColor = this.add(new ColorSetting("Stein-Muster", 0x62D8FF));
   // A detected pattern stays marked even if its blocks are later replaced.
   private static final Map<class_2248, String> BLOCK_KIND_CACHE = new IdentityHashMap<>();
   private final Map<PatternKey, PatternMark> rememberedPatterns = new HashMap<>();
   private final Map<class_2338, String> candidates = new HashMap<>();
   private final Set<class_2338> remaining = new HashSet<>();
   private final ArrayDeque<class_2338> queue = new ArrayDeque<>();
   private final List<class_2338> component = new ArrayList<>();
   private final List<PatternMark> visible = new ArrayList<>();
   private static final int SCAN_BLOCKS_PER_TICK = 4096;
   private int scanCenterX, scanCenterY, scanCenterZ, scanRadius, scanRadiusSquared;
   private int scanMinY, scanMaxY, scanX, scanZ, scanY;
   private boolean scanInProgress;
   private int timer;

   public HugosmpStorageEsp() {
      super("HugoSMP Storage ESP",
         "Erkennt regelmaessige Deepslate- und Stein-Muster mit mindestens neun Bloecken und markiert die gesamte Formation.",
         Category.VISUALS);
   }

   private String kindForBlock(class_2248 block) {
      String cached = BLOCK_KIND_CACHE.get(block);
      if (cached != null) return cached.isEmpty() ? null : cached;
      String id = class_7923.field_41175.method_10221(block).toString();
      String kind;
      if (STONE_ID.equals(id)) {
         kind = "Stein";
      } else if (id.startsWith("minecraft:") && id.contains("deepslate")
         && !id.endsWith("_ore") && !id.endsWith("_deepslate_ore")) {
         kind = "Deepslate";
      } else {
         kind = "";
      }
      BLOCK_KIND_CACHE.put(block, kind);
      return kind.isEmpty() ? null : kind;
   }

   private boolean excludedY(int y) {
      return (y >= EXCLUDED_MIN_Y && y <= EXCLUDED_MAX_Y) || y <= EXCLUDED_BELOW_Y;
   }

   @Override
   public void onTick() {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.visible.clear();
         return;
      }
      if (!this.scanInProgress && this.timer-- <= 0) {
         this.beginScan();
         this.timer = 10;
      }
      if (this.scanInProgress) this.scanStep(SCAN_BLOCKS_PER_TICK);
      this.updateVisible();
   }

   private void beginScan() {
      class_2338 player = mc.field_1724.method_24515();
      this.scanCenterX = player.method_10263();
      this.scanCenterY = player.method_10264();
      this.scanCenterZ = player.method_10260();
      this.scanRadius = this.range.getInt();
      this.scanRadiusSquared = this.scanRadius * this.scanRadius;
      this.scanMinY = Math.max(mc.field_1687.method_31607(), this.scanCenterY - this.scanRadius);
      this.scanMaxY = Math.min(mc.field_1687.method_31600() - 1, this.scanCenterY + this.scanRadius);
      this.scanX = this.scanCenterX - this.scanRadius;
      this.scanZ = this.scanCenterZ - this.scanRadius;
      this.scanY = this.scanMinY;
      this.candidates.clear();
      this.scanInProgress = true;
   }

   // Spread world reads over multiple ticks so a large configured radius cannot
   // freeze a single client tick. No scan positions or detection rules are skipped.
   private void scanStep(int budget) {
      int processed = 0;
      int maxX = this.scanCenterX + this.scanRadius;
      int maxZ = this.scanCenterZ + this.scanRadius;
      while (this.scanInProgress && processed < budget) {
         if (this.scanX > maxX) {
            this.finishScan();
            return;
         }
         if (this.scanZ > maxZ) {
            this.scanZ = this.scanCenterZ - this.scanRadius;
            this.scanX++;
            continue;
         }
         int dx = this.scanX - this.scanCenterX;
         int dz = this.scanZ - this.scanCenterZ;
         if (dx * dx + dz * dz > this.scanRadiusSquared
            || mc.field_1687.method_2935().method_21730(this.scanX >> 4, this.scanZ >> 4) == null) {
            this.scanZ++;
            this.scanY = this.scanMinY;
            continue;
         }
         if (this.scanY > this.scanMaxY) {
            this.scanZ++;
            this.scanY = this.scanMinY;
            continue;
         }
         int y = this.scanY++;
         processed++;
         if (this.excludedY(y)) continue;
         int dy = y - this.scanCenterY;
         if (dx * dx + dy * dy + dz * dz > this.scanRadiusSquared) continue;
         class_2338 pos = new class_2338(this.scanX, y, this.scanZ);
         String kind = this.kindForBlock(mc.field_1687.method_8320(pos).method_26204());
         if (kind != null) this.candidates.put(pos.method_10062(), kind);
      }
      if (this.scanInProgress && (this.scanX > maxX)) this.finishScan();
   }

   private void finishScan() {
      this.remaining.clear();
      this.remaining.addAll(this.candidates.keySet());
      this.queue.clear();
      while (!this.remaining.isEmpty()) {
         class_2338 seed = this.remaining.iterator().next();
         this.remaining.remove(seed);
         this.queue.clear();
         this.queue.add(seed);
         String kind = this.candidates.get(seed);
         this.component.clear();
         int minX = seed.method_10263(), maxX = minX;
         int minBlockY = seed.method_10264(), maxBlockY = minBlockY;
         int minZ = seed.method_10260(), maxZ = minZ;

         while (!this.queue.isEmpty()) {
            class_2338 current = this.queue.removeFirst();
            this.component.add(current);
            minX = Math.min(minX, current.method_10263());
            maxX = Math.max(maxX, current.method_10263());
            minBlockY = Math.min(minBlockY, current.method_10264());
            maxBlockY = Math.max(maxBlockY, current.method_10264());
            minZ = Math.min(minZ, current.method_10260());
            maxZ = Math.max(maxZ, current.method_10260());

            for (int[] direction : NEIGHBORS) {
               class_2338 neighbor = current.method_10069(direction[0], direction[1], direction[2]);
               if (kind.equals(this.candidates.get(neighbor)) && this.remaining.remove(neighbor)) {
                  this.queue.addLast(neighbor);
               }
            }
         }

         int count = this.component.size();
         int sizeX = maxX - minX + 1;
         int sizeY = maxBlockY - minBlockY + 1;
         int sizeZ = maxZ - minZ + 1;
         long volume = (long)sizeX * sizeY * sizeZ;
         boolean hasArea = (sizeX > 1 && sizeY > 1)
            || (sizeX > 1 && sizeZ > 1)
            || (sizeY > 1 && sizeZ > 1);
         if (count < this.minPatternBlocks.getInt() || !hasArea || count != volume) continue;

         PatternKey key = new PatternKey(kind, minX, minBlockY, minZ, maxX, maxBlockY, maxZ);
         this.rememberedPatterns.putIfAbsent(
            key,
            new PatternMark(
               new class_238(minX, minBlockY, minZ, maxX + 1.0, maxBlockY + 1.0, maxZ + 1.0),
               kind,
               count
            )
         );
      }
      this.scanInProgress = false;
   }

   private void updateVisible() {
      this.visible.clear();
      if (mc.field_1724 == null) return;
      class_2338 player = mc.field_1724.method_24515();
      double maxDistanceSquared = (double)this.range.getInt() * this.range.getInt();
      for (PatternMark pattern : this.rememberedPatterns.values()) {
         class_238 box = pattern.box();
         double dx = (box.field_1323 + box.field_1320) * 0.5 - player.method_10263();
         double dy = (box.field_1322 + box.field_1325) * 0.5 - player.method_10264();
         double dz = (box.field_1321 + box.field_1324) * 0.5 - player.method_10260();
         if (dx * dx + dy * dy + dz * dz > maxDistanceSquared) continue;
         if (this.excludedY((int)Math.floor((box.field_1322 + box.field_1325) * 0.5))) continue;
         this.visible.add(pattern);
      }
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (!Projection.valid()) return;
      for (PatternMark pattern : this.visible) {
         int rgb = "Deepslate".equals(pattern.kind()) ? this.deepslateColor.rgb() : this.stoneColor.rgb();
         Draw.box(ctx, pattern.box(), 0xFF000000 | rgb, 2, true);
      }
   }

   @Override
   public void onWorldLeave() {
      this.rememberedPatterns.clear();
      this.visible.clear();
      this.timer = 0;
      this.scanInProgress = false;
      this.candidates.clear();
      this.remaining.clear();
      this.queue.clear();
      this.component.clear();
   }

   private record PatternKey(String kind, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
   }

   private record PatternMark(class_238 box, String kind, int count) {
   }
}