package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.util.InvUtil;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.class_1297;

public final class ObiTrapBot extends Module {
   private class_1309 target;
   private class_2338 anchor;
   private class_2338 pendingPosition;
   private int pendingTicks;
   private int idleTicks;
   private int previousSlot = -1;

   public ObiTrapBot() {
      super("ObsidianBox", "Baut beim Treffer automatisch eine hohle 3x3-Obsidian-Box um das Ziel.", Category.COMBAT);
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
      this.pendingTicks = 0;
      this.idleTicks = 0;
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(
            class_2561.method_43470("[ObsidianBox] Baue eine Box um " + living.method_5477().getString() + "."), false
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
         this.stop("Ziel nicht mehr verfügbar.");
         this.setEnabled(false);
         return;
      }

      class_2338 currentAnchor = this.target.method_24515();
      if (!currentAnchor.equals(this.anchor)) this.anchor = currentAnchor;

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

      class_2338 next = null;
      for (class_2338 pos : this.getBoxPositions()) {
         class_2680 state = mc.field_1687.method_8320(pos);
         if (state.method_26215() || state.method_45474()) {
            next = pos;
            break;
         }
      }

      if (next == null) {
         this.stop("Obsidian-Box fertig.");
         this.setEnabled(false);
         return;
      }

      int slot = InvUtil.ensureHotbar(class_1802.field_8281);
      if (slot < 0) {
         this.stop("Obsidian fehlt in der Hotbar.");
         this.setEnabled(false);
         return;
      }

      if (this.previousSlot < 0) this.previousSlot = InvUtil.selected();
      InvUtil.select(slot);

      if (this.tryPlace(next)) {
         this.pendingPosition = next;
         this.pendingTicks = 0;
      } else if (++this.idleTicks > 100) {
         this.stop("Keine gueltige Blockflaeche zum Platzieren gefunden.");
         this.setEnabled(false);
      }
   }

   // Gleiche hohle 3x3-Box wie in der bereitgestellten ObsidianBox-Mod:
   // Grundflaeche, Dach und vier Seitenwaende, insgesamt vier Bloecke hoch.
   private List<class_2338> getBoxPositions() {
      List<class_2338> result = new ArrayList<>();
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 2; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               boolean shell = Math.abs(dx) == 1 || Math.abs(dz) == 1 || dy == -1 || dy == 2;
               if (shell) result.add(this.anchor.method_10069(dx, dy, dz));
            }
         }
      }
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
      this.pendingTicks = 0;
      this.idleTicks = 0;
   }
}
