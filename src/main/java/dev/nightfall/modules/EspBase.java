package dev.nightfall.modules;

import org.joml.Matrix3x2fStack;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.ModuleManager;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.util.Draw;
import dev.nightfall.util.Esp2DRenderer;
import dev.nightfall.util.Projection;
import dev.nightfall.util.Theme;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_332;

public abstract class EspBase extends Module {
   public static int drawn;
   private static final double[] TRACER_SCREEN = new double[2];
   protected final NumberSetting range;
   protected final NumberSetting maxObjects = this.add(new NumberSetting("Max Objekte", 512.0, 4.0, 512.0, 4.0));
   protected final NumberSetting thickness = this.add(new NumberSetting("Linienstaerke", 4.0, 1.0, 4.0, 1.0));
   protected final NumberSetting opacity = this.add(new NumberSetting("Transparenz", 1.0, 0.2, 1.0, 0.05));
   protected final BoolSetting smoothing = this.add(new BoolSetting("Linien-Antialiasing", true));
   protected final BoolSetting distanceFade = this.add(new BoolSetting("Distanz-Fade", false));
   protected final NumberSetting fadeStart = this.add(new NumberSetting("Fade ab (Anteil)", 0.9, 0.1, 0.9, 0.05));
   protected final ModeSetting style = this.add(new ModeSetting("Box", "3D", "3D", "2D", "Aus"));
   protected final BoolSetting tracers = this.add(new BoolSetting("Tracer", false));
   protected final ModeSetting origin = this.add(new ModeSetting("Tracer-Start", "Mitte", "Mitte", "Unten"));
   protected final BoolSetting names = this.add(new BoolSetting("Name", true));
   protected final BoolSetting distance = this.add(new BoolSetting("Distanz", true));
   protected final ColorSetting color;
   private final double[] pt = new double[2];

   protected EspBase(String name, String desc, int defRange, int maxRange, int rgb) {
      this(name, desc, defRange, maxRange, rgb, 4);
   }

   protected EspBase(String name, String desc, int defRange, int maxRange, int rgb, int defaultThickness) {
      super(name, desc, Category.VISUALS);
      this.range = this.add(new NumberSetting("Reichweite", defRange, 8.0, maxRange, 8.0));
      this.thickness.set(defaultThickness);
      this.color = this.add(new ColorSetting("Farbe", rgb));
   }

   protected int argb(int rgb) {
      return this.argb(rgb, 1.0);
   }

   private int argb(int rgb, double fade) {
      int alpha = (int)Math.max(0L, Math.min(255L, Math.round(this.opacity.get() * 255.0 * fade)));
      return Theme.withAlpha(rgb, alpha);
   }

   /** Optional translucent fill rendered inside the projected ESP bounds. */
   protected int innerFillColor() { return 0; }

   protected int effectiveThickness() {
      return this.thickness.getInt();
   }

   protected boolean capReached() {
      return drawn >= 2048;
   }


   /**
    * Draws a tracer that follows world height: targets above the camera always
    * point to the top edge, targets below it to the bottom edge.
    */
   public static void drawHeightAwareTracer(class_332 ctx, double x, double y, double z,
         int color, int lineWidth, boolean antialias, float startY) {
      if (!Projection.valid()) return;
      double heightDelta = y - Projection.eyeY();
      double[] screen = TRACER_SCREEN;
      boolean projected = Projection.project(x, y, z, screen);
      boolean onScreen = projected
         && screen[0] >= 0.0 && screen[0] <= Projection.width()
         && screen[1] >= 0.0 && screen[1] <= Projection.height();

      // As soon as the target is inside the visible screen area, connect the
      // tracer directly to its actual projected position again.
      if (onScreen) {
         Draw.line(ctx, Projection.width() / 2.0F, startY, (float)screen[0], (float)screen[1],
            color, lineWidth, antialias);
         return;
      }

      // Outside the screen, keep an edge direction marker. Use the projected
      // edge X coordinate where possible, while preserving the height-aware
      // top/bottom behavior for targets above or below the camera.
      boolean edgeProjected = Projection.projectToEdge(x, y, z, screen);
      if (!edgeProjected && !projected) return;
      float endX = edgeProjected ? (float)screen[0] : Projection.width() / 2.0F;
      float endY;
      if (heightDelta > 0.25) {
         endY = 6.0F;
      } else if (heightDelta < -0.25) {
         endY = Projection.height() - 6.0F;
      } else if (edgeProjected) {
         endY = (float)screen[1];
      } else {
         return;
      }
      endX = Math.max(6.0F, Math.min(Projection.width() - 6.0F, endX));
      Draw.line(ctx, Projection.width() / 2.0F, startY, endX, endY, color, lineWidth, antialias);
   }

   protected void drawTarget(class_332 ctx, class_238 box, String label, int rgb) {
      this.drawTarget(ctx, box, label, rgb, 0.0, 0.0, 0.0);
   }

