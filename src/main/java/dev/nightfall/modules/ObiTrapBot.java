package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.util.InvUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3965;

public final class ObiTrapBot extends Module {
   private class_1309 target;
   private class_2338 anchor;
   private class_2338 pendingPosition;
   private int minX;
   private int maxX;
   private int minZ;
   private int maxZ;
   private int phase;
   private int pendingTicks;
   private int idleTicks;
   private int previousSlot = -1;
   private final Set<class_2338> placedBoxPositions = new HashSet<>();

   public ObiTrapBot() {
      super("ObsidianBox", "Baut eine vollständig geschlossene Obsidian-Box um das Ziel und setzt es danach mit Cobwebs fest.", Category.COMBAT);
      AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
         if (!this.isEnabled() || !world.method_8608() || hand != class_1268.field_5808
            || !(entity instanceof class_1309 living) || entity instanceof class_1531 || player != mc.field_1724) {
            return class_1269.field_5812;
         }

         this.begin(living);
         return class_1269.field_5812;
      });
   }

   private void begin(class_1309 living) {
      this.restoreSlot();
      this.target = living;
      this.anchor = living.method_24515();
      this.pendingPosition = null;
      this.placedBoxPositions.clear();
      this.phase = 0;
      this.pendingTicks = 0;
      this.idleTicks = 0;
      this.updateBounds();
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(
            class_2561.method_43470("[ObsidianBox] Baue eine geschlossene Box um " + living.method_5477().getString() + "."),
            false
         );
      }
   }

   @Override
   protected void onDisable() {
      this.resetState();
   }

   @Override
   public void onWorldLeave() {
      this.resetState();
   }

   private void resetState() {
      this.restoreSlot();
      this.target = null;
      this.anchor = null;
      this.pendingPosition = null;
      this.placedBoxPositions.clear();
      this.phase = 0;
      this.pendingTicks = 0;
      this.idleTicks = 0;
   }

   @Override
   public void onTick() {
      if (this.target == null || this.anchor == null || mc.field_1724 == null
         || mc.field_1687 == null || mc.field_1761 == null) {
         return;
      }

      if (!this.target.method_5805() || this.target.method_31481()) {
         this.stop("Ziel nicht mehr verfuegbar.");
         this.setEnabled(false);
         return;
      }

      this.anchor = this.target.method_24515();
      // Recalculate both entity footprints every tick so a moving local player
      // is also included while the enclosure is being built.
      this.updateBounds();
      this.expandBoundsAroundObstacles();

      if (this.pendingPosition != null) {
         class_2680 state = mc.field_1687.method_8320(this.pendingPosition);
         if (!state.method_45474() && !state.method_26215()) {
            this.pendingPosition = null;
            this.pendingTicks = 0;
            this.idleTicks = 0;
         } else if (++this.pendingTicks < 2) {
            return;
         } else {
            this.pendingPosition = null;
            this.pendingTicks = 0;
            if (++this.idleTicks > 100) {
               this.stop("Server bestaetigt die Blockplatzierung nicht.");
               this.setEnabled(false);
               return;
            }
         }
      }

      class_2338 next = this.findNextPosition();
      if (next == null) {
         if (this.phase == 0) {
            this.phase = 1;
            this.idleTicks = 0;
            next = this.findNextPosition();
         }
         if (next == null) {
            this.stop("Geschlossene Obsidian-Box und Cobwebs fertig.");
            this.setEnabled(false);
            return;
         }
      }

      class_1792 requiredItem = this.phase == 0 ? class_1802.field_8281 : class_1802.field_8786;
      int slot = InvUtil.ensureHotbar(requiredItem);
      if (slot < 0) {
         this.stop(this.phase == 0 ? "Obsidian fehlt in der Hotbar." : "Cobwebs fehlen in der Hotbar.");
         this.setEnabled(false);
         return;
      }

      if (this.previousSlot < 0) this.previousSlot = InvUtil.selected();
      InvUtil.select(slot);

      if (this.tryPlace(next)) {
         if (this.phase == 0) this.placedBoxPositions.add(next);
         this.pendingPosition = next;
         this.pendingTicks = 0;
      } else if (++this.idleTicks > 100) {
         this.stop("Keine gueltige Blockflaeche zum Platzieren gefunden.");
         this.setEnabled(false);
      }
   }

   private class_2338 findNextPosition() {
      List<class_2338> positions = this.phase == 0 ? this.getBoxPositions() : this.getWebPositions();
      for (class_2338 pos : positions) {
         class_2680 state = mc.field_1687.method_8320(pos);
         if (state.method_26215() || state.method_45474()) return pos;
      }
      return null;
   }

   // Include nearby players in the interior footprint instead of trying to place
   // the outer wall through their occupied block space. This also encloses the
   // local player when they stand directly next to the target.
   private void updateBounds() {
      // Use the entity's real X/Z coordinates and width, not only BlockPos.
      // A player standing near a block edge can occupy two block columns.
      double targetX = this.target.method_23317();
      double targetZ = this.target.method_23321();
      double halfWidth = Math.max(0.3, this.target.method_17682() * 0.5);

      this.minX = (int)Math.floor(targetX - halfWidth + 1.0E-7);
      this.maxX = (int)Math.floor(targetX + halfWidth - 1.0E-7);
      this.minZ = (int)Math.floor(targetZ - halfWidth + 1.0E-7);
      this.maxZ = (int)Math.floor(targetZ + halfWidth - 1.0E-7);

      // Include any nearby player whose body is close enough to overlap the
      // enclosure area, including the local player. This prevents walls from
      // being placed through a player standing beside the target.
      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player == this.target || !player.method_5805()) continue;
         double dx = player.method_23317() - targetX;
         double dz = player.method_23321() - targetZ;
         // The local player is included only within a true one-block horizontal radius.
         if (player == mc.field_1724) {
            if (dx * dx + dz * dz > 1.0) continue;
         } else {
            double reach = 1.35 + player.method_17682() * 0.5;
            if (Math.abs(dx) > reach || Math.abs(dz) > reach) continue;
         }
         if (Math.abs(player.method_23318() - this.target.method_23318()) > 1.5) continue;

         double playerHalfWidth = Math.max(0.3, player.method_17682() * 0.5);
         this.minX = Math.min(this.minX, (int)Math.floor(player.method_23317() - playerHalfWidth + 1.0E-7));
         this.maxX = Math.max(this.maxX, (int)Math.floor(player.method_23317() + playerHalfWidth - 1.0E-7));
         this.minZ = Math.min(this.minZ, (int)Math.floor(player.method_23321() - playerHalfWidth + 1.0E-7));
         this.maxZ = Math.max(this.maxZ, (int)Math.floor(player.method_23321() + playerHalfWidth - 1.0E-7));
      }

      // Keep these bounds as the occupied interior footprint. The actual shell
      // is generated one block farther out so neither player is trapped in a wall.
   }

   // If a solid block occupies a planned wall cell, move that side outward.
   // Previously placed obsidian is ignored so the bounds do not keep expanding.
   private void expandBoundsAroundObstacles() {
      int baseY = this.anchor.method_10264();

      for (int attempt = 0; attempt < 64; attempt++) {
         int outerMinX = this.minX - 1;
         int outerMaxX = this.maxX + 1;
         int outerMinZ = this.minZ - 1;
         int outerMaxZ = this.maxZ + 1;
         boolean moveMinX = false;
         boolean moveMaxX = false;
         boolean moveMinZ = false;
         boolean moveMaxZ = false;

         for (int y = baseY; y <= baseY + 1; y++) {
            for (int z = outerMinZ; z <= outerMaxZ; z++) {
               if (this.isObstacle(new class_2338(outerMinX, y, z))) moveMinX = true;
               if (this.isObstacle(new class_2338(outerMaxX, y, z))) moveMaxX = true;
            }
            for (int x = outerMinX; x <= outerMaxX; x++) {
               if (this.isObstacle(new class_2338(x, y, outerMinZ))) moveMinZ = true;
               if (this.isObstacle(new class_2338(x, y, outerMaxZ))) moveMaxZ = true;
            }
         }

         if (!moveMinX && !moveMaxX && !moveMinZ && !moveMaxZ) return;
         if (moveMinX) this.minX--;
         if (moveMaxX) this.maxX++;
         if (moveMinZ) this.minZ--;
         if (moveMaxZ) this.maxZ++;
      }
   }

   private boolean isObstacle(class_2338 pos) {
      if (this.placedBoxPositions.contains(pos)) return false;
      class_2680 state = mc.field_1687.method_8320(pos);
      return !state.method_26215() && !state.method_45474();
   }

   // Fully closed shell: solid floor, continuous side walls and a complete roof.
   // The roof is one block lower, while both nearby players remain inside the same open interior.
   private List<class_2338> getBoxPositions() {
      List<class_2338> result = new ArrayList<>();
      int baseX = this.anchor.method_10263();
      int baseY = this.anchor.method_10264();
      int baseZ = this.anchor.method_10260();
      int outerMinX = this.minX - 1;
      int outerMaxX = this.maxX + 1;
      int outerMinZ = this.minZ - 1;
      int outerMaxZ = this.maxZ + 1;
      for (int x = outerMinX; x <= outerMaxX; x++) {
         for (int y = baseY - 1; y <= baseY + 2; y++) {
            for (int z = outerMinZ; z <= outerMaxZ; z++) {
               boolean shell = x == outerMinX || x == outerMaxX || z == outerMinZ
                  || z == outerMaxZ || y == baseY - 1 || y == baseY + 2;
               if (shell) result.add(new class_2338(x, y, z));
            }
         }
      }
      return result;
   }

   // Cobwebs are placed in the target's feet and head blocks after the shell is done.
   private List<class_2338> getWebPositions() {
      List<class_2338> result = new ArrayList<>();
      result.add(this.anchor);
      result.add(this.anchor.method_10084());
      return result;
   }

   private boolean tryPlace(class_2338 placePos) {
      class_2680 placeState = mc.field_1687.method_8320(placePos);
      if (!placeState.method_26215() && !placeState.method_45474()) return false;

      for (class_2350 face : class_2350.values()) {
         class_2338 neighbor = placePos.method_10093(face);
         class_2680 neighborState = mc.field_1687.method_8320(neighbor);
         if (neighborState.method_26220(mc.field_1687, neighbor).method_1110()) continue;

         class_2350 clickedSide = face.method_10153();
         class_243 hitPosition = class_243.method_24953(neighbor).method_1031(
            clickedSide.method_10148() * 0.5,
            clickedSide.method_10164() * 0.5,
            clickedSide.method_10165() * 0.5
         );
         class_3965 hit = new class_3965(hitPosition, clickedSide, neighbor, false);
         class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
         if (result.method_23665()) {
            mc.field_1724.method_6104(class_1268.field_5808);
            return true;
         }
      }
      return false;
   }

   private void restoreSlot() {
      if (this.previousSlot >= 0 && mc.field_1724 != null) InvUtil.select(this.previousSlot);
      this.previousSlot = -1;
   }

   private void stop(String message) {
      this.restoreSlot();
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("[ObsidianBox] " + message), false);
      }
      this.target = null;
      this.anchor = null;
      this.pendingPosition = null;
      this.phase = 0;
      this.pendingTicks = 0;
      this.idleTicks = 0;
   }
}
