package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.ModuleManager;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.module.setting.KeySetting;
import dev.nightfall.util.CombatUtil;
import dev.nightfall.util.InvUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_3965;
import net.minecraft.class_1511;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_304;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

public class AutoPvp extends Module {
   private final NumberSetting follow = this.add(new NumberSetting("Verfolgen bis (Bloecke)", 32.0, 4.0, 48.0, 1.0));
   private final NumberSetting stop = this.add(new NumberSetting("Abstand halten", 2.4, 1.5, 5.0, 0.1));
   private final NumberSetting reach = this.add(new NumberSetting("Angriffsreichweite", 3.4, 1.0, 6.0, 0.1));
   private final NumberSetting turnSpeed = this.add(new NumberSetting("Drehgeschwindigkeit", 35.0, 3.0, 45.0, 1.0));
   private final BoolSetting smoothLook = this.add(new BoolSetting("Smooth Rotation", true));
   private final BoolSetting attack = this.add(new BoolSetting("Angreifen", true));
   private final BoolSetting swordCrits = this.add(new BoolSetting("Schwert-Crits ohne CrystalAura", true));
   private final BoolSetting strafe = this.add(new BoolSetting("Strafen", false));
   private final BoolSetting driveBy = this.add(new BoolSetting("An Gegner vorbeilaufen", true));
   private final NumberSetting driveBySwitchTicks = this.add(new NumberSetting("Drive-by Seitenwechsel", 2.0, 1.0, 4.0, 1.0));
   private final BoolSetting jump = this.add(new BoolSetting("Springen bei Hindernis", true));
   private final BoolSetting dauerCrit = this.add(new BoolSetting("Dauer-Crit", true));
   private final BoolSetting useWindchargeMace = this.add(new BoolSetting("Windcharge -> Mace", true));
   private final KeySetting maceWindchargeKey = this.add(new KeySetting("Mace Windcharge Taste", GLFW.GLFW_KEY_R));
   private final BoolSetting useShieldBreak = this.add(new BoolSetting("Schild mit Axt kontern", true));
   private final BoolSetting useAutoGap = this.add(new BoolSetting("AutoGap", true));
   private final NumberSetting gapHealth = this.add(new NumberSetting("AutoGap Leben", 10.0, 2.0, 19.0, 1.0));
   private final BoolSetting useAutoTotem = this.add(new BoolSetting("AutoTotem integrieren", true));
   private final BoolSetting useCrystalAura = this.add(new BoolSetting("CrystalAura integrieren", true));
   private final BoolSetting useAutoAnchor = this.add(new BoolSetting("AutoAnchor integrieren", false));
   private final BoolSetting useMaceAssist = this.add(new BoolSetting("MaceAssist integrieren", true));
   private final BoolSetting pearlChase = this.add(new BoolSetting("Pearl zum Gegner", true));
   private final NumberSetting pearlDistance = this.add(new NumberSetting("Pearl ab Distanz", 12.0, 6.0, 24.0, 1.0));
   private int pearlUseDelay;
   private int crystalComboPhase;
   private int crystalComboTicks;
   private int crystalComboTargetId = -1;
   private class_2338 crystalComboBase;
   private class_2338 lastCrystalObsidianBase;
   private boolean driving;
   private boolean wasForward;
   private boolean wasSprint;
   private boolean wasLeft;
   private boolean wasRight;
   private boolean wasJump;
   private boolean gapEating;
   private boolean gapUsed;
   private boolean gapPreviousUsePressed;
   private int gapPreviousSlot;
   private int gapTicks;
   private int gapCooldown;
   private boolean ownsAutoTotem;
   private boolean ownsCrystalAura;
   private boolean ownsAutoAnchor;
   private boolean ownsMaceAssist;
   private int strafeDir = 1;
   private int strafeTimer;
   private int driveByDir = 1;
   private int driveByTimer;
   private int critTargetId = -1;
   private int shieldPreviousSlot = -1;
   private int shieldAxeSlot = -1;
   private int shieldTargetId = -1;
   private AutoPvp.WindchargeMacePhase windchargeMacePhase = AutoPvp.WindchargeMacePhase.NONE;
   private class_1657 windchargeMaceTarget;
   private class_1657 currentTarget;
   private int windchargeMaceTicks;
   private int originalSlot = -1;
   private int windSlot = -1;
   private int maceSlot = -1;
   private boolean windchargeMaceRequested;
   private boolean windchargeMaceKeyDown;
   private int critJumpDelayTicks;
   private boolean wasAirborne;
   private int critOrbitDir = 1;

   public AutoPvp() {
      super("AutoPvP", "Kaempft situationsabhaengig mit sanfter Rotation und Umgebungschecks.", Category.COMBAT);
   }

   public class_1657 getTarget() { return this.currentTarget; }

   public boolean isCrystalComboEnabled() {
      return this.isEnabled() && this.crystalComboPhase > 1;
   }

   @Override
   protected void onEnable() {
      this.syncAssistModules();
   }

   @Override
   protected void onDisable() {
      this.pearlUseDelay = 0;
      this.currentTarget = null;
      this.finishAutoGap();
      this.gapCooldown = 0;
      this.resetCritCycle();
      this.critJumpDelayTicks = 0;
      this.wasAirborne = false;
      this.driveByTimer = 0;
      this.resetCrystalCombo();
      this.windchargeMaceKeyDown = false;
      this.windchargeMaceRequested = false;
      this.windchargeMaceKeyDown = false;
      this.windchargeMaceRequested = false;
      this.cancelWindchargeMace(true);
      this.releaseShieldAxe();
      this.release();
      this.disableOwnedAssistModules();
   }

