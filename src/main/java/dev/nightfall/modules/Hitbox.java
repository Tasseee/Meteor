package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Projection;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_332;
import net.minecraft.class_746;

public class Hitbox extends Module {
   private final NumberSetting expansion = this.add(new NumberSetting("Hitbox-Erweiterung", 0.0, 0.0, 2.0, 0.05));
   private final NumberSetting range = this.add(new NumberSetting("Reichweite", 3.0, 1.0, 6.0, 0.1));
   private final BoolSetting players = this.add(new BoolSetting("Spieler", true));
   private final BoolSetting mobs = this.add(new BoolSetting("Mobs", true));
   private final ModeSetting visual = this.add(new ModeSetting("Visuelle Hitbox", "3D", "3D", "2D", "Aus"));
   private final ColorSetting visualColor = this.add(new ColorSetting("Hitbox-Farbe", 0xFF3DFF));

   public Hitbox() {
      super("Hitbox", "Erweitert die clientseitige Ziel-Hitbox und zeigt die vergroesserte Hitbox sichtbar an.", Category.COMBAT);
   }

   public double getExpansion() {
      return this.isEnabled() ? this.expansion.get() : 0.0;
   }

   public double getRange() {
      return this.range.get();
   }

   public boolean allows(class_1297 entity) {
      return entity instanceof class_746 ? this.players.get() : this.mobs.get();
   }

   public class_238 expandedBox(class_1297 entity) {
      return entity.method_5829().method_1014(this.getExpansion());
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (!this.isEnabled() || this.visual.is("Aus") || this.getExpansion() <= 0.0
         || mc.field_1724 == null || mc.field_1687 == null || !Projection.valid()) {
         return;
      }

      double cameraX = Projection.eyeX();
      double cameraY = Projection.eyeY();
      double cameraZ = Projection.eyeZ();
      double maxDistanceSq = this.range.get() * this.range.get();
      float tickDelta = Projection.tickDelta();
      int color = 0xFF000000 | this.visualColor.rgb();

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity == mc.field_1724 || !entity.method_5805() || !this.allows(entity)) continue;

         double x = entity.field_6038 + (entity.method_23317() - entity.field_6038) * tickDelta;
         double y = entity.field_5971 + (entity.method_23318() - entity.field_5971) * tickDelta;
         double z = entity.field_5989 + (entity.method_23321() - entity.field_5989) * tickDelta;
         double dx = x - cameraX, dy = y - cameraY, dz = z - cameraZ;
         if (dx * dx + dy * dy + dz * dz > maxDistanceSq) continue;

         class_238 original = entity.method_5829();
         double ox = x - entity.method_23317();
         double oy = y - entity.method_23318();
         double oz = z - entity.method_23321();
         class_238 interpolated = new class_238(
            original.field_1323 + ox, original.field_1322 + oy, original.field_1321 + oz,
            original.field_1320 + ox, original.field_1325 + oy, original.field_1324 + oz
         ).method_1014(this.getExpansion());

         Draw.box(ctx, interpolated, color, 2, this.visual.is("3D"), true);
      }
   }
}
