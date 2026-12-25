package dev.nightfall.modules;

import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_2378;
import net.minecraft.class_7923;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.ListSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EntityEsp extends EntityScanEsp {
   private final BoolSetting customSelection = this.add(new BoolSetting("Eigene Entity-Auswahl verwenden", false));
   private final ListSetting entityIds = this.add(new ListSetting("Entity-Index öffnen"));
   private final List<String> allEntityIds = new ArrayList<>();
   private static final Set<String> ALLOWED_ENTITY_TYPES = Set.of(
      "minecraft:armor_stand",
      "minecraft:item_frame",
      "minecraft:glow_item_frame",
      "minecraft:ender_pearl",
      "minecraft:armadillo",
      "minecraft:wolf",
      "minecraft:cat",
      "minecraft:villager",
      "minecraft:iron_golem",
      "minecraft:snow_golem"
   );

   public EntityEsp() {
      super("EntityESP", "Zeigt ausgewaehlte Entities aus dem vollständigen Entity-Index.", 128, 512, 16096779);
      for (class_1299<?> type : class_7923.field_41177) {
         var id = class_7923.field_41177.method_10221(type);
         if (id != null) this.allEntityIds.add(id.toString().toLowerCase(Locale.ROOT));
      }
      Collections.sort(this.allEntityIds);
   }

   public List<String> allEntityIds() {
      return this.allEntityIds;
   }

   public boolean isEntitySelected(String id) {
      return this.entityIds.has(id);
   }

   public long selectedEntityCount() {
      return this.entityIds.get().size();
   }

   public void toggleEntity(String id) {
      this.customSelection.set(true);
      if (!this.entityIds.remove(id)) this.entityIds.add(id);
   }

   public void clearEntitySelection() {
      this.customSelection.set(true);
      this.entityIds.get().clear();
   }

   /** Returns whether this entity type is selected in EntityESP, independent of ESP activation. */
   public boolean isSelectedForBaseFinder(class_1297 entity) {
      return this.accept(entity);
   }

   @Override
   protected boolean accept(class_1297 entity) {
      if (entity == null) return false;

      try {
         class_2378<class_1299<?>> registry = (class_2378<class_1299<?>>) class_7923.field_41177;
         var identifier = registry.method_10221(entity.method_5864());
         if (identifier == null) return false;

         String id = identifier.toString().toLowerCase(Locale.ROOT);
         if (this.customSelection.get()) return this.entityIds.has(id);
         return ALLOWED_ENTITY_TYPES.contains(id)
            || id.equals("minecraft:boat")
            || id.endsWith("_boat")
            || id.endsWith("_raft");
      } catch (RuntimeException ignored) {
         return false;
      }
   }
}
