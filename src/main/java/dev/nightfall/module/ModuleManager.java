package dev.nightfall.module;

import dev.nightfall.Nightfall;
import dev.nightfall.config.Config;
import dev.nightfall.modules.AntiCheatMonitor;
import dev.nightfall.modules.AntiVanishHints;
import dev.nightfall.modules.ArmorHud;
import dev.nightfall.modules.Atmosphere;
import dev.nightfall.modules.AutoAnchor;
import dev.nightfall.modules.AutoClicker;
import dev.nightfall.modules.AutoPvp;
import dev.nightfall.modules.AutoPvpSmpFighter;
import dev.nightfall.modules.AutoReconnect;
import dev.nightfall.modules.AutoRtp;
import dev.nightfall.modules.AutoShield;
import dev.nightfall.modules.AutoText;
import dev.nightfall.modules.AutoTotem;
import dev.nightfall.modules.AutoTpa;
import dev.nightfall.modules.BaseFinder;
import dev.nightfall.modules.BlockESP;
import dev.nightfall.modules.LightEsp;
import dev.nightfall.modules.AncientDepri;
import dev.nightfall.modules.OreESP;
import dev.nightfall.modules.BoatFly;
import dev.nightfall.modules.ChunkEsp;
import dev.nightfall.modules.ChinaHat;
import dev.nightfall.modules.CombatStatusHud;
import dev.nightfall.modules.CooldownHud;
import dev.nightfall.modules.Coordinates;
import dev.nightfall.modules.CrystalAura;
import dev.nightfall.modules.CustomCrosshair;
import dev.nightfall.modules.DebugHud;
import dev.nightfall.modules.DropGlow;
import dev.nightfall.modules.ElytraFly;
import dev.nightfall.modules.EntityEsp;
import dev.nightfall.modules.EntityEsp2D;
import dev.nightfall.modules.EntityScanEsp;
import dev.nightfall.modules.EspBase;
import dev.nightfall.modules.FakeBases;
import dev.nightfall.modules.FirstPersonStyle;
import dev.nightfall.modules.Fly;
import dev.nightfall.modules.FreeLook;
import dev.nightfall.modules.Privat;
import dev.nightfall.modules.FreecamController;
import dev.nightfall.modules.FriendManager;
import dev.nightfall.modules.GUITheme;
import dev.nightfall.modules.HitParticles;
import dev.nightfall.modules.Hitbox;
import dev.nightfall.modules.HugosmpStorageEsp;
import dev.nightfall.modules.InvSee;
import dev.nightfall.modules.ItemEsp;
import dev.nightfall.modules.ItemGlow;
import dev.nightfall.modules.Fog;
import dev.nightfall.modules.GhostSkin;
import dev.nightfall.modules.JumpCircles;
import dev.nightfall.modules.KillEffect;
import dev.nightfall.modules.LongJump;
import dev.nightfall.modules.LowHealthWarning;
import dev.nightfall.modules.MaceAssist;
import dev.nightfall.modules.MacroManager;
import dev.nightfall.modules.Minimap;
import dev.nightfall.modules.ModuleList;
import dev.nightfall.modules.MovementParticles;
import dev.nightfall.modules.NoFall;
import dev.nightfall.modules.NotificationsHud;
import dev.nightfall.modules.ObiTrapBot;
import dev.nightfall.modules.ParticleTrail;
import dev.nightfall.modules.PlayerEsp;
import dev.nightfall.modules.PlayerAura;
import dev.nightfall.modules.LogoutSpots;
import dev.nightfall.modules.ScannerHud;
import dev.nightfall.modules.SeedCracker;
import dev.nightfall.modules.ShieldBreaker;
import dev.nightfall.modules.SkyVisuals;
import dev.nightfall.modules.SafeMode;
import dev.nightfall.modules.SlowSwing;
import dev.nightfall.modules.SpawnerEsp;
import dev.nightfall.modules.SpawnerProtect;
import dev.nightfall.modules.Speed;
import dev.nightfall.modules.SpotifyLyricsHud;
import dev.nightfall.modules.StaffWatch;
import dev.nightfall.modules.StaffPresence;
import dev.nightfall.modules.StorageEsp;
import dev.nightfall.modules.StructureESP;
import dev.nightfall.modules.TextHuds;
import dev.nightfall.modules.TriggerBot;
import dev.nightfall.modules.Trail;
import dev.nightfall.modules.Watermark;
import dev.nightfall.modules.WaypointHud;
import dev.nightfall.modules.Waypoints;
import dev.nightfall.modules.WorldLyrics;
import dev.nightfall.util.Projection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import org.lwjgl.glfw.GLFW;