   private void syncAssistModules() {
      this.ownsAutoTotem = this.syncModule(AutoTotem.class, this.useAutoTotem.get(), this.ownsAutoTotem);
      this.ownsCrystalAura = this.syncModule(CrystalAura.class, this.useCrystalAura.get(), this.ownsCrystalAura);
      this.ownsAutoAnchor = this.syncModule(AutoAnchor.class, this.useAutoAnchor.get(), this.ownsAutoAnchor);
      this.ownsMaceAssist = this.syncModule(MaceAssist.class, this.useMaceAssist.get(), this.ownsMaceAssist);
   }

   private <T extends Module> boolean syncModule(Class<T> type, boolean requested, boolean owned) {
      T module = ModuleManager.get(type);
      if (requested) {
         if (!module.isEnabled()) {
            module.setEnabled(true);
            return true;
         } else {
            return owned;
         }
      } else {
         if (owned && module.isEnabled()) {
            module.setEnabled(false);
         }

         return false;
      }
   }

   private void disableOwnedAssistModules() {
      this.disableIfOwned(AutoTotem.class, this.ownsAutoTotem);
      this.disableIfOwned(CrystalAura.class, this.ownsCrystalAura);
      this.disableIfOwned(AutoAnchor.class, this.ownsAutoAnchor);
      this.disableIfOwned(MaceAssist.class, this.ownsMaceAssist);
      this.ownsAutoTotem = this.ownsCrystalAura = this.ownsAutoAnchor = this.ownsMaceAssist = false;
   }

   private <T extends Module> void disableIfOwned(Class<T> type, boolean owned) {
      if (owned) {
         T module = ModuleManager.get(type);
         if (module.isEnabled()) {
            module.setEnabled(false);
         }
      }
   }

   private void finishAutoGap() {
      if (this.gapEating && mc.field_1690 != null) {
         mc.field_1690.field_1904.method_23481(this.gapPreviousUsePressed);
         InvUtil.select(this.gapPreviousSlot);
      }
      this.gapEating = false;
      this.gapUsed = false;
      this.gapTicks = 0;
   }

   private void tickAutoGap(class_746 player) {
      if (!this.useAutoGap.get() || mc.field_1755 != null || mc.field_1690 == null || mc.field_1761 == null) {
         if (this.gapEating) this.finishAutoGap();
         return;
      }
      if (this.gapCooldown > 0) this.gapCooldown--;
      if (this.gapEating) {
         this.gapTicks++;
         if (player.method_6115()) this.gapUsed = true;
         if ((!this.gapUsed || player.method_6115()) && this.gapTicks <= 60) {
            mc.field_1690.field_1904.method_23481(true);
         } else {
            this.finishAutoGap();
            this.gapCooldown = 32;
         }
         return;
      }
      if (this.gapCooldown <= 0 && !player.method_6115()
         && player.method_6032() + player.method_6067() <= this.gapHealth.get()) {
         int slot = InvUtil.ensureHotbar(class_1802.field_8367);
         if (slot < 0) slot = InvUtil.ensureHotbar(class_1802.field_8463);
         if (slot >= 0) {
            this.gapPreviousSlot = InvUtil.selected();
            this.gapPreviousUsePressed = mc.field_1690.field_1904.method_1434();
            InvUtil.select(slot);
            mc.field_1690.field_1904.method_23481(true);
            this.gapEating = true;
         }
      }
   }

   private void resetCritCycle() {
      this.critTargetId = -1;
      this.critOrbitDir = 1;
   }

   private void resetCrystalCombo() {
      this.crystalComboPhase = 0;
      this.crystalComboTicks = 0;
      this.crystalComboTargetId = -1;
      this.crystalComboBase = null;
   }

   private void releaseShieldAxe() {
      if (this.shieldAxeSlot >= 0 && mc.field_1724 != null && mc.field_1724.method_31548().method_67532() == this.shieldAxeSlot && this.shieldPreviousSlot >= 0
         )
       {
         InvUtil.select(this.shieldPreviousSlot);
      }

      this.shieldPreviousSlot = this.shieldAxeSlot = this.shieldTargetId = -1;
   }

   private void updateShieldAxe(class_1657 target) {
      if (this.useShieldBreak.get() && target != null && target.method_6039()) {
         if (this.shieldTargetId != -1 && this.shieldTargetId != target.method_5628()) {
            this.releaseShieldAxe();
         }

         if (this.shieldAxeSlot >= 0) {
            if (InvUtil.selected() != this.shieldAxeSlot) {
               this.shieldPreviousSlot = this.shieldAxeSlot = this.shieldTargetId = -1;
            }
         } else {
            int axe = InvUtil.ensureHotbar(class_1802.field_22025);
            if (axe < 0) {
               axe = InvUtil.ensureHotbar(class_1802.field_8556);
            }

            if (axe < 0) {
               axe = InvUtil.ensureHotbar(class_1802.field_8475);
            }

            if (axe >= 0) {
               this.shieldPreviousSlot = InvUtil.selected();
               this.shieldAxeSlot = axe;
               this.shieldTargetId = target.method_5628();
               InvUtil.select(axe);
            }
         }
      } else {
         this.releaseShieldAxe();
      }
   }

   private void release() {
      if (this.driving && mc.field_1690 != null) {
         mc.field_1690.field_1894.method_23481(this.wasForward);
         mc.field_1690.field_1867.method_23481(this.wasSprint);
         mc.field_1690.field_1913.method_23481(this.wasLeft);
         mc.field_1690.field_1849.method_23481(this.wasRight);
         mc.field_1690.field_1903.method_23481(this.wasJump);
         class_304.method_1424();
         this.driving = false;
      }
   }

