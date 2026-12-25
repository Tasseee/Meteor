package dev.nightfall.modules;

import dev.nightfall.module.ModuleManager;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ModeSetting;
import dev.nightfall.module.setting.NumberSetting;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2609;
import net.minecraft.class_2611;
import net.minecraft.class_2614;
import net.minecraft.class_2627;
import net.minecraft.class_3719;

public class StorageEsp extends BlockEntityEsp {
   private final BoolSetting chests = this.add(new BoolSetting("Chests", true));
   private final BoolSetting barrels = this.add(new BoolSetting("Barrels", true));
   private final BoolSetting shulkers = this.add(new BoolSetting("Shulker", true));
   private final BoolSetting ender = this.add(new BoolSetting("Ender Chest", false));
   private final BoolSetting hoppers = this.add(new BoolSetting("Hopper", false));
   private final BoolSetting furnaces = this.add(new BoolSetting("Furnace", false));
   private final ModeSetting innerStyle = this.add(new ModeSetting("Innen-Leuchten", "Leuchten", "Aus", "Leuchten", "Voll"));
   private final NumberSetting innerOpacity = this.add(new NumberSetting("Innen-Deckkraft", 0.22, 0.05, 0.65, 0.05));

   public StorageEsp() {
      super("StorageESP", "Markiert Kisten, Fasser, Shulker u. a.", 96, 256, 16096779);
   }

   @Override
   protected boolean mergeAdjacent() {
      return true;
   }

   @Override
   protected boolean renderEachMember() {
      return true;
   }

   @Override
   protected int renderObjectLimit() {
      return Integer.MAX_VALUE;
   }

   @Override
   protected boolean enforceGlobalRenderCap() {
      return false;
   }

   @Override
   protected int innerFillColor() {
      if (this.innerStyle.is("Aus")) return 0;
      float opacity = this.innerOpacity.get().floatValue() * (this.innerStyle.is("Leuchten") ? 0.55F : 1.0F);
      int alpha = Math.max(1, Math.min(255, Math.round(opacity * 255.0F)));
      return (alpha << 24) | this.color.rgb();
   }

   @Override
   protected boolean accept(class_2586 be) {
      BaseFinder finder = ModuleManager.get(BaseFinder.class);
      if (finder != null) {
         int chunkX = be.method_11016().method_10263() >> 4;
         int chunkZ = be.method_11016().method_10260() >> 4;
         // StorageESP must also hide decoy chunks that BaseFinder has
         // already classified as clean from its visible results. Those chunks
         // may not yet have reached the 3-hit public fake confirmation.
         if (finder.isSuppressedChunk(chunkX, chunkZ)) return false;
      }

      if (be instanceof class_2595) {
         return this.chests.get();
      } else if (be instanceof class_3719) {
         return this.barrels.get();
      } else if (be instanceof class_2627) {
         return this.shulkers.get();
      } else if (be instanceof class_2611) {
         return this.ender.get();
      } else if (be instanceof class_2614) {
         return this.hoppers.get();
      } else {
         return be instanceof class_2609 ? this.furnaces.get() : false;
      }
   }

   @Override
   protected String nameOf(class_2586 be) {
      if (be instanceof class_2595) {
         return "Chest";
      } else if (be instanceof class_3719) {
         return "Barrel";
      } else if (be instanceof class_2627) {
         return "Shulker";
      } else if (be instanceof class_2611) {
         return "Ender";
      } else {
         return be instanceof class_2614 ? "Hopper" : "Furnace";
      }
   }
}