public final class ModuleManager {
   private static final List<Module> MODULES = new ArrayList<>();
   private static final Map<Class<?>, Module> MODULE_LOOKUP = new HashMap<>();
   private static final boolean[] KEY_DOWN = new boolean[349];
   private static final long[] COMBAT_TICK_AVG_NANOS = new long[5];
   private static final long[] COMBAT_TICK_LAST_NANOS = new long[5];
   private static final long[] COMBAT_TICK_MAX_NANOS = new long[5];
   private static final long[] COMBAT_TICK_SAMPLES = new long[5];
   private static boolean combatTickProfiling;
   private static boolean safeModeTransition;
   public static int errorCount;

   private ModuleManager() {}

   public static void init() {
      setCombatTickProfiling(false);
      MODULES.clear();
      MODULE_LOOKUP.clear();
      MODULES.add(new SafeMode());
      MODULES.add(new TriggerBot());
      MODULES.add(new FriendManager());
      MODULES.add(new AutoPvp());
      MODULES.add(new ObiTrapBot());
      MODULES.add(new AutoShield());
      MODULES.add(new ShieldBreaker());
      MODULES.add(new CrystalAura());
      MODULES.add(new AutoAnchor());
      MODULES.add(new MaceAssist());
      MODULES.add(new Hitbox());
      MODULES.add(new AutoTotem());
      MODULES.add(new Fly());
      MODULES.add(new ElytraFly());
      MODULES.add(new BoatFly());
      MODULES.add(new Speed());
      MODULES.add(new LongJump());
      MODULES.add(new FreecamController());
      MODULES.add(new NoFall());
      MODULES.add(new FreeLook());
      MODULES.add(new Privat());
      MODULES.add(new PlayerEsp());
      MODULES.add(new LogoutSpots());
      MODULES.add(new EntityEsp());
      MODULES.add(new EntityEsp2D());
      MODULES.add(new ItemEsp());
      MODULES.add(new DropGlow());
      MODULES.add(new SpotifyLyricsHud());
      MODULES.add(new WorldLyrics());
      MODULES.add(new StorageEsp());
      MODULES.add(new HugosmpStorageEsp());
      MODULES.add(new ParticleTrail());
      MODULES.add(new Trail());
      MODULES.add(new HitParticles());
      MODULES.add(new KillEffect());
      MODULES.add(new JumpCircles());
      MODULES.add(new MovementParticles());
      MODULES.add(new PlayerAura());
      MODULES.add(new Atmosphere());
      MODULES.add(new SkyVisuals());
      MODULES.add(new ChinaHat());
      MODULES.add(new FirstPersonStyle());
      MODULES.add(new SlowSwing());
      MODULES.add(new InvSee());
      MODULES.add(new ItemGlow());
      MODULES.add(new Fog());
      MODULES.add(new GhostSkin());
      MODULES.add(new GUITheme());
      MODULES.add(new CustomCrosshair());
      MODULES.add(new SpawnerEsp());
      MODULES.add(new ChunkEsp());
      MODULES.add(new BlockESP());
      // Custom light-source ESP, adapted to the Nightfall module lifecycle.
      MODULES.add(new LightEsp());
      MODULES.add(new AncientDepri());
      MODULES.add(new OreESP());
      MODULES.add(new StructureESP());
      MODULES.add(new Waypoints());
      MODULES.add(new FakeBases());
      MODULES.add(new SeedCracker());
      MODULES.add(new BaseFinder());
      MODULES.add(new AutoRtp());
      MODULES.add(new AutoReconnect());
      MODULES.add(new AutoTpa());
      MODULES.add(new AutoText());
      MODULES.add(new SpawnerProtect());
      MODULES.add(new StaffWatch());
      MODULES.add(new AntiVanishHints());
      MODULES.add(new AntiCheatMonitor());
      MODULES.add(new AutoClicker());
      MODULES.add(new MacroManager());
      MODULES.add(new Watermark());
      MODULES.add(new Coordinates());
      MODULES.add(new ModuleList());
      MODULES.add(new Minimap());
      MODULES.add(new ScannerHud());
      MODULES.add(new CombatStatusHud());
      MODULES.add(new AutoPvpSmpFighter());
      MODULES.add(new ArmorHud());
      MODULES.add(new CooldownHud());
      MODULES.add(new LowHealthWarning());
      MODULES.add(new NotificationsHud());
      MODULES.add(new WaypointHud());
      MODULES.add(new DebugHud());
      MODULES.add(new TextHuds.Fps());
      MODULES.add(new TextHuds.Ping());
      MODULES.add(new TextHuds.Clock());
      MODULES.add(new TextHuds.Direction());
      MODULES.add(new TextHuds.BiomeHud());
      for (Module module : MODULES) MODULE_LOOKUP.put(module.getClass(), module);
      get(FirstPersonStyle.class).setEnabled(true);
   }