   private void aimAt(double x, double y, double z) {
      class_746 p = mc.field_1724;
      if (p != null) {
         class_243 eye = p.method_33571();
         double dx = x - eye.field_1352;
         double dy = y - eye.field_1351;
         double dz = z - eye.field_1350;
         float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
         float pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
         if (!this.smoothLook.get()) {
            p.method_36456(yaw);
            p.method_36457(pitch);
         } else {
            // Do not snap the head by a huge amount every tick. The old 35-degree
            // per-tick limit caused visible shaking when the target moved.
            float yawError = class_3532.method_15393(yaw - p.method_36454());
            float pitchError = pitch - p.method_36455();
            if (Math.abs(yawError) < 0.35F) yawError = 0.0F;
            if (Math.abs(pitchError) < 0.25F) pitchError = 0.0F;

            float speed = this.turnSpeed.get().floatValue();
            float maxYaw = 2.0F + speed * 0.22F;
            float maxPitch = 1.5F + speed * 0.16F;
            float yawStep = class_3532.method_15363(yawError, -maxYaw, maxYaw);
            float pitchStep = class_3532.method_15363(pitchError, -maxPitch, maxPitch);

            p.method_36456(p.method_36454() + yawStep);
            p.method_36457(class_3532.method_15363(p.method_36455() + pitchStep, -90.0F, 90.0F));
         }
      }
   }

   private boolean isAimAligned(class_746 p, class_1657 target) {
      class_243 eye = p.method_33571();
      double dx = target.method_23317() - eye.field_1352;
      double dy = target.method_23323(0.5) - eye.field_1351;
      double dz = target.method_23321() - eye.field_1350;
      float desiredYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float desiredPitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
      float yawError = Math.abs(class_3532.method_15393(desiredYaw - p.method_36454()));
      float pitchError = Math.abs(desiredPitch - p.method_36455());
      return yawError <= 12.0F && pitchError <= 12.0F;
   }

   private boolean clearAbove(class_746 p, int height) {
      class_2338 feet = p.method_24515();

      for (int y = 1; y <= height; y++) {
         class_2338 pos = feet.method_10086(y);
         class_2680 state = mc.field_1687.method_8320(pos);
         if (!state.method_26220(mc.field_1687, pos).method_1110()) {
            return false;
         }
      }

      return !p.method_5799() && !p.method_5771() && !p.method_6128() && !p.method_5765();
   }

   private boolean isObsidian(class_2338 pos) {
      return mc.field_1687.method_8320(pos).method_27852(net.minecraft.class_2246.field_9987);
   }

