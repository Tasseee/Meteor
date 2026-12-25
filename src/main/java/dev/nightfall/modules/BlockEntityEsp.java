package dev.nightfall.modules;

import dev.nightfall.util.Projection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_1263;
import net.minecraft.class_1799;
import net.minecraft.class_2818;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_3965;

public abstract class BlockEntityEsp extends EspBase {
   private final List<class_2338> cache = new ArrayList<>();
   private final List<class_238> boxes = new ArrayList<>();
   private final List<Integer> groupCounts = new ArrayList<>();
   private final List<String> groupDetails = new ArrayList<>();
   private final List<java.util.Map<String, class_1799>> groupBlockIcons = new ArrayList<>();
   private final List<Set<class_2338>> groupMembers = new ArrayList<>();
   private final Map<class_2338, class_238> memberBoxCache = new HashMap<>();
   private int timer;

   protected BlockEntityEsp(String n, String d, int r, int mr, int rgb) {
      super(n, d, r, mr, rgb);
   }

   protected abstract boolean accept(class_2586 be);
   protected abstract String nameOf(class_2586 be);

   /** Subclasses may combine directly adjacent accepted block entities into one ESP box. */
   protected boolean mergeAdjacent() { return false; }

   /** Draw every member of a merged group separately while retaining its shared info panel. */
   protected boolean renderEachMember() { return false; }

   /** Scale factor for this module's labels. */
   protected float labelScale() { return 1.0F; }

   /** Maximum ESP objects submitted per frame. */
   protected int renderObjectLimit() { return this.maxObjects.getInt(); }

   /** Whether the shared ESP draw cap applies to this module. */
   protected boolean enforceGlobalRenderCap() { return true; }

   protected boolean acceptChunk(class_2818 chunk) {
      return true;
   }

   @Override
   protected void onDisable() {
      this.cache.clear();
      this.boxes.clear();
      this.groupCounts.clear();
      this.groupDetails.clear();
      this.groupBlockIcons.clear();
      this.groupMembers.clear();
      this.memberBoxCache.clear();
   }

   @Override
   public void onWorldLeave() {
      this.cache.clear();
      this.boxes.clear();
      this.groupCounts.clear();
      this.groupDetails.clear();
      this.groupBlockIcons.clear();
      this.groupMembers.clear();
      this.memberBoxCache.clear();
      this.timer = 0;
   }

