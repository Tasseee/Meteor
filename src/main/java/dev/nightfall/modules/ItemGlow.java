package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ColorSetting;
import dev.nightfall.module.setting.NumberSetting;
import java.awt.Color;

public final class ItemGlow extends Module {
   private final ColorSetting color = this.add(new ColorSetting("Farbe", 0x39FF14));
   private final ColorSetting secondaryColor = this.add(new ColorSetting("Verlaufsfarbe", 0x8B5CFF));
   private final BoolSetting gradient = this.add(new BoolSetting("Farbverlauf", true));
   private final NumberSetting radius = this.add(new NumberSetting("Glow-Radius", 34.0, 8.0, 90.0, 1.0));
   private final NumberSetting intensity = this.add(new NumberSetting("Intensität", 0.85, 0.05, 1.0, 0.05));
   private final BoolSetting pulse = this.add(new BoolSetting("Pulsieren", true));
   private final BoolSetting rainbow = this.add(new BoolSetting("Regenbogen", false));
   private final BoolSetting sparks = this.add(new BoolSetting("Ring & Funken", true));
   private final BoolSetting offhand = this.add(new BoolSetting("Zweithand", true));
   private final BoolSetting hotbar = this.add(new BoolSetting("Hotbar", true));
   private final BoolSetting inventory = this.add(new BoolSetting("Inventar", true));
   private final NumberSetting positionX = this.add(new NumberSetting("Position X", 0.74, 0.50, 0.95, 0.01));
   private final NumberSetting positionY = this.add(new NumberSetting("Position Y", 0.80, 0.50, 0.95, 0.01));
   private final NumberSetting rainbowSpeed = this.add(new NumberSetting("Regenbogen-Tempo", 0.25, 0.02, 1.5, 0.01));
   private final BoolSetting modelOutline = this.add(new BoolSetting("3D-Kontur", true));
   private final NumberSetting outlineStrength = this.add(new NumberSetting("Kontur-Stärke", 1.0, 0.2, 2.0, 0.1));

   public ItemGlow() {
      super("Item Glow", "Neon-Aura mit Ring und Funken um gehaltene Items sowie Hotbar- und Inventar-Symbole.", Category.VISUALS);
   }

   public int color() { return this.color.rgb(); }

   public int color(float hueOffset) {
      if (this.rainbow.get()) {
         double time = System.nanoTime() / 1_000_000_000.0;
         return Color.HSBtoRGB((float)(time * this.rainbowSpeed.get() + hueOffset), 0.85F, 1.0F) & 0xFFFFFF;
      }
      if (!this.gradient.get()) return this.color.rgb();
      float blend = (float)Math.max(0.0, Math.min(1.0, hueOffset * 1.6));
      return mix(this.color.rgb(), this.secondaryColor.rgb(), blend);
   }

   private static int mix(int a, int b, float t) {
      int r = Math.round(((a >> 16) & 255) * (1.0F - t) + ((b >> 16) & 255) * t);
      int g = Math.round(((a >> 8) & 255) * (1.0F - t) + ((b >> 8) & 255) * t);
      int bl = Math.round((a & 255) * (1.0F - t) + (b & 255) * t);
      return (r << 16) | (g << 8) | bl;
   }

   public int radius() { return this.radius.getInt(); }
   public float intensity() { return this.intensity.get().floatValue(); }
   public boolean pulse() { return this.pulse.get(); }
   public boolean rainbow() { return this.rainbow.get(); }
   public boolean sparks() { return this.sparks.get(); }
   public boolean offhand() { return this.offhand.get(); }
   public boolean hotbar() { return this.hotbar.get(); }
   public boolean inventory() { return this.inventory.get(); }
   public float positionX() { return this.positionX.get().floatValue(); }
   public float positionY() { return this.positionY.get().floatValue(); }
   public boolean modelOutline() { return this.modelOutline.get(); }
   public float outlineStrength() { return this.outlineStrength.get().floatValue(); }
}