   protected void drawTarget(class_332 ctx, class_238 box, String label, int rgb, double offsetX, double offsetY, double offsetZ) {
      if (Projection.valid()) {
         BaseFinder baseFinder = ModuleManager.get(BaseFinder.class);
         if (baseFinder == null
            || !baseFinder.isFakeChunk(
               (int)Math.floor((box.field_1323 + box.field_1320) / 2.0 + offsetX) >> 4,
               (int)Math.floor((box.field_1321 + box.field_1324) / 2.0 + offsetZ) >> 4
            )) {
            double cx = (box.field_1323 + box.field_1320) / 2.0 + offsetX;
            double cy = (box.field_1322 + box.field_1325) / 2.0 + offsetY;
            double cz = (box.field_1321 + box.field_1324) / 2.0 + offsetZ;
            double fade = 1.0;
            if (this.distanceFade.get() && mc.field_1724 != null && this.range.get() > 0.0) {
               double dx = cx - Projection.eyeX();
               double dy = cy - Projection.eyeY();
               double dz = cz - Projection.eyeZ();
               double distanceToTarget = Math.sqrt(dx * dx + dy * dy + dz * dz);
               double start = this.fadeStart.get();
               double progress = (distanceToTarget / this.range.get() - start) / Math.max(0.01, 1.0 - start);
               fade = Math.max(0.0, Math.min(1.0, 1.0 - progress));
            }

            int col = this.argb(rgb, fade);
            boolean shown = false;
            if (!this.style.is("Aus") && fade > 0.005) {
               class_238 renderBox = offsetX == 0.0 && offsetY == 0.0 && offsetZ == 0.0
                  ? box
                  : new class_238(
                     box.field_1323 + offsetX, box.field_1322 + offsetY, box.field_1321 + offsetZ,
                     box.field_1320 + offsetX, box.field_1325 + offsetY, box.field_1324 + offsetZ
                  );
               int inner = this.innerFillColor();
               if (inner != 0) Draw.fillProjectedBounds(ctx, renderBox, inner);
               if (this.style.is("2D")) {
                  // Match the rounded, filled and softly glowing EntityESP 2D look.
                  shown = Esp2DRenderer.draw(ctx, renderBox, col, this.effectiveThickness(), 35, true);
               } else if (this.style.is("3D")) {
                  shown = Draw.box(ctx, renderBox, col, this.effectiveThickness(), true, this.smoothing.get());
               }
            }

            boolean centerOk = Projection.project(cx, cy, cz, this.pt);
            if (shown && label != null && !label.isEmpty()) {
               this.drawCleanLabel(ctx, label, Draw.topX, Draw.topY - 11.0F);
            } else if (!shown && centerOk && label != null && !label.isEmpty()) {
               this.drawCleanLabel(ctx, label, (float)this.pt[0], (float)this.pt[1] - 5.0F);
            }

            if (this.tracers.get()) {
               float sy = this.origin.is("Mitte") ? Projection.height() / 2.0F : Projection.height();
               drawHeightAwareTracer(ctx, cx, cy, cz, col, this.effectiveThickness(), this.smoothing.get(), sy);
               shown = true;
            }

            if (shown) {
               drawn++;
            }
         }
      }
   }

   protected void drawCleanLabel(class_332 ctx, String label, float centerX, float topY) {
      this.drawCleanLabel(ctx, label, centerX, topY, 1.0F);
   }

   protected void drawCleanLabel(class_332 ctx, String label, float centerX, float topY, float scale) {
      String styledLabel = "§f§l" + label;
      int w = mc.field_1772.method_1727(styledLabel);
      int x = Math.round(centerX - w / 2.0F);
      int y = Math.round(topY);
      if (Math.abs(scale - 1.0F) < 0.001F) {
         ctx.method_51433(mc.field_1772, styledLabel, x, y, 0xFFFFFFFF, true);
         return;
      }
      Matrix3x2fStack matrices = ctx.method_51448();
      matrices.pushMatrix();
      try {
         matrices.translate(centerX, topY);
         matrices.scale(scale, scale);
         ctx.method_51433(mc.field_1772, styledLabel, -w / 2, 0, 0xFFFFFFFF, true);
      } finally {
         matrices.popMatrix();
      }
   }

   protected void drawLabelOnly(class_332 ctx, class_238 box, String label) {
      if (label == null || label.isEmpty() || !Projection.valid()) {
         return;
      }
      double cx = (box.field_1323 + box.field_1320) * 0.5;
      double cy = (box.field_1322 + box.field_1325) * 0.5;
      double cz = (box.field_1321 + box.field_1324) * 0.5;
      if (Projection.project(cx, cy, cz, this.pt)) {
         this.drawCleanLabel(ctx, label, (float)this.pt[0], (float)this.pt[1] - 5.0F);
      }
   }

   protected String label(String name, double dist) {
      StringBuilder sb = new StringBuilder();
      if (this.names.get() && name != null) {
         sb.append(name);
      }

      if (this.distance.get()) {
         if (sb.length() > 0) {
            sb.append(' ');
         }

         sb.append((int)dist).append('m');
      }

      return sb.toString();
   }
}
