package dev.nightfall.gui;

import dev.nightfall.config.Config;
import dev.nightfall.module.ModuleManager;
import dev.nightfall.modules.EntityEsp;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_342;
import org.lwjgl.glfw.GLFW;

/** Searchable, paginated entity registry picker for EntityESP. */
public final class EntityPickerScreen extends class_437 {
   private static final int CELL_W = 132;
   private static final int CELL_H = 24;
   private static final int PANEL = 0xF0151320;
   private static final int ROW = 0xFF1E1B2A;
   private static final int HOVER = 0xFF2C2840;
   private static final int TEXT = 0xFFEDEBF5;
   private static final int DIM = 0xFF8D8A99;
   private final class_437 parent;
   private final EntityEsp entityEsp;
   private class_342 search;
   private String query = "";
   private final List<String> filtered = new ArrayList<>();
   private int page;
   private boolean previousLeft = true;
   private final boolean[] previousKeys = new boolean[GLFW.GLFW_KEY_LAST + 1];
   private class_332 graphics;
   private int mouseX;
   private int mouseY;
   private boolean leftClick;
   private String hoveredId;

   public EntityPickerScreen(class_437 parent) {
      super(class_2561.method_43470("Entity ESP · Entity-Index"));
      this.parent = parent;
      this.entityEsp = ModuleManager.get(EntityEsp.class);
   }

   @Override
   protected void method_25426() {
      this.search = new class_342(this.field_22793, this.field_22789 / 2 - 110, 25, 220, 18, class_2561.method_43470("Entity suchen"));
      this.search.method_1880(64);
      this.search.method_1863(value -> {
         this.query = value.toLowerCase().trim();
         this.page = 0;
         this.refilter();
      });
      this.method_37063(this.search);
      this.refilter();
   }

   private void refilter() {
      this.filtered.clear();
      for (String id : this.entityEsp.allEntityIds()) {
         if (this.query.isEmpty() || id.contains(this.query.replace(' ', '_'))) this.filtered.add(id);
      }
   }

   @Override
   public void method_25419() {
      Config.save();
      class_310.method_1551().method_1507(this.parent);
   }

   @Override
   public boolean method_25421() { return false; }

   private boolean hovered(int x1, int y1, int x2, int y2) {
      return this.mouseX >= x1 && this.mouseX < x2 && this.mouseY >= y1 && this.mouseY < y2;
   }

   private void text(String value, int x, int y, int color) {
      this.graphics.method_27535(this.field_22793, class_2561.method_43470(value), x, y, color);
   }

   private void centered(String value, int x, int y, int color) {
      this.graphics.method_27534(this.field_22793, class_2561.method_43470(value), x, y, color);
   }

   private boolean button(String label, int x, int y, int width) {
      boolean over = this.hovered(x, y, x + width, y + 18);
      this.graphics.method_25294(x, y, x + width, y + 18, over ? HOVER : ROW);
      this.centered(label, x + width / 2, y + 5, over ? 0xFFB8A4FF : TEXT);
      return over && this.leftClick;
   }

   @Override
   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.graphics = graphics;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      long window = class_310.method_1551().method_22683().method_4490();
      boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
      this.leftClick = left && !this.previousLeft;
      this.previousLeft = left;
      boolean up = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_PAGE_UP) == GLFW.GLFW_PRESS;
      boolean down = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_PAGE_DOWN) == GLFW.GLFW_PRESS;
      boolean prev = up && !this.previousKeys[GLFW.GLFW_KEY_PAGE_UP];
      boolean next = down && !this.previousKeys[GLFW.GLFW_KEY_PAGE_DOWN];
      this.previousKeys[GLFW.GLFW_KEY_PAGE_UP] = up;
      this.previousKeys[GLFW.GLFW_KEY_PAGE_DOWN] = down;

      graphics.method_25294(0, 0, this.field_22789, this.field_22790, 0xCC07060C);
      this.centered("ENTITY ESP · VOLLSTÄNDIGER ENTITY-INDEX", this.field_22789 / 2, 8, 0xFFB8A4FF);
      int columns = Math.max(1, Math.min(7, (this.field_22789 - 40) / CELL_W));
      int rows = Math.max(1, (this.field_22790 - 150) / CELL_H);
      int perPage = columns * rows;
      int pages = Math.max(1, (this.filtered.size() + perPage - 1) / perPage);
      this.page = Math.max(0, Math.min(pages - 1, this.page));
      int gridX = (this.field_22789 - columns * CELL_W) / 2;
      int gridY = 54;
      graphics.method_25294(gridX - 8, gridY - 6, gridX + columns * CELL_W + 8, gridY + rows * CELL_H + 6, PANEL);
      this.hoveredId = null;

      for (int i = 0; i < perPage; i++) {
         int index = this.page * perPage + i;
         if (index >= this.filtered.size()) break;
         String id = this.filtered.get(index);
         int x = gridX + (i % columns) * CELL_W;
         int y = gridY + (i / columns) * CELL_H;
         boolean over = this.hovered(x, y, x + CELL_W, y + CELL_H);
         boolean selected = this.entityEsp.isEntitySelected(id);
         if (over) this.hoveredId = id;
         graphics.method_25294(x + 1, y + 1, x + CELL_W - 1, y + CELL_H - 1, selected ? 0xFF2A3A33 : over ? HOVER : ROW);
         String label = id.substring(id.indexOf(':') + 1).replace('_', ' ');
         if (label.length() > 20) label = label.substring(0, 19) + "…";
         this.text((selected ? "✓ " : "  ") + label, x + 7, y + 8, selected ? 0xFFB8A4FF : TEXT);
         if (over && this.leftClick) {
            this.entityEsp.toggleEntity(id);
            Config.save();
         }
      }

      int bottom = this.field_22790 - 72;
      this.centered(this.hoveredId != null ? this.hoveredId : (this.filtered.isEmpty() ? "Keine Entities gefunden" : "Entity anklicken zum Auswählen"),
         this.field_22789 / 2, bottom, this.hoveredId != null ? TEXT : DIM);
      int center = this.field_22789 / 2;
      String pageLabel = "Seite " + (this.page + 1) + " / " + pages;
      int controlsY = bottom + 18;
      if (this.button("<", center - 70, controlsY, 24) || prev) this.page = Math.max(0, this.page - 1);
      this.centered(pageLabel, center, controlsY + 5, TEXT);
      if (this.button(">", center + 46, controlsY, 24) || next) this.page = Math.min(pages - 1, this.page + 1);
      this.text("Ausgewählt: " + this.entityEsp.selectedEntityCount(), gridX, controlsY + 5, 0xFFB8A4FF);
      if (this.button("Alle abwählen", this.field_22789 - gridX - 190, controlsY, 100)) {
         this.entityEsp.clearEntitySelection();
         Config.save();
      }
      if (this.button("Fertig", this.field_22789 - gridX - 82, controlsY, 82)) this.method_25419();
      this.centered("Suche oben · Seite hoch/runter blättert · Esc = zurück", center, bottom + 43, DIM);
      super.method_25394(graphics, mouseX, mouseY, delta);
   }
}
