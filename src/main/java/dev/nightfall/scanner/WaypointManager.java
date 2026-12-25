package dev.nightfall.scanner;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.nightfall.Nightfall;
import dev.nightfall.util.Storage;
import dev.nightfall.util.Theme;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class WaypointManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Type LIST = (new TypeToken<List<Waypoint>>() {}).getType();
   private static final List<Waypoint> LIST_ = new ArrayList<>();
   private static final Map<String, Set<Long>> FAKE_BASE_CHUNKS = new HashMap<>();
   private static String loadedFor;

   private WaypointManager() {
   }

   private static Path file() {
      return Storage.dir().resolve("waypoints_" + Storage.server() + ".json");
   }

   public static List<Waypoint> all() {
      String s = Storage.server();
      if (!s.equals(loadedFor)) {
         load();
         loadedFor = s;
      }

      return LIST_;
   }

   private static void load() {
      LIST_.clear();
      FAKE_BASE_CHUNKS.clear();
      Path f = file();
      if (Files.exists(f)) {
         try {
            List<Waypoint> in = (List<Waypoint>)GSON.fromJson(Files.readString(f), LIST);
            if (in != null) {
               int skipped = 0;
               for (Waypoint waypoint : in) {
                  if (waypoint == null
                     || waypoint.name == null
                     || waypoint.name.isBlank()
                     || waypoint.dim == null
                     || waypoint.dim.isBlank()) {
                     skipped++;
                     continue;
                  }

                  if (waypoint.category == null || waypoint.category.isBlank()) {
                     waypoint.category = "Default";
                  }
                  LIST_.add(waypoint);
               }

               if (skipped > 0) {
                  Nightfall.LOGGER.warn("Waypoints uebersprungen: {} ungueltige Eintraege in {}", skipped, f);
               }
            }
         } catch (Exception var2) {
            Nightfall.LOGGER.error("Waypoints defekt: {}", f, var2);
         }
      }
      rebuildFakeBaseIndex();
   }

   private static void rebuildFakeBaseIndex() {
      FAKE_BASE_CHUNKS.clear();
      for (Waypoint waypoint : LIST_) {
         if (waypoint != null && "FakeBase".equalsIgnoreCase(waypoint.category)
            && waypoint.dim != null) {
            FAKE_BASE_CHUNKS.computeIfAbsent(waypoint.dim, ignored -> new HashSet<>())
               .add(chunkKey(Math.floorDiv(waypoint.x, 16), Math.floorDiv(waypoint.z, 16)));
         }
      }
   }

   public static boolean isFakeBaseChunk(String dimension, int chunkX, int chunkZ) {
      all();
      Set<Long> chunks = FAKE_BASE_CHUNKS.get(dimension);
      return chunks != null && chunks.contains(chunkKey(chunkX, chunkZ));
   }

   private static long chunkKey(int x, int z) {
      return ((long)x << 32) ^ (z & 0xFFFFFFFFL);
   }

   public static void save() {
      all();
      rebuildFakeBaseIndex();

      try {
         Files.writeString(file(), GSON.toJson(LIST_));
      } catch (IOException var1) {
         Nightfall.LOGGER.error("Waypoints speichern fehlgeschlagen", var1);
      }
   }

   public static Waypoint add(String name, String category, int x, int y, int z) {
      List<Waypoint> l = all();
      Waypoint w = new Waypoint();
      w.name = name;
      w.category = category == null ? "Default" : category;
      w.dim = Storage.dim();
      w.x = x;
      w.y = y;
      w.z = z;
      w.color = Theme.PALETTE[l.size() % Theme.PALETTE.length];
      l.add(w);
      save();
      return w;
   }

   public static boolean remove(String name) {
      boolean r = all().removeIf(w -> w.name.equalsIgnoreCase(name));
      if (r) {
         save();
      }

      return r;
   }

   public static void remove(Waypoint w) {
      if (all().remove(w)) {
         save();
      }
   }

   public static int removeCategory(String category) {
      int removed = all().size();
      all().removeIf(w -> category != null && category.equalsIgnoreCase(w.category));
      removed -= all().size();
      if (removed > 0) {
         save();
      }
      return removed;
   }
}
