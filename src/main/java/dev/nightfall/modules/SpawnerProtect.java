package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.CombatUtil;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_6880;
import net.minecraft.class_7924;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2246;
import net.minecraft.class_7923;

public final class SpawnerProtect extends Module {
   private final NumberSetting radius = this.add(new NumberSetting("Spawner-Suchradius", 12.0, 4.0, 24.0, 1.0));
   private final NumberSetting threatRange = this.add(new NumberSetting("Feind-Reichweite", 12.0, 4.0, 32.0, 1.0));
   private final BoolSetting mineOnThreat = this.add(new BoolSetting("Bei fremdem Spieler abbauen", true));
   private final BoolSetting stashInEnderChest = this.add(new BoolSetting("Spawner in Endertruhe lagern", true));
   private final Set<class_2338> tracked = new HashSet<>();
   private class_2338 miningTarget;
   private boolean ownsSneak;
   private boolean previousSneak;
   private int ticks;

   public SpawnerProtect() {
      super("SpawnerProtect", "Erkennt fremde Spieler, baut Spawner mit deiner ausgeruesteten Silk-Touch-Spitzhacke ab und lagert gedroppte Spawner in der Endertruhe.", Category.MISC);
   }

   @Override
   protected void onEnable() {
      this.tracked.clear();
      this.miningTarget = null;
      this.ticks = 0;
   }

   @Override
   protected void onDisable() {
      this.releaseSneak();
      this.tracked.clear();
      this.miningTarget = null;
   }

   @Override
   public void onWorldLeave() {
      this.releaseSneak();
      this.tracked.clear();
      this.miningTarget = null;
      this.ticks = 0;
   }

   private void releaseSneak() {
      if (this.ownsSneak && mc.field_1690 != null) {
         mc.field_1690.field_1832.method_23481(this.previousSneak);
      }
      this.ownsSneak = false;
   }

   private static String itemId(class_1799 stack) {
      if (stack == null || stack.method_7960()) return "";
      return class_7923.field_41178.method_10221(stack.method_7909()).toString();
   }

   private boolean hasHeldPickaxe(class_1657 player) {
      class_1799 held = player.method_6047();
      String id = itemId(held);
      if (!id.endsWith("_pickaxe") || mc.field_1687 == null) return false;
      class_6880<?> silkTouch = mc.field_1687.method_30349()
         .method_30530(class_7924.field_41265)
         .method_40264(class_1893.field_9099)
         .orElse(null);
      return silkTouch != null && class_1890.method_8225(silkTouch, held) > 0;
   }

   private void scanSpawners(class_2338 center) {
      int r = this.radius.getInt();
      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               if (x * x + y * y + z * z > r * r) continue;
               class_2338 pos = center.method_10069(x, y, z);
               if (mc.field_1687.method_22340(pos)
                  && mc.field_1687.method_8320(pos).method_27852(class_2246.field_10260)) {
                  this.tracked.add(pos.method_10062());
               }
            }
         }
      }
      this.tracked.removeIf(pos -> !mc.field_1687.method_8320(pos).method_27852(class_2246.field_10260));
   }

   private class_2338 nearestTracked(class_2338 center) {
      class_2338 best = null;
      double bestDistance = Double.MAX_VALUE;
      for (class_2338 pos : this.tracked) {
         double distance = pos.method_10262(center);
         if (distance < bestDistance && distance <= this.radius.get() * this.radius.get()) {
            best = pos;
            bestDistance = distance;
         }
      }
      return best;
   }

   private void mine(class_1657 player, class_2338 pos) {
      if (!this.ownsSneak) {
         this.previousSneak = mc.field_1690.field_1832.method_1434();
         this.ownsSneak = true;
      }
      mc.field_1690.field_1832.method_23481(true);

      class_243 eye = player.method_33571();
      class_243 center = new class_243(pos.method_10263() + 0.5, pos.method_10264() + 0.5, pos.method_10260() + 0.5);
      double dx = center.field_1352 - eye.field_1352;
      double dy = center.field_1351 - eye.field_1351;
      double dz = center.field_1350 - eye.field_1350;
      float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
      player.method_36456(yaw);
      player.method_36457(pitch);

      if (this.miningTarget == null || !this.miningTarget.equals(pos)) {
         this.miningTarget = pos.method_10062();
         mc.field_1761.method_2910(this.miningTarget, class_2350.field_11036);
      }
      mc.field_1761.method_2902(this.miningTarget, class_2350.field_11036);
   }

   private void moveSpawnerItemsToEnderChest(class_1657 player) {
      if (!this.stashInEnderChest.get() || mc.field_1755 == null || player.field_7512 == player.field_7498) return;
      String title = mc.field_1755.method_25440().getString().toLowerCase(Locale.ROOT);
      if (!title.contains("ender")) return;
      for (int slot = 27; slot < player.field_7512.field_7761.size(); slot++) {
         class_1799 stack = player.field_7512.method_7611(slot).method_7677();
         if (itemId(stack).equals("minecraft:spawner")) {
            mc.field_1761.method_2906(player.field_7512.field_7763, slot, 0, class_1713.field_7794, player);
         }
      }
   }

   @Override
   public void onTick() {
      class_1657 player = mc.field_1724;
      if (player == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1690 == null) return;
      this.moveSpawnerItemsToEnderChest(player);

      if (++this.ticks % 10 == 0) this.scanSpawners(player.method_24515());
      class_1657 threat = CombatUtil.nearestPlayer(this.threatRange.get());
      if (!this.mineOnThreat.get() || threat == null || mc.field_1755 != null || !this.hasHeldPickaxe(player)) {
         this.releaseSneak();
         this.miningTarget = null;
         return;
      }

      if (this.miningTarget != null
         && !mc.field_1687.method_8320(this.miningTarget).method_27852(class_2246.field_10260)) {
         this.tracked.remove(this.miningTarget);
         this.miningTarget = null;
      }
      if (this.miningTarget == null) this.miningTarget = this.nearestTracked(player.method_24515());
      if (this.miningTarget == null) {
         this.releaseSneak();
         return;
      }
      this.mine(player, this.miningTarget);
   }
}