   // Reuse obsidian already within a 2-block horizontal radius of the target.
   private class_2338 findNearbyObsidian(class_1657 target) {
      class_2338 feet = target.method_24515();
      class_2338 best = null;
      double bestDistance = Double.MAX_VALUE;
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            if (x * x + z * z > 4) continue;
            class_2338 candidate = feet.method_10069(x, -1, z);
            if (isObsidian(candidate)) {
               double distance = x * x + z * z;
               if (distance < bestDistance) {
                  best = candidate;
                  bestDistance = distance;
               }
            }
         }
      }
      return best;
   }

   // Maximal zwei Obsidian-Bloecke im horizontalen 1-Block-Radius um den Spieler.
   private boolean hasRoomForObsidian(class_746 p) {
      class_2338 center = p.method_24515();
      int count = 0;
      for (int x = -1; x <= 1; x++) {
         for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
               if (x * x + z * z > 1) continue;
               if (isObsidian(center.method_10069(x, y, z)) && ++count >= 2) return false;
            }
         }
      }
      return true;
   }

   // Liefert eine freie Ausweichseite, wenn Obsidian direkt vor dem Spieler liegt.
   // -1 = links, 1 = rechts (relativ zum anvisierten Gegner), 0 = kein Weg.
   private int obsidianDetourSide(class_746 p, class_1657 target) {
      class_243 toward = new class_243(target.method_23317() - p.method_23317(), 0.0, target.method_23321() - p.method_23321());
      if (toward.method_1027() < 1.0E-5) return 0;
      toward = toward.method_1029();
      // Check both sides and prefer the side with the clearest short route
      // around the block, rather than stopping when the first side is tight.
      int bestSide = 0;
      double bestScore = -1.0;
      for (int side : new int[] {-1, 1}) {
         boolean clear = true;
         double score = 0.0;
         for (double forward : new double[] {0.15, 0.65, 1.15}) {
            double x = p.method_23317() + toward.field_1352 * forward - toward.field_1350 * side * 0.9;
            double z = p.method_23321() + toward.field_1350 * forward + toward.field_1352 * side * 0.9;
            class_2338 feet = class_2338.method_49637(x, p.method_23318(), z);
            class_2338 head = feet.method_10084();
            class_2338 floor = feet.method_10074();
            boolean open = mc.field_1687.method_8320(feet).method_26220(mc.field_1687, feet).method_1110()
               && mc.field_1687.method_8320(head).method_26220(mc.field_1687, head).method_1110()
               && !mc.field_1687.method_8320(floor).method_26220(mc.field_1687, floor).method_1110()
               && !this.isObsidian(feet) && !this.isObsidian(head) && !this.isObsidian(floor);
            if (!open) {
               clear = false;
               break;
            }
            score += 1.0;
         }
         if (clear && score > bestScore) {
            bestScore = score;
            bestSide = side;
         }
      }
      return bestSide;
   }

   private boolean obsidianAhead(class_746 p, class_1657 target) {
      class_243 toward = new class_243(target.method_23317() - p.method_23317(), 0.0, target.method_23321() - p.method_23321());
      if (toward.method_1027() < 1.0E-5) return false;
      toward = toward.method_1029();

      // Check several positions in front of the player, including floor,
      // feet and head height. Any obsidian in this corridor disables jumping.
      for (double distance = 0.45; distance <= 1.65; distance += 0.4) {
         for (double side : new double[] {-0.35, 0.0, 0.35}) {
            double x = p.method_23317() + toward.field_1352 * distance - toward.field_1350 * side;
            double z = p.method_23321() + toward.field_1350 * distance + toward.field_1352 * side;
            class_2338 feet = class_2338.method_49637(x, p.method_23318(), z);
            if (this.isObsidian(feet) || this.isObsidian(feet.method_10074()) || this.isObsidian(feet.method_10084())) {
               return true;
            }
         }
      }
      return false;
   }

   private boolean safeForward(class_746 p, class_1657 target) {
      class_243 toward = new class_243(target.method_23317() - p.method_23317(), 0.0, target.method_23321() - p.method_23321());
      if (toward.method_1027() < 1.0E-5) {
         return true;
      } else {
         toward = toward.method_1029();
         class_2338 feet = class_2338.method_49637(p.method_23317() + toward.field_1352 * 0.85, p.method_23318(), p.method_23321() + toward.field_1350 * 0.85);
         class_2338 head = feet.method_10084();
         class_2338 floor = feet.method_10074();
         boolean blocked = !mc.field_1687.method_8320(feet).method_26220(mc.field_1687, feet).method_1110()
            || !mc.field_1687.method_8320(head).method_26220(mc.field_1687, head).method_1110();
         boolean supported = !mc.field_1687.method_8320(floor).method_26220(mc.field_1687, floor).method_1110();
         return !blocked && supported;
      }
   }

   private void cancelWindchargeMace(boolean restoreSlot) {
      boolean wasActive = this.windchargeMacePhase != AutoPvp.WindchargeMacePhase.NONE;
      if (wasActive && mc.field_1690 != null) {
         mc.field_1690.field_1903.method_23481(this.wasJump);
      }

      // Restore only if the current slot is still one selected by this sequence.
      if (wasActive && restoreSlot && this.originalSlot >= 0 && mc.field_1724 != null
         && (InvUtil.selected() == this.windSlot || InvUtil.selected() == this.maceSlot)) {
         InvUtil.select(this.originalSlot);
      }

      this.windchargeMacePhase = AutoPvp.WindchargeMacePhase.NONE;
      this.windchargeMaceTarget = null;
      this.windchargeMaceTicks = 0;
      this.windchargeMaceRequested = false;
      this.originalSlot = this.windSlot = this.maceSlot = -1;
   }

   private boolean tickWindchargeMace(class_746 p, class_1657 target, double distance) {
      if (!this.useWindchargeMace.get()) {
         if (this.windchargeMacePhase != AutoPvp.WindchargeMacePhase.NONE) {
            this.cancelWindchargeMace(true);
         }

         return false;
      } else {
         if (this.windchargeMacePhase == AutoPvp.WindchargeMacePhase.NONE) {
            // Start the sequence only after the dedicated hotkey was pressed.
            if (!this.windchargeMaceRequested) {
               return false;
            }
            this.windchargeMaceRequested = false;
            // The key press is the explicit trigger. Do not require a narrow
            // distance/visibility/ceiling check here; MaceAssist handles the
            // actual hit after the Wind Charge has launched the player upward.
            if (target == null || !target.method_5805()) {
               return false;
            }

            this.windSlot = InvUtil.ensureHotbar(class_1802.field_49098);
            this.maceSlot = InvUtil.ensureHotbar(class_1802.field_49814);
            if (this.windSlot < 0 || this.maceSlot < 0) {
               return false;
            }

            this.originalSlot = InvUtil.selected();
            this.windchargeMaceTarget = target;
            this.windchargeMacePhase = AutoPvp.WindchargeMacePhase.JUMP;
            this.windchargeMaceTicks = 0;
         }

         if (this.windchargeMaceTarget == target && target.method_5805() && this.clearAbove(p, 3) && this.windchargeMaceTicks++ <= 45) {
            switch (this.windchargeMacePhase) {
               case JUMP:
                  mc.field_1690.field_1903.method_23481(true);
                  if (!p.method_24828()) {
                     mc.field_1690.field_1903.method_23481(this.wasJump);
                     this.windchargeMacePhase = AutoPvp.WindchargeMacePhase.AIM_AND_CHARGE;
                     this.windchargeMaceTicks = 0;
                  }

                  return true;
               case AIM_AND_CHARGE:
                  this.aimAt(target.method_23317(), p.method_23320() + 3.0, target.method_23321());
                  if (p.method_36455() <= -48.0F) {
                     InvUtil.select(this.windSlot);
                     mc.field_1761.method_2919(p, class_1268.field_5808);
                     p.method_6104(class_1268.field_5808);
                     this.windchargeMacePhase = AutoPvp.WindchargeMacePhase.RISING;
                     this.windchargeMaceTicks = 0;
                  }

                  return true;
               case RISING:
                  this.steerInAir(p, target);
                  this.aimAt(target.method_23317(), target.method_23323(0.55), target.method_23321());
                  if (p.method_18798().field_1351 > 0.12) {
                     // Wind Charge has launched the player. From here on,
                     // MaceAssist owns the fall, target tracking and hit timing.
                     // Do not run a second Mace attack here.
                     this.cancelWindchargeMace(true);
                     return false;
                  } else if (this.windchargeMaceTicks > 8) {
                     this.cancelWindchargeMace(true);
                     return false;
                  }

                  return true;
               case FALLING:
                  this.steerInAir(p, target);
                  InvUtil.select(this.maceSlot);
                  this.aimAt(target.method_23317(), target.method_23323(0.55), target.method_23321());
                  if (p.method_18798().field_1351 <= 0.0
                     && p.field_6017 >= 1.5
                     && p.method_5739(target) <= 3.5
                     && p.method_6057(target)
                     && p.method_7261(0.5F) >= 0.95F) {
                     mc.field_1761.method_2918(p, target);
                     p.method_6104(class_1268.field_5808);
                     this.cancelWindchargeMace(true);
                     return true;
                  }

                  if (p.method_24828()) {
                     this.cancelWindchargeMace(true);
                  }

                  return true;
               default:
                  return false;
            }
         } else {
            this.cancelWindchargeMace(true);
            return false;
         }
      }
   }

   private void steerInAir(class_746 p, class_1657 target) {
      double dx = target.method_23317() - p.method_23317();
      double dz = target.method_23321() - p.method_23321();
      double horizontal = Math.hypot(dx, dz);
      if (horizontal < 0.15 || horizontal > this.follow.get() + 4.0) return;

      class_243 velocity = p.method_18798();
      double desiredX = dx / horizontal * 0.42;
      double desiredZ = dz / horizontal * 0.42;
      double strength = velocity.field_1351 > 0.0 ? 0.08 : 0.12;
      double nextX = velocity.field_1352 + (desiredX - velocity.field_1352) * strength;
      double nextZ = velocity.field_1350 + (desiredZ - velocity.field_1350) * strength;

      // Nur horizontal korrigieren; die Windcharge-/Fallhoehe bleibt unveraendert.
      p.method_18800(nextX, velocity.field_1351, nextZ);
   }

   private class_243 predictLandingPoint(class_1657 target) {
      double x = target.method_23317(), y = target.method_23318(), z = target.method_23321();
      class_243 velocity = target.method_18798();
      double vx = velocity.field_1352, vy = velocity.field_1351, vz = velocity.field_1350;
      if (target.method_24828()) {
         for (int tick = 0; tick < 4; tick++) { x += vx; z += vz; vx *= 0.6; vz *= 0.6; }
         return new class_243(x, y, z);
      }
      for (int tick = 0; tick < 40; tick++) {
         x += vx; y += vy; z += vz;
         if (vy <= 0.0) {
            for (int down = 0; down < 24; down++) {
               class_2338 floor = class_2338.method_49637(x, Math.floor(y - 0.05) - down, z);
               class_2680 state = mc.field_1687.method_8320(floor);
               if (!state.method_26220(mc.field_1687, floor).method_1110()) {
                  double floorY = floor.method_10264() + 1.0;
                  if (y <= floorY + 0.85) return new class_243(x, floorY, z);
                  break;
               }
            }
         }
         vx *= 0.91; vz *= 0.91; vy = (vy - 0.08) * 0.98;
      }
      return new class_243(x, y, z);
   }

   private double distanceToLandingPoint(class_746 p, class_1657 target) {
      class_243 landing = this.predictLandingPoint(target);
      double dx = landing.field_1352 - p.method_23317(), dz = landing.field_1350 - p.method_23321();
      return Math.sqrt(dx * dx + dz * dz);
   }

   private boolean pearlToLandingPoint(class_746 p, class_243 landing) {
      if (!this.pearlChase.get() || this.pearlUseDelay > 0) return false;
      class_243 eye = p.method_33571();
      double dx = landing.field_1352 - eye.field_1352, dy = landing.field_1351 + 0.15 - eye.field_1351, dz = landing.field_1350 - eye.field_1350;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      if (horizontal < this.pearlDistance.get()) return false;
      int pearlSlot = InvUtil.ensureHotbar(class_1802.field_8634);
      if (pearlSlot < 0) return false;
      net.minecraft.class_1799 pearlStack = InvUtil.hotbarStack(pearlSlot);
      if (p.method_7357().method_7905(pearlStack, 0.0F) > 0.001F) return false;

      double speed = 1.5, gravity = 0.03;
      double a = gravity * horizontal * horizontal / (2.0 * speed * speed);
      double discriminant = horizontal * horizontal - 4.0 * a * (dy + a);
      double launchTan = discriminant >= 0.0 && a > 1.0E-6 ? (horizontal - Math.sqrt(discriminant)) / (2.0 * a) : dy / horizontal;
      float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan(launchTan)));

      int previousSlot = InvUtil.selected();
      InvUtil.select(pearlSlot);
      try {
         p.method_36456(yaw);
         p.method_36457(pitch);
         mc.field_1761.method_2919(p, class_1268.field_5808);
         p.method_6104(class_1268.field_5808);
      } finally {
         if (pearlSlot != previousSlot) InvUtil.select(previousSlot);
      }
      this.pearlUseDelay = 20;
      return true;
   }

   private boolean tickCrystalCombo(class_746 p, class_1657 target) {
      // AutoPvP owns the crystal sequence: it starts after its own melee hit
      // and waits until the target is airborne before placing obsidian.
      if (!this.useCrystalAura.get()) {
         this.resetCrystalCombo();
         return false;
      }
      if (this.crystalComboPhase == 0) return false;
      if (target == null || !target.method_5805() || target.method_5628() != this.crystalComboTargetId || this.crystalComboTicks++ > 200) {
         this.resetCrystalCombo();
         return false;
      }

      // Keep using the last obsidian until the target is at least 3 blocks away.
      if (this.crystalComboBase != null) {
         double bx = this.crystalComboBase.method_10263() + 0.5 - target.method_23317();
         double bz = this.crystalComboBase.method_10260() + 0.5 - target.method_23321();
         // Only allow a fresh obsidian block after the opponent has moved
         // at least 3 blocks away from the previous base.
         if (bx * bx + bz * bz >= 9.0) {
            this.crystalComboBase = null;
            this.crystalComboPhase = 1;
            this.crystalComboTicks = 0;
         }
      }

      class_1268 main = class_1268.field_5808;
      if (this.crystalComboPhase == 1) {
         // Follow the airborne opponent first. Do not cancel the combo just
         // because the target has moved outside block-placement reach.
         class_243 landing = this.predictLandingPoint(target);
         double chaseX = landing.field_1352 - p.method_23317();
         double chaseZ = landing.field_1350 - p.method_23321();
         double chaseDistance = Math.sqrt(chaseX * chaseX + chaseZ * chaseZ);

         if (target.method_24828() && chaseDistance <= 3.8) {
            this.crystalComboBase = null;
            return false;
         }
         if (chaseDistance > this.pearlDistance.get() && this.pearlToLandingPoint(p, landing)) {
            mc.field_1690.field_1894.method_23481(true);
            mc.field_1690.field_1867.method_23481(true);
            this.driving = true;
            return true;
         }
         if (chaseDistance > 3.8) {
            this.aimAt(landing.field_1352, landing.field_1351 + 0.6, landing.field_1350);
            mc.field_1690.field_1894.method_23481(true);
            mc.field_1690.field_1867.method_23481(true);
            mc.field_1690.field_1913.method_23481(false);
            mc.field_1690.field_1849.method_23481(false);
            this.driving = true;
            return true;
         }
         if (target.method_24828()) {
            this.crystalComboBase = null;
            return false;
         }
         if (chaseDistance > 3.8) {
            this.aimAt(target.method_23317(), target.method_23323(0.5), target.method_23321());
            mc.field_1690.field_1894.method_23481(true);
            mc.field_1690.field_1867.method_23481(true);
            mc.field_1690.field_1913.method_23481(false);
            mc.field_1690.field_1849.method_23481(false);
            this.driving = true;
            return true;
         }
         mc.field_1690.field_1894.method_23481(false);
         if (this.crystalComboBase == null) {
            if (this.lastCrystalObsidianBase != null && this.isObsidian(this.lastCrystalObsidianBase)) {
               double lastX = this.lastCrystalObsidianBase.method_10263() + 0.5 - target.method_23317();
               double lastZ = this.lastCrystalObsidianBase.method_10260() + 0.5 - target.method_23321();
               if (lastX * lastX + lastZ * lastZ < 9.0) {
                  this.crystalComboBase = this.lastCrystalObsidianBase;
               }
            }
            if (this.crystalComboBase == null) this.crystalComboBase = this.findNearbyObsidian(target);
            if (this.crystalComboBase == null) {
               // Find a supported obsidian position on the ground directly
               // below the opponent's current X/Z position. If the opponent is
               // high in the air, scan downward until a valid ground-level base
               // with two free crystal blocks above it is found.
               class_2338 targetFeet = target.method_24515();
               // Place the obsidian beside the opponent, never directly underneath.
               // Prefer a two-block offset, then try one block if that space is usable.
               int[][] sideOffsets = {
                  { 2, 0 }, { -2, 0 }, { 0, 2 }, { 0, -2 },
                  { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 },
                  { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 }
               };
               for (int drop = 1; drop <= 6 && this.crystalComboBase == null; drop++) {
                  for (int[] offset : sideOffsets) {
                     class_2338 candidate = targetFeet.method_10069(offset[0], -drop, offset[1]);
                     class_2338 support = candidate.method_10074();
                     class_2680 state = mc.field_1687.method_8320(candidate);
                     if (!state.method_45474()
                        || mc.field_1687.method_8320(support).method_26220(mc.field_1687, support).method_1110()
                        || !mc.field_1687.method_8320(candidate.method_10084()).method_26215()
                        || !mc.field_1687.method_8320(candidate.method_10084().method_10084()).method_26215()) continue;
                     this.crystalComboBase = candidate;
                     break;
                  }
               }
               if (this.crystalComboBase == null || !this.hasRoomForObsidian(p)
                  || p.method_33571().method_1022(class_243.method_24953(this.crystalComboBase)) > 4.5) {
                  // Keep chasing instead of abandoning the combo if the base
                  // is not yet within interaction reach.
                  mc.field_1690.field_1894.method_23481(true);
                  mc.field_1690.field_1867.method_23481(true);
                  this.driving = true;
                  return true;
               }
            }
         }
         class_2680 baseState = mc.field_1687.method_8320(this.crystalComboBase);
         if (!baseState.method_27852(net.minecraft.class_2246.field_9987)) {
            int obsidian = InvUtil.ensureHotbar(class_1802.field_8281);
            if (obsidian < 0 || !baseState.method_45474() || !this.hasRoomForObsidian(p)) {
               this.resetCrystalCombo();
               return false;
            }
            class_2338 support = this.crystalComboBase.method_10074();
            if (mc.field_1687.method_8320(support).method_26220(mc.field_1687, support).method_1110()) {
               this.resetCrystalCombo();
               return false;
            }
            InvUtil.select(obsidian);
            class_243 hit = class_243.method_24953(support).method_1031(0.5, 1.0, 0.5);
            mc.field_1761.method_2896(p, main, new class_3965(hit, class_2350.field_11036, support, false));
            p.method_6104(main);
            this.lastCrystalObsidianBase = this.crystalComboBase;
            // Wait for the server to confirm this single placement; don't send
            // another obsidian placement every tick while the block update is pending.
            this.crystalComboPhase = 6;
            this.crystalComboTicks = 0;
            return true;
         }
         this.crystalComboPhase = 2;
         this.crystalComboTicks = 0;
      }

      if (this.crystalComboPhase == 6) {
         if (this.crystalComboBase != null && this.isObsidian(this.crystalComboBase)) {
            this.crystalComboPhase = 2;
            this.crystalComboTicks = 0;
         } else {
            // Keep waiting for block confirmation instead of placing again.
            return true;
         }
      }

      if (this.crystalComboPhase == 3) {
         boolean crystalStillThere = false;
         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1511 crystal && crystal.method_5805()
               && new class_243(crystal.method_23317(), crystal.method_23318(), crystal.method_23321()).method_1022(new class_243(this.crystalComboBase.method_10263() + 0.5,
                  this.crystalComboBase.method_10264() + 1.0, this.crystalComboBase.method_10260() + 0.5)) < 1.5) {
               crystalStillThere = true;
               break;
            }
         }
         if (!crystalStillThere) {
            this.crystalComboPhase = 4;
            this.crystalComboTicks = 0;
         }
         return true;
      }
      if (this.crystalComboPhase == 2 || this.crystalComboPhase == 4) {
         boolean existing = false;
         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1511 crystal && crystal.method_5805()
               && new class_243(crystal.method_23317(), crystal.method_23318(), crystal.method_23321()).method_1022(new class_243(this.crystalComboBase.method_10263() + 0.5,
                  this.crystalComboBase.method_10264() + 1.0, this.crystalComboBase.method_10260() + 0.5)) < 1.5) {
               existing = true;
               mc.field_1761.method_2918(p, crystal);
               p.method_6104(main);
               this.crystalComboPhase++;
               this.crystalComboTicks = 0;
               return true;
            }
         }
         if (!existing) {
            int crystalSlot = InvUtil.ensureHotbar(class_1802.field_8301);
            if (crystalSlot < 0) {
               this.resetCrystalCombo();
               return false;
            }
            InvUtil.select(crystalSlot);
            class_243 hit = new class_243(this.crystalComboBase.method_10263() + 0.5,
               this.crystalComboBase.method_10264() + 1.0, this.crystalComboBase.method_10260() + 0.5);
            mc.field_1761.method_2896(p, main, new class_3965(hit, class_2350.field_11036, this.crystalComboBase, false));
            p.method_6104(main);
            return true;
         }
      }
      if (this.crystalComboPhase >= 5) {
         this.resetCrystalCombo();
         return false;
      }
      return true;
   }

   @Override
   public void onWorldLeave() {
      this.pearlUseDelay = 0;
      this.resetCritCycle();
      this.critJumpDelayTicks = 0;
      this.wasAirborne = false;
      this.driveByTimer = 0;
      this.resetCrystalCombo();
      this.lastCrystalObsidianBase = null;
      this.cancelWindchargeMace(true);
      this.releaseShieldAxe();
      this.release();
      this.disableOwnedAssistModules();
      this.driving = false;
      this.strafeTimer = 0;
   }

   @Override
   public void onTick() {
      class_746 p = mc.field_1724;
      this.syncAssistModules();
      if (p != null) this.tickAutoGap(p);
      if (this.gapEating) return;
      if (this.pearlUseDelay > 0) this.pearlUseDelay--;
      if (p != null && mc.field_1755 == null && mc.field_1761 != null && mc.field_1687 != null) {
         boolean maceKeyDown = mc.method_22683() != null
            && GLFW.glfwGetKey(mc.method_22683().method_4490(), this.maceWindchargeKey.get()) == GLFW.GLFW_PRESS;
         if (maceKeyDown && !this.windchargeMaceKeyDown) {
            this.windchargeMaceRequested = true;
         }
         this.windchargeMaceKeyDown = maceKeyDown;

         class_1657 target = CombatUtil.nearestPlayer(this.follow.get());
         if (target == null) {
            this.resetCritCycle();
            this.driveByTimer = 0;
            this.resetCrystalCombo();
            this.cancelWindchargeMace(true);
            this.releaseShieldAxe();
            this.release();
         } else {
            if (!this.driving) {
               this.wasForward = mc.field_1690.field_1894.method_1434();
               this.wasSprint = mc.field_1690.field_1867.method_1434();
               this.wasLeft = mc.field_1690.field_1913.method_1434();
               this.wasRight = mc.field_1690.field_1849.method_1434();
               this.wasJump = mc.field_1690.field_1903.method_1434();
            }

            this.aimAt(target.method_23317(), target.method_23323(0.5), target.method_23321());
            double distance = p.method_5739(target);
            if (this.tickCrystalCombo(p, target)) { this.driving = true; return; }
            if (this.tickWindchargeMace(p, target, distance)) {
               this.driving = true;
            } else if (!target.method_24828() && this.distanceToLandingPoint(p, target) > 3.8) {
               class_243 landing = this.predictLandingPoint(target);
               if (!this.pearlToLandingPoint(p, landing)) {
                  this.aimAt(landing.field_1352, landing.field_1351 + 0.6, landing.field_1350);
               }
               mc.field_1690.field_1894.method_23481(true);
               mc.field_1690.field_1867.method_23481(true);
               mc.field_1690.field_1913.method_23481(false);
               mc.field_1690.field_1849.method_23481(false);
               mc.field_1690.field_1903.method_23481(false);
               this.updateShieldAxe(target);
               this.driving = true;
            } else {
               // AutoPvP soll immer aktiv auf den Gegner zulaufen.
               // Die Obsidian-Prüfung gilt ausschließlich für CrystalAura:
               // ohne CrystalAura wird Obsidian niemals als Grund zum Stehenbleiben
               // oder Ausweichen verwendet.
               boolean obsidianInPath = this.useCrystalAura.get() && this.obsidianAhead(p, target);
               int obsidianSide = obsidianInPath ? this.obsidianDetourSide(p, target) : 0;
               boolean detouring = obsidianSide != 0;
               boolean driveByActive = this.driveBy.get() && !detouring
                  && distance <= this.reach.get() + 0.8 && distance > 0.35;
               boolean approach = distance > this.stop.get() || detouring;
               mc.field_1690.field_1894.method_23481(approach);
               // Keep sprint during approach/CrystalAura combos; crit mode below
               // releases it as soon as a sword critical hit is being prepared.
               boolean crystalSprint = this.useCrystalAura.get();
               boolean sprintToTarget = approach && distance > this.stop.get() + 0.5;
               mc.field_1690.field_1867.method_23481(crystalSprint || sprintToTarget);
               if (detouring) {
                  // Obsidian nicht ueberspringen: seitlich daran vorbeilaufen.
                  mc.field_1690.field_1913.method_23481(obsidianSide < 0);
                  mc.field_1690.field_1849.method_23481(obsidianSide > 0);
               } else if (driveByActive) {
                  // Alle 1-4 Ticks die Seite wechseln und gleichzeitig weiter auf das Ziel zulaufen.
                  if (this.driveByTimer-- <= 0) {
                     this.driveByDir = -this.driveByDir;
                     this.driveByTimer = Math.max(0, this.driveBySwitchTicks.getInt() - 1);
                  }
                  mc.field_1690.field_1913.method_23481(this.driveByDir > 0);
                  mc.field_1690.field_1849.method_23481(this.driveByDir < 0);
               } else if (this.strafe.get() && distance <= this.reach.get() + 1.5
                  && !(distance <= this.reach.get() + 0.4 && !this.isAimAligned(p, target))) {
                  if (this.strafeTimer-- <= 0) {
                     this.strafeDir = -this.strafeDir;
                     this.strafeTimer = 16 + (int)(distance * 3.0);
                  }

                  mc.field_1690.field_1913.method_23481(this.strafeDir > 0);
                  mc.field_1690.field_1849.method_23481(this.strafeDir < 0);
               } else {
                  mc.field_1690.field_1913.method_23481(false);
                  mc.field_1690.field_1849.method_23481(false);
               }

               boolean obstacle = p.field_5976 && !obsidianInPath;
               // Sword crits also work while CrystalAura is integrated; an active
               // crystal-combo phase returned above and owns its own movement.
               boolean critMode = this.swordCrits.get()
                  && this.dauerCrit.get()
                  && distance <= this.reach.get() + 0.8 && this.clearAbove(p, 2) && !obsidianInPath;
               if (critMode) {
                  mc.field_1690.field_1867.method_23481(false);
                  if (this.critTargetId != target.method_5628()) {
                     this.resetCritCycle();
                     this.critTargetId = target.method_5628();
                     this.critOrbitDir = target.method_5628() % 2 == 0 ? 1 : -1;
                  }

                  // During continuous sword crits, circle the opponent instead of
                  // standing still. Strafing is done while the view stays locked
                  // smoothly on the target, producing a stable orbit.
                  mc.field_1690.field_1913.method_23481(this.critOrbitDir > 0);
                  mc.field_1690.field_1849.method_23481(this.critOrbitDir < 0);
                  mc.field_1690.field_1894.method_23481(distance > this.stop.get() + 0.35);

                  if (p.method_24828()) {
                     // Dauer-Crit: sobald der Spieler den Boden berührt,
                     // wird ohne zusätzlichen Warte-Tick wieder gesprungen.
                     // Der Crit-Sprung wird erst ausgelöst, wenn der Angriff
                     // wieder bereit ist, damit jeder Sprung für einen Crit genutzt wird.
                     this.critJumpDelayTicks = 0;
                     this.wasAirborne = false;
                     mc.field_1690.field_1903.method_23481(true);
                  } else {
                     this.wasAirborne = true;
                     mc.field_1690.field_1903.method_23481(false);
                  }
               } else {
                  this.resetCritCycle();
                  // Outside sword-crit range, only jump for a clear obstacle.
                  mc.field_1690.field_1903.method_23481(!this.useCrystalAura.get() && !obsidianInPath
                     && this.jump.get() && obstacle && p.method_24828() && this.clearAbove(p, 2));
               }
               this.driving = true;
               this.updateShieldAxe(target);
               // Do not swing while the camera is still rotating past the target.
               // This prevents orbiting/turning around a player without landing a hit.
               boolean fallingForCrit = !p.method_24828() && p.field_6017 > 0.08F
                  && p.method_18798().field_1351 < 0.0;
               // Keep attacking whenever the target is in reach and visible.
               // Smooth rotation is still applied above, but a strict angle check
               // here could permanently suppress the next hit after knockback.
               if (this.attack.get() && distance <= this.reach.get()
                  && p.method_6057(target)
                  && p.method_7261(0.5F) >= 0.90F
                  && (!critMode || fallingForCrit)) {
                  int weaponSlot = this.shieldAxeSlot >= 0
                     ? this.shieldAxeSlot
                     : InvUtil.findBestSword();
                  if (weaponSlot >= 0) {
                     if (this.shieldAxeSlot < 0) InvUtil.select(weaponSlot);

                     if (this.useCrystalAura.get() && !critMode) {
                        // Sprint-hit combos keep sprint; sword crits deliberately release it.
                        mc.field_1690.field_1867.method_23481(true);
                        mc.field_1690.field_1894.method_23481(true);
                     }
                     mc.field_1761.method_2918(p, target);
                     p.method_6104(class_1268.field_5808);
                     if (this.useCrystalAura.get()
                        && InvUtil.findInventory(class_1802.field_8281) >= 0
                        && InvUtil.findInventory(class_1802.field_8301) >= 0) {
                        this.crystalComboPhase = 1;
                        this.crystalComboTicks = 0;
                        this.crystalComboTargetId = target.method_5628();
                        this.crystalComboBase = null;
                     }
                  }
               }
            }
         }
      } else {
         this.cancelWindchargeMace(true);
         this.releaseShieldAxe();
         this.release();
      }
   }

   private static enum WindchargeMacePhase {
      NONE,
      JUMP,
      AIM_AND_CHARGE,
      RISING,
      FALLING;
   }
}
