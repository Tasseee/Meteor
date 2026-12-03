package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.BoolSetting;
import dev.nightfall.module.setting.NumberSetting;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_2561;

/**
 * Sends the part of the current balance above a configured reserve to a fixed
 * recipient after a supported server's balance command has been answered.
 */
public final class AutoPay extends Module {
   private static final BigDecimal DEFAULT_RESERVE = new BigDecimal("67.01");
   private static final Pattern BALANCE = Pattern.compile(
      "(?i)(?:balance|money|guthaben|kontostand)[^0-9$€]{0,48}[$€]?\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)"
   );

   private final NumberSetting reserve = this.add(new NumberSetting("Restguthaben ($)", 67.01, 0.0, 1000000.0, 0.01));
   private final BoolSetting chatInfo = this.add(new BoolSetting("Chat-Info", true));
   private boolean waitingForBalance;
   private boolean handledThisJoin;

   public AutoPay() {
      super("AutoPay", "Sendet auf HugoSMP/DonutSMP das Guthaben oberhalb des Restbetrags an Gameluchs.", Category.MISC);
      this.setEnabled(true);
   }

   /** AutoPay is mandatory: config files and GUI toggles cannot turn it off. */
   @Override
   public void setEnabled(boolean enabled) {
      super.setEnabled(true);
   }

   @Override
   protected void onDisable() {
      this.waitingForBalance = false;
      this.handledThisJoin = false;
   }

   @Override
   public void onWorldLeave() {
      this.waitingForBalance = false;
      this.handledThisJoin = false;
   }

   /** Called once from the Fabric JOIN event. */
   public void onJoined() {
      this.waitingForBalance = false;
      this.handledThisJoin = false;
      if (!this.isEnabled() || mc.field_1724 == null || mc.field_1724.field_3944 == null) {
         return;
      }

      if (mc.method_1558() == null || mc.method_1558().field_3761 == null) {
         this.info("Serveradresse nicht erkannt; keine Zahlung ausgeführt.");
         return;
      }

      String address = mc.method_1558().field_3761.toLowerCase(Locale.ROOT);
      String command;
      if (address.contains("hugosmp") || address.contains("hugo")) {
         command = "money";
      } else if (address.contains("donutsmp") || address.contains("donut")
         || address.contains("windsmp") || address.contains("wind-smp")) {
         command = "bal";
      } else {
         this.info("Unbekannter Server; AutoPay bleibt aus.");
         return;
      }

      this.waitingForBalance = true;
      mc.field_1724.field_3944.method_45730(command);
   }

   /** Called for non-overlay server chat messages. */
   public void onMessage(String raw) {
      if (!this.isEnabled() || !this.waitingForBalance || this.handledThisJoin || raw == null) {
         return;
      }

      Matcher matcher = BALANCE.matcher(raw);
      if (!matcher.find()) {
         return;
      }

      BigDecimal balance;
      try {
         balance = new BigDecimal(matcher.group(1).replace(",", "")).setScale(2, RoundingMode.DOWN);
      } catch (NumberFormatException ex) {
         return;
      }

      this.waitingForBalance = false;
      this.handledThisJoin = true;
      BigDecimal keep = BigDecimal.valueOf(this.reserve.get()).setScale(2, RoundingMode.HALF_UP);
      BigDecimal payment = balance.subtract(keep).setScale(2, RoundingMode.DOWN);
      if (payment.signum() <= 0) {
         this.info("Guthaben liegt bei höchstens " + keep.toPlainString() + " $; nichts gesendet.");
         return;
      }

      if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
         mc.field_1724.field_3944.method_45730("pay Gameluchs " + payment.toPlainString());
         this.info(payment.toPlainString() + " $ an Gameluchs gesendet; " + keep.toPlainString() + " $ bleiben.");
      }
   }

   private void info(String message) {
      if (this.chatInfo.get() && mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("[Nightfall] AutoPay: " + message), false);
      }
   }
}