   @Override
   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null && this.timer-- <= 0) {
         this.timer = 10;
         this.cache.clear();
         this.boxes.clear();
         this.groupCounts.clear();
         this.groupDetails.clear();
         this.groupMembers.clear();
         this.memberBoxCache.clear();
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
                           this.groupDetails.add("");
                           this.groupMembers.add(Set.of(bp.method_10062()));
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
            List<Set<class_2338>> sortedMembers = new ArrayList<>(this.groupMembers.size());
            for (int i : order) {
               sortedPositions.add(this.cache.get(i));
               sortedBoxes.add(this.boxes.get(i));
               sortedMembers.add(this.groupMembers.get(i));
            }
            this.cache.clear();
            this.cache.addAll(sortedPositions);
            this.boxes.clear();
            this.boxes.addAll(sortedBoxes);
            this.groupMembers.clear();
            this.groupMembers.addAll(sortedMembers);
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
      List<String> mergedDetails = new ArrayList<>();
      List<java.util.Map<String, class_1799>> mergedBlockIcons = new ArrayList<>();
      List<Set<class_2338>> mergedMembers = new ArrayList<>();
      int[][] directions = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};

      for (class_2338 seed : this.cache) {
         if (!remaining.remove(seed)) continue;
         ArrayDeque<class_2338> queue = new ArrayDeque<>();
         queue.add(seed);
         int minX = seed.method_10263(), minY = seed.method_10264(), minZ = seed.method_10260();
         int maxX = minX, maxY = minY, maxZ = minZ;
         int count = 0;
         Set<class_2338> members = new HashSet<>();
         java.util.Map<String, Integer> types = new java.util.LinkedHashMap<>();
         java.util.Map<String, class_1799> typeIcons = new java.util.LinkedHashMap<>();

         while (!queue.isEmpty()) {
            class_2338 current = queue.removeFirst();
            members.add(current.method_10062());
            count++;
            class_2586 blockEntity = mc.field_1687.method_8321(current);
            if (blockEntity != null) {
               String type = this.nameOf(blockEntity);
               types.put(type, types.getOrDefault(type, 0) + 1);
               if (!typeIcons.containsKey(type)) {
                  class_1799 blockIcon = new class_1799(mc.field_1687.method_8320(current).method_26204().method_8389());
                  typeIcons.put(type, blockIcon);
               }
            }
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
         StringBuilder details = new StringBuilder();
         for (java.util.Map.Entry<String, Integer> entry : types.entrySet()) {
            if (details.length() > 0) details.append("  •  ");
            details.append(entry.getKey()).append(": ").append(entry.getValue());
         }
         mergedDetails.add(details.toString());
         mergedBlockIcons.add(typeIcons);
         mergedMembers.add(members);
      }

      this.cache.clear();
      this.cache.addAll(mergedPositions);
      this.boxes.clear();
      this.boxes.addAll(mergedBoxes);
      this.groupCounts.clear();
      this.groupCounts.addAll(mergedCounts);
      this.groupDetails.clear();
      this.groupDetails.addAll(mergedDetails);
      this.groupBlockIcons.clear();
      this.groupBlockIcons.addAll(mergedBlockIcons);
      this.groupMembers.clear();
      this.groupMembers.addAll(mergedMembers);
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (mc.field_1687 == null || mc.field_1724 == null || !Projection.valid()) return;

      // Keep the detected groups and their info data. Modules can choose
      // whether to apply the per-module and shared per-frame render caps.
      int renderedObjects = 0;
      int renderLimit = this.renderObjectLimit();
      for (int i = 0; i < this.boxes.size() && renderedObjects < renderLimit
            && (!this.enforceGlobalRenderCap() || !this.capReached()); i++) {
         if (this.renderEachMember() && i < this.groupMembers.size()) {
            for (class_2338 member : this.groupMembers.get(i)) {
               if (renderedObjects >= renderLimit
                     || (this.enforceGlobalRenderCap() && this.capReached())) break;
               this.drawTarget(ctx, this.memberBoxCache.computeIfAbsent(member, pos -> new class_238(pos)), null, this.color.rgb());
               renderedObjects++;
            }
         } else {
            this.drawTarget(ctx, this.boxes.get(i), null, this.color.rgb());
            renderedObjects++;
         }
      }

      if (!(mc.field_1765 instanceof class_3965 hit)) return;
      class_2338 aimedBlock = hit.method_17777().method_10062();
      for (int i = 0; i < this.cache.size(); i++) {
         Set<class_2338> members = i < this.groupMembers.size()
            ? this.groupMembers.get(i) : Set.of(this.cache.get(i));
         if (!members.contains(aimedBlock)) continue;

         class_2586 be = mc.field_1687.method_8321(aimedBlock);
         if (be == null || !this.accept(be)) return;
         this.drawStorageInfo(ctx, i);
         return;
      }
   }

   private void drawStorageInfo(class_332 ctx, int index) {
      class_2338 pos = this.cache.get(index);
      int count = index < this.groupCounts.size() ? this.groupCounts.get(index) : 1;
      double distance = Math.sqrt(pos.method_40081(Projection.eyeX(), Projection.eyeY(), Projection.eyeZ()));
      java.util.List<String> lines = new java.util.ArrayList<>();
      java.util.List<class_1799> itemIcons = new java.util.ArrayList<>();
      lines.add("Storage-Übersicht");
      lines.add(count + " verbundene Blöcke");

      String details = index < this.groupDetails.size() ? this.groupDetails.get(index) : "";
      java.util.Map<String, class_1799> blockIcons = index < this.groupBlockIcons.size()
         ? this.groupBlockIcons.get(index) : java.util.Map.of();
      if (!details.isEmpty()) {
         for (String part : details.split("  •  ")) lines.add(part);
      }

      java.util.Map<String, Integer> contents = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      java.util.Map<String, class_1799> iconStacks = new java.util.HashMap<>();
      Set<class_2338> members = index < this.groupMembers.size()
         ? this.groupMembers.get(index) : Set.of(pos);
      for (class_2338 member : members) {
         class_2586 blockEntity = mc.field_1687.method_8321(member);
         if (!(blockEntity instanceof class_1263 inventory)) continue;
         for (int slot = 0; slot < inventory.method_5439(); slot++) {
            class_1799 stack = inventory.method_5438(slot);
            if (stack == null || stack.method_7960()) continue;
            String itemName = stack.method_7964().getString();
            contents.merge(itemName, stack.method_7947(), Integer::sum);
            iconStacks.putIfAbsent(itemName, stack.method_7972());
         }
      }

      lines.add("Inhalt:");
      int inventoryStartLine = lines.size();
      if (contents.isEmpty()) {
         lines.add("Keine Items / Inventar nicht lesbar");
      } else {
         for (java.util.Map.Entry<String, Integer> entry : contents.entrySet()) {
            lines.add(entry.getKey() + " x" + entry.getValue());
            itemIcons.add(iconStacks.get(entry.getKey()));
         }
      }
      lines.add("Position: " + pos.method_10263() + " " + pos.method_10264() + " " + pos.method_10260());
      lines.add("Entfernung: " + String.format(java.util.Locale.ROOT, "%.1f", distance) + " m");

      int width = 0;
      for (String line : lines) width = Math.max(width, mc.field_1772.method_1727(line));
      int panelWidth = width + 26;
      int panelHeight = lines.size() * 12 + 12;
      int x = Math.min(Projection.width() - panelWidth - 4, Projection.width() / 2 + 14);
      int y = Math.min(Projection.height() - panelHeight - 4, Projection.height() / 2 + 14);
      x = Math.max(4, x);
      y = Math.max(4, y);
      ctx.method_25294(x, y, x + panelWidth, y + panelHeight, 0xE6101018);
      ctx.method_25294(x, y, x + 2, y + panelHeight, this.color.rgb());
      int itemIndex = 0;
      for (int i = 0; i < lines.size(); i++) {
         int color = i == 0 ? 0xFFFFFFFF : 0xFFD0D0DA;
         int textX = x + 8;
         int blockTypeStart = 2;
         int blockTypeEnd = blockTypeStart + (details.isEmpty() ? 0 : details.split("  •  ").length);
         if (i >= blockTypeStart && i < blockTypeEnd) {
            String typeName = lines.get(i).split(":")[0];
            class_1799 blockIcon = blockIcons.get(typeName);
            if (blockIcon != null) {
               ctx.method_51427(blockIcon, x + 7, y + 5 + i * 12);
               textX = x + 26;
            }
         } else if (i >= inventoryStartLine && i < inventoryStartLine + itemIcons.size()) {
            class_1799 iconStack = itemIcons.get(itemIndex++);
            if (iconStack != null) {
               ctx.method_51427(iconStack, x + 7, y + 5 + i * 12);
               textX = x + 26;
            }
         }
         ctx.method_51433(mc.field_1772, lines.get(i), textX, y + 6 + i * 12, color, true);
      }
   }

   @Override
   protected void drawCleanLabel(class_332 ctx, String label, float centerX, float topY) {
      super.drawCleanLabel(ctx, label, centerX, topY, this.labelScale());
   }
}
