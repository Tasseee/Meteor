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
      if (this.timer-- > 0) {
         this.updateVisible();
         return;
      }
      this.timer = 10;
      this.scanPatterns();
      this.updateVisible();
   }

   private void scanPatterns() {
      class_2338 player = mc.field_1724.method_24515();
      int r = this.range.getInt();
      int r2 = r * r;
      int minY = Math.max(mc.field_1687.method_31607(), player.method_10264() - r);
      int maxY = Math.min(mc.field_1687.method_31600() - 1, player.method_10264() + r);
      this.candidates.clear();

      // Collect all eligible blocks first. Isolated blocks are no longer marked;
      // only complete, regular formations are accepted below.
      for (int x = player.method_10263() - r; x <= player.method_10263() + r; x++) {
         for (int z = player.method_10260() - r; z <= player.method_10260() + r; z++) {
            if (mc.field_1687.method_2935().method_21730(x >> 4, z >> 4) == null) continue;
            int dx = x - player.method_10263();
            int dz = z - player.method_10260();
            if (dx * dx + dz * dz > r2) continue;
            for (int y = minY; y <= maxY; y++) {
               if (this.excludedY(y)) continue;
               int dy = y - player.method_10264();
               if (dx * dx + dy * dy + dz * dz > r2) continue;
               class_2338 pos = new class_2338(x, y, z);
               String kind = this.kindForBlock(mc.field_1687.method_8320(pos).method_26204());
               if (kind != null) this.candidates.put(pos.method_10062(), kind);
            }
         }
      }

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

         // A valid storage-like formation must be a filled rectangle or cuboid:
         // at least 9 blocks, at least two dimensions, and no gaps in its bounds.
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
   }

   private record PatternKey(String kind, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
   }

   private record PatternMark(class_238 box, String kind, int count) {
   }
}