   public static boolean isSafeModeActive() {
      for (Module m : MODULES) if (m instanceof SafeMode) return m.isEnabled();
      return false;
   }

   public static boolean isSafeModeTransition() { return safeModeTransition; }
   public static void setSafeModeTransition(boolean value) { safeModeTransition = value; }
   public static List<Module> all() { return Collections.unmodifiableList(MODULES); }

   public static List<Module> byCategory(Category c) {
      List<Module> out = new ArrayList<>();
      for (Module m : MODULES) if (m.getCategory() == c) out.add(m);
      return out;
   }

   public static List<HudModule> hudElements() {
      List<HudModule> out = new ArrayList<>();
      for (Module m : MODULES) if (m instanceof HudModule hm) out.add(hm);
      return out;
   }

   public static <T extends Module> T get(Class<T> cls) {
      Module cached = MODULE_LOOKUP.get(cls);
      if (cached != null) return (T)cached;
      for (Module m : MODULES) {
         if (m.getClass() == cls) {
            MODULE_LOOKUP.put(cls, m);
            return (T)m;
         }
      }
      throw new IllegalStateException("Modul nicht registriert: " + cls.getSimpleName());
   }

   public static String assignKey(Module m, int key) {
      if (key >= 0) {
         if (key == Config.guiKey || key == Config.hudKey || key == Config.mapKey) return "Taste ist bereits fuer GUI/HUD/Karte belegt";
         for (Module o : MODULES) if (o != m && o.getKey() == key) return "Taste bereits belegt von " + o.getName();
      }
      m.setKey(key);
      return null;
   }

   public static void pollKeys(class_310 mc) {
      if (mc.method_22683() != null) {
         long h = mc.method_22683().method_4490();
         for (Module m : MODULES) {
            if (FreecamController.isActive() && !(m instanceof FreecamController)) continue;
            if (isSafeModeActive() && !(m instanceof SafeMode)) continue;
            int k = m.getKey();
            if (k >= 0 && k <= 348) {
               boolean d = GLFW.glfwGetKey(h, k) == 1;
               if (d && !KEY_DOWN[k] && mc.field_1755 == null && mc.field_1724 != null) m.toggle();
               KEY_DOWN[k] = d;
            }
         }
      }
   }

