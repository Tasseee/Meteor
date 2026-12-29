package dev.nightfall.gui;

import dev.nightfall.config.Config;
import dev.nightfall.module.HudModule;
import dev.nightfall.module.ModuleManager;
import dev.nightfall.util.Theme;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends class_437 {
   private final List<HudModule> elements = ModuleManager.hudElements();
   private boolean prevL;
   private boolean prevR;
   private boolean prevM;
   private boolean prevR2;
   private boolean prevG;
   private boolean prevKey;
   private HudModule dragging;
   private int dragDx;
   private int dragDy;
   private HudModule hovered;
   private HudModule selected;
   private int sidebarScroll;

   public HudEditorScreen() {
      super(class_2561.method_43470("HUD Editor"));
      long h = class_310.method_1551().method_22683().method_4490();
      this.prevL = GLFW.glfwGetMouseButton(h, 0) == 1;
      this.prevR = GLFW.glfwGetMouseButton(h, 1) == 1;
      this.prevM = GLFW.glfwGetMouseButton(h, 2) == 1;
      this.prevR2 = GLFW.glfwGetKey(h, 82) == 1;
      this.prevG = GLFW.glfwGetKey(h, 71) == 1;
      this.prevKey = GLFW.glfwGetKey(h, Config.hudKey) == 1;
      this.selected = this.elements.isEmpty() ? null : this.elements.get(0);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25432() {
      Config.save();
   }

   private static boolean hit(HudModule e, int mx, int my, int sw, int sh) {
      int[] p = e.pos(sw, sh);
      return mx >= p[0] && mx < p[0] + Math.max(8, e.width()) && my >= p[1] && my < p[1] + Math.max(8, e.height());
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
      int sidebarW = 178;
      int sidebarX = Math.max(12, this.field_22789 - sidebarW - 12);
      int sidebarY = 62;
      int sidebarH = Math.max(140, Math.min(this.field_22790 - 82, 46 + this.elements.size() * 22 + 58));
      int listTop = sidebarY + 30;
      int detailTop = sidebarY + sidebarH - 62;
      int listBottom = detailTop - 6;
      if (mouseX >= sidebarX && mouseX < sidebarX + sidebarW && mouseY >= listTop && mouseY < listBottom) {
         int viewport = Math.max(1, listBottom - listTop);
         int maxScroll = Math.max(0, this.elements.size() * 22 - viewport);
         this.sidebarScroll = Math.max(0, Math.min(maxScroll, this.sidebarScroll - (int)Math.round(vertical * 22.0)));
         return true;
      }

      if (this.hovered != null && this.hovered.isScalable() && !this.hovered.isLocked()) {
         int[] st = this.hovered.ensureState(this.field_22789, this.field_22790);
         st[2] = Math.max(50, Math.min(300, st[2] + (vertical > 0.0 ? 10 : -10)));
         Config.save();
         return true;
      }
      return false;
   }

   public void method_25394(class_332 ctx, int mx, int my, float delta) {
      class_310 mc = class_310.method_1551();
      long h = mc.method_22683().method_4490();
      boolean l = GLFW.glfwGetMouseButton(h, 0) == 1;
      boolean r = GLFW.glfwGetMouseButton(h, 1) == 1;
      boolean md = GLFW.glfwGetMouseButton(h, 2) == 1;
      boolean rk = GLFW.glfwGetKey(h, 82) == 1;
      boolean gk = GLFW.glfwGetKey(h, 71) == 1;
      boolean hk = GLFW.glfwGetKey(h, Config.hudKey) == 1;
      boolean clickL = l && !this.prevL;
      boolean clickR = r && !this.prevR;
      boolean clickM = md && !this.prevM;
      boolean keyR = rk && !this.prevR2;
      boolean keyG = gk && !this.prevG;
      boolean keyH = hk && !this.prevKey;
      this.prevL = l;
      this.prevR = r;
      this.prevM = md;
      this.prevR2 = rk;
      this.prevG = gk;
      this.prevKey = hk;
      if (keyH) {
         this.method_25419();
      } else {
         if (keyG) {
            Config.snapGrid = !Config.snapGrid;
            Config.save();
         }

         ctx.method_25294(0, 0, this.field_22789, this.field_22790, Theme.BG_DIM);
         ctx.method_25294(0, 0, this.field_22789, 3, Theme.ACCENT);
         ctx.method_25294(0, this.field_22790 - 3, this.field_22789, this.field_22790, Theme.ACCENT_DIM);
         ctx.method_25294(12, 10, 238, 43, Theme.PANEL);
         ctx.method_25294(12, 10, 15, 43, Theme.ACCENT);
         ctx.method_51433(mc.field_1772, "NIGHTFALL  /  HUD STUDIO", 23, 17, Theme.TEXT, true);
         ctx.method_51433(mc.field_1772, "LAYOUT EDITOR", 23, 29, Theme.TEXT_DIM, false);
         ctx.method_25294(0, 0, this.field_22789, 3, Theme.ACCENT);
         ctx.method_25294(0, this.field_22790 - 3, this.field_22789, this.field_22790, Theme.ACCENT_DIM);
         ctx.method_25294(12, 10, 238, 43, Theme.PANEL);
         ctx.method_25294(12, 10, 15, 43, Theme.ACCENT);
         ctx.method_25294(0, 0, this.field_22789, 2, Theme.withAlpha(Theme.ACCENT, 110));
         if (Config.snapGrid) {
            int g = Math.max(2, Config.gridSize * 4);

            for (int x = 0; x < this.field_22789; x += g) {
               ctx.method_25294(x, 0, x + 1, this.field_22790, 352321535);
            }

            for (int y = 0; y < this.field_22790; y += g) {
               ctx.method_25294(0, y, this.field_22789, y + 1, 352321535);
            }
         }

         ctx.method_25294(this.field_22789 / 2, 0, this.field_22789 / 2 + 1, this.field_22790, 587202559);
         ctx.method_25294(0, this.field_22790 / 2, this.field_22789, this.field_22790 / 2 + 1, 587202559);
         int sidebarW = 178;
         int sidebarX = Math.max(12, this.field_22789 - sidebarW - 12);
         int sidebarY = 62;
         int sidebarRowH = 22;
         int sidebarH = Math.max(140, Math.min(this.field_22790 - 82, 46 + this.elements.size() * sidebarRowH + 58));
         int listTop = sidebarY + 30;
         int detailTop = sidebarY + sidebarH - 62;
         int listBottom = detailTop - 6;
         int listViewport = Math.max(1, listBottom - listTop);
         int maxSidebarScroll = Math.max(0, this.elements.size() * sidebarRowH - listViewport);
         this.sidebarScroll = Math.max(0, Math.min(maxSidebarScroll, this.sidebarScroll));
         boolean overSidebar = mx >= sidebarX && mx < sidebarX + sidebarW && my >= sidebarY && my < sidebarY + sidebarH;
         this.hovered = null;

         if (!overSidebar) {
            for (HudModule e : this.elements) {
               if ((e.isEnabled() || e.width() > 0) && hit(e, mx, my, this.field_22789, this.field_22790)) {
                  this.hovered = e;
               }
            }
         }

         if (overSidebar && my >= listTop && my < listBottom
            && mx >= sidebarX + 7 && mx < sidebarX + sidebarW - 7) {
            int selectedIndex = (my - listTop + this.sidebarScroll) / sidebarRowH;
            if (selectedIndex >= 0 && selectedIndex < this.elements.size()) {
               HudModule element = this.elements.get(selectedIndex);
               if (clickL) {
                  this.selected = element;
               }
               if (clickR) {
                  element.toggle();
                  Config.save();
               }
               if (clickM) {
                  int[] state = element.ensureState(this.field_22789, this.field_22790);
                  state[3] = state[3] == 1 ? 0 : 1;
                  Config.save();
               }
            }
         }

         if (!l && this.dragging != null) {
            this.dragging = null;
            Config.save();
         }

         if (clickL && this.hovered != null && !this.hovered.isLocked()) {
            this.selected = this.hovered;
            int[] p = this.hovered.pos(this.field_22789, this.field_22790);
            this.hovered.ensureState(this.field_22789, this.field_22790);
            this.dragging = this.hovered;
            this.dragDx = mx - p[0];
            this.dragDy = my - p[1];
         }

         if (this.dragging != null) {
            int[] st = this.dragging.ensureState(this.field_22789, this.field_22790);
            int nx = mx - this.dragDx;
            int ny = my - this.dragDy;
            if (Config.snapGrid) {
               int g = Math.max(1, Config.gridSize);
               nx = Math.round((float)nx / g) * g;
               ny = Math.round((float)ny / g) * g;
            }

            st[0] = Math.max(0, Math.min(this.field_22789 - 8, nx));
            st[1] = Math.max(0, Math.min(this.field_22790 - 8, ny));
         }

         if (clickR && this.hovered != null) {
            this.hovered.toggle();
            Config.save();
         }

         if (clickM && this.hovered != null) {
            int[] st = this.hovered.ensureState(this.field_22789, this.field_22790);
            st[3] = st[3] == 1 ? 0 : 1;
            Config.save();
         }

         if (keyR) {
            boolean shift = GLFW.glfwGetKey(h, 340) == 1 || GLFW.glfwGetKey(h, 344) == 1;
            if (shift) {
               for (HudModule ex : this.elements) {
                  ex.resetState();
               }
            } else {
               HudModule target = this.hovered != null ? this.hovered : this.selected;
               if (target != null) {
                  target.resetState();
               } else {
                  for (HudModule ex : this.elements) {
                     ex.resetState();
                  }
               }
            }
            this.sidebarScroll = 0;
            Config.save();
         }

         for (HudModule ex : this.elements) {
            int[] p = ex.pos(this.field_22789, this.field_22790);
            int ew = Math.max(24, ex.width());
            int eh = Math.max(10, ex.height());
            if (ex.isEnabled()) {
               ex.drawForEditor(ctx);
            }

            int baseCol = ex.isEnabled() ? -1996488705 : 1157627903;
            int col = ex == this.hovered || ex == this.selected ? Theme.ACCENT : baseCol;
            ctx.method_25294(p[0] - 1, p[1] - 1, p[0] + ew + 1, p[1], col);
            ctx.method_25294(p[0] - 1, p[1] + eh, p[0] + ew + 1, p[1] + eh + 1, col);
            ctx.method_25294(p[0] - 1, p[1], p[0], p[1] + eh, col);
            ctx.method_25294(p[0] + ew, p[1], p[0] + ew + 1, p[1] + eh, col);
            if (!ex.isEnabled()) {
               ctx.method_51433(mc.field_1772, ex.getName() + " (aus)", p[0] + 2, p[1] + 2, -1996488705, false);
            }

            if (ex.isLocked()) {
               ctx.method_51433(mc.field_1772, "L", p[0] + ew - 7, p[1] + 1, -11654, false);
            }
         }

         ctx.method_25294(sidebarX, sidebarY, sidebarX + sidebarW, sidebarY + sidebarH, Theme.PANEL);
         ctx.method_25294(sidebarX, sidebarY, sidebarX + sidebarW, sidebarY + 2, Theme.ACCENT);
         ctx.method_51433(mc.field_1772, "HUD ELEMENTS", sidebarX + 9, sidebarY + 10, Theme.TEXT, true);
         int enabledCount = 0;
         for (HudModule e : this.elements) {
            if (e.isEnabled()) {
               enabledCount++;
            }
         }
         String countLabel = enabledCount + "/" + this.elements.size() + " ON";
         ctx.method_51433(mc.field_1772, countLabel, sidebarX + sidebarW - 9 - mc.field_1772.method_1727(countLabel),
            sidebarY + 10, Theme.ACCENT, true);

         ctx.method_44379(sidebarX + 5, listTop, sidebarX + sidebarW - 5, listBottom);
         for (int i = 0; i < this.elements.size(); i++) {
            HudModule e = this.elements.get(i);
            int rowY = listTop + i * sidebarRowH - this.sidebarScroll;
            if (rowY + sidebarRowH < listTop || rowY > listBottom) {
               continue;
            }
            boolean rowOver = mx >= sidebarX + 7 && mx < sidebarX + sidebarW - 7
               && my >= rowY && my < rowY + sidebarRowH - 2;
            boolean isSelected = e == this.selected;
            int rowColor = isSelected
               ? Theme.withAlpha(Theme.ACCENT, 78)
               : rowOver ? Theme.withAlpha(Theme.ACCENT, 34) : Theme.withAlpha(Theme.TEXT_DIM, 20);
            ctx.method_25294(sidebarX + 7, rowY, sidebarX + sidebarW - 7, rowY + sidebarRowH - 2, rowColor);
            ctx.method_25294(sidebarX + 10, rowY + 6, sidebarX + 12, rowY + 14,
               e.isEnabled() ? Theme.ACCENT : Theme.TEXT_DIM);
            String elementName = e.getName();
            while (mc.field_1772.method_1727(elementName) > 92 && elementName.length() > 6) {
               elementName = elementName.substring(0, elementName.length() - 2) + "…";
            }
            ctx.method_51433(mc.field_1772, elementName, sidebarX + 16, rowY + 7,
               e.isEnabled() ? Theme.TEXT : Theme.TEXT_DIM, false);
            String stateLabel = e.isEnabled() ? "ON" : "OFF";
            ctx.method_51433(mc.field_1772, stateLabel, sidebarX + sidebarW - 31, rowY + 7,
               e.isEnabled() ? Theme.ACCENT : Theme.TEXT_DIM, true);
            if (e.isLocked()) {
               ctx.method_51433(mc.field_1772, "L", sidebarX + sidebarW - 42, rowY + 7, Theme.ACCENT, true);
            }
         }
         ctx.method_44380();
         if (maxSidebarScroll > 0) {
            int thumbH = Math.max(18, listViewport * listViewport / Math.max(listViewport, this.elements.size() * sidebarRowH));
            int thumbY = listTop + (listViewport - thumbH) * this.sidebarScroll / maxSidebarScroll;
            ctx.method_25294(sidebarX + sidebarW - 4, listTop + 2, sidebarX + sidebarW - 2, listBottom - 2, Theme.withAlpha(Theme.TEXT_DIM, 70));
            ctx.method_25294(sidebarX + sidebarW - 5, thumbY, sidebarX + sidebarW - 1, thumbY + thumbH, Theme.withAlpha(Theme.ACCENT, 215));
         }

         int detailY = detailTop;
         if (this.selected != null && detailY + 54 < sidebarY + sidebarH) {
            ctx.method_25294(sidebarX + 8, detailY, sidebarX + sidebarW - 8, detailY + 1, Theme.withAlpha(Theme.TEXT_DIM, 65));
            ctx.method_51433(mc.field_1772, "SELECTED", sidebarX + 10, detailY + 9, Theme.TEXT_DIM, true);
            ctx.method_51433(mc.field_1772, this.selected.getName(), sidebarX + 10, detailY + 22, Theme.TEXT, true);
            int[] selectedPos = this.selected.pos(this.field_22789, this.field_22790);
            String positionLabel = "X " + selectedPos[0] + "  Y " + selectedPos[1];
            ctx.method_51433(mc.field_1772, positionLabel, sidebarX + 10, detailY + 34, Theme.TEXT_DIM, false);
            String scaleLabel = Math.round(this.selected.scale() * 100.0F) + "%  "
               + (this.selected.isLocked() ? "LOCKED" : "UNLOCKED");
            ctx.method_51433(mc.field_1772, scaleLabel, sidebarX + 10, detailY + 46, Theme.TEXT_DIM, false);
         }

         String help = "Ziehen: bewegen | Liste: wählen | Rechtsklick: ein/aus | Mittelklick: sperren | R: Auswahl reset | Shift+R: alle | G: Raster "
            + (Config.snapGrid ? "an" : "aus");
         int helpW = Math.min(this.field_22789 - 24, mc.field_1772.method_1727(help) + 22);
         int helpX = (this.field_22789 - helpW) / 2;
         ctx.method_25294(helpX, this.field_22790 - 28, helpX + helpW, this.field_22790 - 8, Theme.PANEL);
         ctx.method_25294(helpX, this.field_22790 - 28, helpX + 2, this.field_22790 - 8, Theme.ACCENT);
         ctx.method_51433(mc.field_1772, help, helpX + 10, this.field_22790 - 21, Theme.TEXT_DIM, false);
         if (this.hovered != null) {
            ctx.method_51433(
               mc.field_1772,
               this.hovered.getName() + (this.hovered.isScalable() ? "  x" + String.format("%.1f", this.hovered.scale()) : ""),
               mx + 8,
               my + 8,
               Theme.TEXT,
               true
            );
         }
      }
   }
}
