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
   private static final String AMOUNT = "([0-9][0-9,]*(?:\\.[0-9]{1,2})?)";
   private static final Pattern[] BALANCE_PATTERNS = new Pattern[] {
      // Standard server output: "Balance: $1,234.56" / "Money: 500"
      Pattern.compile("(?i)\\b(?:balance|money|guthaben|kontostand)\\b[^0-9$€]{0,48}[$€]?\\s*" + AMOUNT),
      // Player-labelled output: "Steve's money: $500" / "Steve money is 500"
      Pattern.compile("(?i)\\b[A-Za-z0-9_]{1,16}(?:['’]s|s')\\s+(?:current\\s+)?(?:money|balance|guthaben|kontostand)\\b\\s*(?:(?:is|equals)\\s*)?[:=]?\\s*[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b[A-Za-z0-9_]{1,16}\\s+(?:money|balance|guthaben|kontostand)\\b\\s*(?:(?:is|equals)\\s*)?[:=]?\\s*[$€]?\\s*" + AMOUNT),
      // Named balance output: "Money of Steve: 500" / "Balance for Steve = 500"
      Pattern.compile("(?i)\\b(?:money|balance|guthaben|kontostand)\\s+(?:of|for|von|für)\\s+[A-Za-z0-9_]{1,16}\\s*(?:is|:|=)?\\s*[$€]?\\s*" + AMOUNT),
      // Account-style output: "Your wallet contains $500" / "Your account: 500"
      Pattern.compile("(?i)\\b(?:your|dein)\\s+(?:wallet|account|konto|purse)\\b[^0-9$€]{0,32}[$€]?\\s*" + AMOUNT),
      // Common command reply: "You have $500"
      Pattern.compile("(?i)\\b(?:you|du)\\s+(?:currently\\s+|derzeit\\s+)?(?:have|hast)\\s+[$€]\\s*" + AMOUNT)
   };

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

      // Remove Minecraft formatting codes before checking the server response.
      String message = raw.replaceAll("(?i)§[0-9A-FK-OR]", "");
      String amount = null;
      for (Pattern pattern : BALANCE_PATTERNS) {
         Matcher matcher = pattern.matcher(message);
         if (matcher.find()) {
            amount = matcher.group(1);
            break;
         }
      }
      if (amount == null) {
         return;
      }

      BigDecimal balance;
      try {
         balance = parseAmount(amount).setScale(2, RoundingMode.DOWN);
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

   /** Accepts both 1,234.56 and 1.234,56, plus either separator alone. */
   private static BigDecimal parseAmount(String input) {
      String value = input.trim();
      int comma = value.lastIndexOf(',');
      int dot = value.lastIndexOf('.');
      if (comma >= 0 && dot >= 0) {
         char decimalSeparator = comma > dot ? ',' : '.';
         char groupingSeparator = decimalSeparator == ',' ? '.' : ',';
         value = value.replace(String.valueOf(groupingSeparator), "");
         if (decimalSeparator == ',') value = value.replace(',', '.');
      } else if (comma >= 0 || dot >= 0) {
         char separator = comma >= 0 ? ',' : '.';
         int last = value.lastIndexOf(separator);
         int digitsAfter = value.length() - last - 1;
         if (digitsAfter == 1 || digitsAfter == 2) {
            value = value.substring(0, last).replace(String.valueOf(separator), "") + "."
               + value.substring(last + 1);
         } else {
            value = value.replace(String.valueOf(separator), "");
         }
      }
      return new BigDecimal(value);
   }

   private void info(String message) {
      if (this.chatInfo.get() && mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("[Nightfall] AutoPay: " + message), false);
      }
   }
}
