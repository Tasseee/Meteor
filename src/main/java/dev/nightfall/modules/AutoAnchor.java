package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.CombatUtil;
import dev.nightfall.util.InvUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_746;

public final class AutoAnchor extends Module {
   private final NumberSetting targetRange = this.add(new NumberSetting("Ziel-Reichweite", 8.0, 3.0, 12.0, 1.0));
   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 4.5, 2.0, 6.0, 0.5));
   private final NumberSetting delay = this.add(new NumberSetting("Delay (Ticks)", 2.0, 1.0, 20.0, 1.0));
   private final NumberSetting maxSelf = this.add(new NumberSetting("Max. Eigenschaden", 16.0, 1.0, 20.0, 1.0));
   private int timer;
   private int pendingWait;
   private class_2338 pendingAnchor;

   public AutoAnchor() {
      super("AutoAnchor", "Setzt einen Anker, laedt ihn mit Glowstone und zuendet ihn erst nach bestaetigter Ladung.", Category.COMBAT);
   }

   private void resetSequence() {
      this.timer = 0;
      this.pendingWait = 0;
      this.pendingAnchor = null;
   }

   @Override
   public void onWorldLeave() { this.resetSequence(); }

   @Override
   protected void onDisable() { this.resetSequence(); }

   private void use(class_746 player, class_2338 pos, class_2350 face, class_243 hit) {
      mc.field_1761.method_2896(player, class_1268.field_5808, new class_3965(hit, face, pos, false));
      player.method_6104(class_1268.field_5808);
   }

   private boolean safeToDetonate(class_746 player, class_2338 pos) {
      class_243 center = new class_243(pos.method_10263() + 0.5, pos.method_10264() + 1.0, pos.method_10260() + 0.5);
      double damage = CombatUtil.explosionDamage(center, player, 5.0);
      return damage <= this.maxSelf.get() && damage < CombatUtil.effectiveHealth(player) - 1.0;
   }

   private void processPendingAnchor(class_746 player) {
      if (this.pendingAnchor == null) return;
      class_2680 state = mc.field_1687.method_8320(this.pendingAnchor);
      if (!state.method_27852(class_2246.field_23152)) {
         if (++this.pendingWait > 6) this.resetSequence();
         else this.timer = 1;
         return;
      }
      this.pendingWait = 0;
      if (!this.safeToDetonate(player, this.pendingAnchor)) {
         this.resetSequence();
         return;
      }
      int charges = (Integer)state.method_11654(class_4969.field_23153);
      class_243 top = new class_243(this.pendingAnchor.method_10263() + 0.5,
         this.pendingAnchor.method_10264() + 1.0, this.pendingAnchor.method_10260() + 0.5);
      if (charges < 1) {
         int glowstone = InvUtil.ensureHotbar(class_1802.field_8801);
         if (glowstone < 0) return;
         InvUtil.select(glowstone);
         this.use(player, this.pendingAnchor, class_2350.field_11036, top);
         this.timer = this.delay.getInt();
         return;
      }
      int activationSlot = -1;
      for (int i = 0; i < 9; i++) {
         net.minecraft.class_1799 stack = InvUtil.hotbarStack(i);
         if (stack.method_7960() || (!stack.method_31574(class_1802.field_8801)
            && !(stack.method_7909() instanceof class_1747))) {
            activationSlot = i;
            break;
         }
      }
      if (activationSlot < 0) return;
      InvUtil.select(activationSlot);
      this.use(player, this.pendingAnchor, class_2350.field_11036, top);
      this.resetSequence();
      this.timer = this.delay.getInt();
   }

   @Override
   public void onTick() {
      class_746 player = mc.field_1724;
      if (player == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null) return;
      if (!mc.field_1687.method_27983().method_29177().method_12832().equals("the_nether")) {
         this.resetSequence();
         return;
      }
      if (this.timer > 0) {
         this.timer--;
         return;
      }
      if (this.pendingAnchor != null) {
         this.processPendingAnchor(player);
         return;
      }

      class_1657 target = CombatUtil.nearestPlayer(this.targetRange.get());
      if (target == null) return;
      class_2338 candidate = target.method_24515().method_10086(2);
      class_243 center = new class_243(candidate.method_10263() + 0.5, candidate.method_10264() + 1.0, candidate.method_10260() + 0.5);
      if (player.method_33571().method_1022(center) > this.range.get() || !this.safeToDetonate(player, candidate)) return;
      class_2680 state = mc.field_1687.method_8320(candidate);
      if (state.method_27852(class_2246.field_23152)) {
         this.pendingAnchor = candidate.method_10062();
         this.processPendingAnchor(player);
         return;
      }
      if (!state.method_45474()) return;
      int anchorSlot = InvUtil.ensureHotbar(class_1802.field_23141);
      if (anchorSlot < 0) return;
      for (class_2350 direction : class_2350.values()) {
         class_2338 support = candidate.method_10093(direction);
         if (mc.field_1687.method_8320(support).method_26220(mc.field_1687, support).method_1110()) continue;
         class_2350 face = direction.method_10153();
         class_243 hit = class_243.method_24953(support).method_1031(
            face.method_10148() * 0.5, face.method_10164() * 0.5, face.method_10165() * 0.5);
         InvUtil.select(anchorSlot);
         this.use(player, support, face, hit);
         this.pendingAnchor = candidate.method_10062();
         this.pendingWait = 0;
         this.timer = this.delay.getInt();
         return;
      }
   }
}
