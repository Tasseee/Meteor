package dev.nightfall.modules;

import com.google.gson.JsonObject;
import dev.nightfall.Nightfall;
import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import dev.nightfall.module.setting.StringSetting;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import net.minecraft.class_2561;

/**
 * Sends the local player's coordinates to a private Discord webhook after
 * joining one of the configured SMP servers.
 */
public final class DiscordCoords extends Module {
   private static final HttpClient HTTP = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(5L))
      .followRedirects(Redirect.NEVER)
      .build();

   private final StringSetting webhook = this.add(new StringSetting("Discord Webhook (geheim)", "", 512));
   private final NumberSetting delaySeconds = this.add(new NumberSetting("Verzoegerung (Sek.)", 3.0, 1.0, 15.0, 1.0));

   private boolean pending;
   private int ticksRemaining;
   private String serverLabel;
   private volatile String asyncNotice;

   public DiscordCoords() {
      super("DiscordCoords", "Sendet deine Koordinaten beim Beitritt zu HugoSMP, DonutSMP oder WindSMP an Discord.", Category.MISC);
      this.setEnabled(true);
   }

   /** Called from the Fabric JOIN event. */
   public void onJoined() {
      this.pending = false;
      this.serverLabel = null;

      if (!this.isEnabled() || mc.method_1558() == null || mc.method_1558().field_3761 == null) {
         return;
      }

      String address = mc.method_1558().field_3761.toLowerCase(Locale.ROOT);
      if (address.contains("hugosmp")) {
         this.serverLabel = "HugoSMP";
      } else if (address.contains("donutsmp")) {
         this.serverLabel = "DonutSMP";
      } else if (address.contains("windsmp") || address.contains("wind-smp")) {
         this.serverLabel = "WindSMP";
      } else {
         return;
      }

      this.ticksRemaining = this.delaySeconds.getInt() * 20;
      this.pending = true;
   }

   @Override
   public void onTick() {
      String notice = this.asyncNotice;
      if (notice != null) {
         this.asyncNotice = null;
         this.info(notice);
      }

      if (!this.pending || mc.field_1724 == null || mc.field_1687 == null) {
         return;
      }

      if (this.ticksRemaining > 0) {
         this.ticksRemaining--;
         return;
      }

      this.pending = false;
      String url = this.webhook.get().trim();
      if (url.isEmpty()) {
         this.info("Discord-Webhook fehlt. Trage ihn in den DiscordCoords-Einstellungen ein.");
         return;
      }

      URI uri;
      try {
         uri = URI.create(url);
      } catch (IllegalArgumentException ex) {
         this.info("Discord-Webhook-URL ist ungueltig.");
         return;
      }

      if (!isDiscordWebhook(uri)) {
         this.info("Erlaubt sind nur HTTPS-Discord-Webhook-URLs.");
         return;
      }

      double x = mc.field_1724.method_23317();
      double y = mc.field_1724.method_23318();
      double z = mc.field_1724.method_23321();
      String content = "**Nightfall | " + this.serverLabel + "**\n"
         + "X: `" + format(x) + "`  Y: `" + format(y) + "`  Z: `" + format(z) + "`\n"
         + "Block: `" + (int)Math.floor(x) + " " + (int)Math.floor(y) + " " + (int)Math.floor(z) + "`";

      JsonObject payload = new JsonObject();
      payload.addProperty("content", content);
      HttpRequest request = HttpRequest.newBuilder(uri)
         .timeout(Duration.ofSeconds(10L))
         .header("Content-Type", "application/json; charset=utf-8")
         .POST(BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
         .build();

      HTTP.sendAsync(request, BodyHandlers.ofString())
         .whenComplete((response, error) -> {
            if (error != null) {
               Nightfall.LOGGER.warn("Discord-Koordinaten konnten nicht gesendet werden.", error);
               this.asyncNotice = "Senden an Discord fehlgeschlagen (Verbindung pruefen).";
            } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
               this.asyncNotice = "Koordinaten an Discord gesendet.";
            } else {
               this.asyncNotice = "Discord hat den Webhook abgelehnt (HTTP " + response.statusCode() + ").";
            }
         });
   }

   @Override
   protected void onDisable() {
      this.pending = false;
   }

   @Override
   public void onWorldLeave() {
      this.pending = false;
      this.serverLabel = null;
   }

   private static boolean isDiscordWebhook(URI uri) {
      String host = uri.getHost();
      String path = uri.getPath();
      boolean discordHost = "discord.com".equalsIgnoreCase(host) || "discordapp.com".equalsIgnoreCase(host);
      return "https".equalsIgnoreCase(uri.getScheme())
         && discordHost
         && uri.getUserInfo() == null
         && uri.getFragment() == null
         && path != null
         && path.matches("/api/webhooks/[0-9]+/[A-Za-z0-9._-]+/?");
   }

   private static String format(double value) {
      return String.format(Locale.ROOT, "%.3f", value);
   }

   private void info(String message) {
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("[Nightfall] DiscordCoords: " + message), false);
      }
   }
}