   public static void onWorldLeave() {
      StaffPresence.reset();
      for (Module m : MODULES) {
         try { m.onWorldLeave(); }
         catch (Throwable var3) { Nightfall.LOGGER.error("Fehler beim Zuruecksetzen von Modul {}", m.getName(), var3); }
      }
   }

   public static void setCombatTickProfiling(boolean enabled) {
      if (combatTickProfiling == enabled) return;
      combatTickProfiling = enabled;
      for (int i = 0; i < COMBAT_TICK_AVG_NANOS.length; i++) {
         COMBAT_TICK_AVG_NANOS[i] = 0L;
         COMBAT_TICK_LAST_NANOS[i] = 0L;
         COMBAT_TICK_MAX_NANOS[i] = 0L;
         COMBAT_TICK_SAMPLES[i] = 0L;
      }
   }

   public static long combatTickAverageMicros(String moduleName) {
      int index = combatProfileIndex(moduleName);
      return index < 0 ? 0L : COMBAT_TICK_AVG_NANOS[index] / 1_000L;
   }

   public static long combatTickLastMicros(String moduleName) {
      int index = combatProfileIndex(moduleName);
      return index < 0 ? 0L : COMBAT_TICK_LAST_NANOS[index] / 1_000L;
   }

   public static long combatTickMaxMicros(String moduleName) {
      int index = combatProfileIndex(moduleName);
      return index < 0 ? 0L : COMBAT_TICK_MAX_NANOS[index] / 1_000L;
   }

   public static boolean isCombatTickProfiling() { return combatTickProfiling; }

   private static int combatProfileIndex(String moduleName) {
      if (moduleName == null) return -1;
      return switch (moduleName) {
         case "AutoShield" -> 0;
         case "ShieldBreaker" -> 1;
         case "AutoPvP" -> 2;
         case "CrystalAura" -> 3;
         default -> -1;
      };
   }

   private static void recordCombatTick(int index, long elapsedNanos) {
      COMBAT_TICK_LAST_NANOS[index] = elapsedNanos;
      long samples = ++COMBAT_TICK_SAMPLES[index];
      long average = COMBAT_TICK_AVG_NANOS[index];
      COMBAT_TICK_AVG_NANOS[index] = samples <= 20L
         ? average + (elapsedNanos - average) / samples
         : average + (elapsedNanos - average) / 20L;
      COMBAT_TICK_MAX_NANOS[index] = Math.max(COMBAT_TICK_MAX_NANOS[index], elapsedNanos);
   }

   public static void tick() {
      class_310 mc = class_310.method_1551();
      StaffPresence.update(mc);
      if (mc.field_1724 != null && mc.field_1687 != null) {
         for (Module m : MODULES) {
            if (m.isEnabled()) {
               int profileIndex = combatTickProfiling ? combatProfileIndex(m.getName()) : -1;
               long startedAt = profileIndex >= 0 ? System.nanoTime() : 0L;
               try { m.onTick(); }
               catch (Throwable var4) {
                  Nightfall.LOGGER.error("Fehler in Modul {} - Modul wird deaktiviert", m.getName(), var4);
                  errorCount++;
                  m.setEnabled(false);
               } finally {
                  if (profileIndex >= 0) recordCombatTick(profileIndex, Math.max(0L, System.nanoTime() - startedAt));
               }
            }
         }
      }
   }

   public static void renderWorld(WorldRenderContext context) {
      EspBase.drawn = 0;
   }

   public static void renderHud(class_332 ctx, float tickDelta) {
      class_310 mc = class_310.method_1551();
      Projection.update(mc, tickDelta, ctx.method_51421(), ctx.method_51443());
      EspBase.drawn = 0;
      for (Module m : MODULES) {
         if (m.isEnabled()) {
            try { m.renderHud(ctx); }
            catch (Throwable var6) {
               Nightfall.LOGGER.error("Render-Fehler in Modul {} - Modul wird deaktiviert", m.getName(), var6);
               errorCount++;
               m.setEnabled(false);
            }
         }
      }
   }
}
