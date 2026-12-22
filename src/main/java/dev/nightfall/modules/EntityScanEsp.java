package dev.nightfall.modules;

import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.util.Projection;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_3966;
import net.minecraft.class_1309;
import net.minecraft.class_1684;
import net.minecraft.class_238;
import net.minecraft.class_332;

public abstract class EntityScanEsp extends EspBase {
   protected final BoolSetting health = this.add(new BoolSetting("Health", true));
   protected final BoolSetting visibleOnly = this.add(new BoolSetting("Nur sichtbare", false));
   private final List<RenderTarget> buf = new ArrayList<>();
   private static final Comparator<RenderTarget> BY_DIST = Comparator.comparingDouble(RenderTarget::distanceSquared);

   protected EntityScanEsp(String n, String d, int r, int mr, int rgb) {
      this(n, d, r, mr, rgb, 4);
   }

   protected EntityScanEsp(String n, String d, int r, int mr, int rgb, int defaultThickness) {
      super(n, d, r, mr, rgb, defaultThickness);
   }

   protected abstract boolean accept(class_1297 var1);

   protected int colorForEntity(class_1297 entity) {
      return this.color.rgb();
   }

   protected String nameOf(class_1297 e) {
      return e.method_5477().getString();
   }

   public void renderWorld(WorldRenderContext context) {
      // Do not submit custom world vertices here. The line pipeline used by this
      // Minecraft version requires additional vertex attributes (Normal and
      // LineWidth); omitting them crashes during buffer flush, especially with
      // ImmediatelyFast. Entity ESP is rendered through the HUD projection below.
   }

   @Override
   public void renderHud(class_332 ctx) {
      if (mc.field_1687 != null && mc.field_1724 != null && Projection.valid()) {
         double cameraX = Projection.eyeX();
         double cameraY = Projection.eyeY();
         double cameraZ = Projection.eyeZ();
         double rangeSquared = this.range.get() * this.range.get();
         float tickDelta = Projection.tickDelta();
         this.buf.clear();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity == mc.field_1724 || !this.accept(entity)) {
               continue;
            }

            // Interpolate directly from the render-frame positions. Never keep or reuse
            // screen coordinates from an earlier frame; world positions are projected anew
            // against the current camera every frame.
            double currentX = entity.method_23317();
            double currentY = entity.method_23318();
            double currentZ = entity.method_23321();
            double interpolatedX = entity.field_6038 + (currentX - entity.field_6038) * tickDelta;
            double interpolatedY = entity.field_5971 + (currentY - entity.field_5971) * tickDelta;
            double interpolatedZ = entity.field_5989 + (currentZ - entity.field_5989) * tickDelta;

            // Keep the hitbox in exactly the same interpolated world position as the ESP
            // center. This prevents boxes/lines from being calculated from different frames.
            class_238 currentBox = entity.method_5829();
            double dx = interpolatedX - currentX;
            double dy = interpolatedY - currentY;
            double dz = interpolatedZ - currentZ;
            class_238 interpolatedBox = new class_238(
               currentBox.field_1323 + dx,
               currentBox.field_1322 + dy,
               currentBox.field_1321 + dz,
               currentBox.field_1320 + dx,
               currentBox.field_1325 + dy,
               currentBox.field_1324 + dz
            );

            double rx = interpolatedX - cameraX;
            double ry = interpolatedY - cameraY;
            double rz = interpolatedZ - cameraZ;
            double distanceSquared = rx * rx + ry * ry + rz * rz;
            if (distanceSquared > rangeSquared) {
               continue;
            }

            if (this.visibleOnly.get() && !Projection.canSeeFromCamera(mc, entity, interpolatedBox)) {
               continue;
            }

            this.buf.add(new RenderTarget(entity, interpolatedBox, distanceSquared));
         }

         if (this.buf.size() > this.maxObjects.getInt()) {
            this.buf.sort(BY_DIST);
         }

         class_1297 aimedEntity = mc.field_1765 instanceof class_3966 entityHit
            ? entityHit.method_17782() : null;
         int count = Math.min(this.buf.size(), this.maxObjects.getInt());
         for (int i = 0; i < count && !this.capReached(); i++) {
            RenderTarget target = this.buf.get(i);
            class_1297 entity = target.entity();
            // Restore the normal entity name + distance label. Ender pearls additionally
            // identify the player who threw them. The shared label() method respects the
            // Name and Distanz settings for every entity type.
            String entityName = this.nameOf(entity);
            if (entity instanceof class_1684 pearl) {
               class_1297 owner = pearl.method_24921();
               String ownerName = owner == null ? "Unbekannt" : this.nameOf(owner);
               entityName = "Ender Pearl · " + ownerName;
            }
            String entityLabel = this.label(entityName, Math.sqrt(target.distanceSquared()));
            this.drawTarget(ctx, target.box(), entityLabel, this.colorForEntity(entity));
            if (entity == aimedEntity) this.drawEntityInfo(ctx, entity, target.distanceSquared());
         }
      }
   }

   private void drawEntityInfo(class_332 ctx, class_1297 entity, double distanceSquared) {
      List<String> lines = new ArrayList<>();
      lines.add("Entity-Info");
      lines.add(this.nameOf(entity));
      lines.add("Typ: " + entity.method_5864().toString());
      if (entity instanceof class_1309 living) {
         lines.add("Leben: " + Math.round(living.method_6032()) + " / " + Math.round(living.method_6063()));
      }
      lines.add("Entfernung: " + String.format(java.util.Locale.ROOT, "%.1f", Math.sqrt(distanceSquared)) + " m");
      lines.add("Position: " + (int)Math.floor(entity.method_23317()) + " "
         + (int)Math.floor(entity.method_23318()) + " " + (int)Math.floor(entity.method_23321()));

      int width = 0;
      for (String line : lines) width = Math.max(width, mc.field_1772.method_1727(line));
      int panelWidth = width + 18;
      int panelHeight = lines.size() * 12 + 12;
      int x = Math.min(Projection.width() - panelWidth - 4, Projection.width() / 2 + 14);
      int y = Math.min(Projection.height() - panelHeight - 4, Projection.height() / 2 + 14);
      x = Math.max(4, x);
      y = Math.max(4, y);
      ctx.method_25294(x, y, x + panelWidth, y + panelHeight, 0xE6101018);
      ctx.method_25294(x, y, x + 2, y + panelHeight, this.colorForEntity(entity));
      for (int i = 0; i < lines.size(); i++) {
         int color = i == 0 ? 0xFFFFFFFF : 0xFFD0D0DA;
         ctx.method_51433(mc.field_1772, lines.get(i), x + 8, y + 6 + i * 12, color, true);
      }
   }

   private record RenderTarget(class_1297 entity, class_238 box, double distanceSquared) {
   }
}
