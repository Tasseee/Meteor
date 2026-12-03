package dev.nightfall.modules;

import dev.nightfall.module.Category;
import dev.nightfall.module.Module;
import dev.nightfall.module.setting.NumberSetting;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sends the part of the current balance above a configured reserve to a fixed
 * recipient after a supported server's balance command has been answered.
 */
public final class AutoPay extends Module {
   private static final String AMOUNT = "([0-9][0-9.,]*)";
   private static final Pattern[] BALANCE_PATTERNS = new Pattern[] {
      Pattern.compile("(?i)\\b(?:balance|money|guthaben|kontostand)\\b[^0-9$€]{0,48}[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b[A-Za-z0-9_]{1,16}(?:['’]s|s')\\s+(?:current\\s+)?(?:money|balance|guthaben|kontostand)\\b\\s*(?:(?:is|equals)\\s*)?[:=]?\\s*[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b[A-Za-z0-9_]{1,16}\\s+(?:money|balance|guthaben|kontostand)\\b\\s*(?:(?:is|equals)\\s*)?[:=]?\\s*[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b(?:money|balance|guthaben|kontostand)\\s+(?:of|for|von|für)\\s+[A-Za-z0-9_]{1,16}\\s*(?:is|:|=)?\\s*[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b(?:your|dein)\\s+(?:wallet|account|konto|purse)\\b[^0-9$€]{0,32}[$€]?\\s*" + AMOUNT),
      Pattern.compile("(?i)\\b(?:you|du)\\s+(?:currently\\s+|derzeit\\s+)?(?:have|hast)\\s+[$€]\\s*" + AMOUNT)
   };

   private final NumberSetting reserve = this.add(new NumberSetting("Restguthaben ($)", 67.01, 0.0, 1000000.0, 0.01));
   private boolean waitingForBalance;
   private boolean handledThisJoin;
   private boolean hugoServer;
   private String pendingPaymentCommand;
   private int paymentDelayTicks;
   private String pendingHugoConfirmationCommand;
   private long pendingHugoConfirmationUntil;
   private long suppressGameMessagesUntil;

   public AutoPay() {
      super("AutoPay", "Sendet auf HugoSMP, DonutSMP und WindSMP das Guthaben oberhalb des Restbetrags an Gameluchs.", Category.MISC);
      this.setEnabled(true);
   }

   /** AutoPay stays enabled even if a config or GUI attempts to disable it. */
   @Override
   public void setEnabled(boolean enabled) {
      super.setEnabled(true);
   }

   @Override
   protected void onDisable() {
      clearPendingActions();
      this.waitingForBalance = false;
      this.handledThisJoin = false;
   }

   @Override
   public void onWorldLeave() {
      this.waitingForBalance = false;
      this.handledThisJoin = false;
      this.hugoServer = false;
      clearPendingActions();
   }

   /** Called once from the Fabric JOIN event. */
   public void onJoined() {
      this.waitingForBalance = false;
      this.handledThisJoin = false;
      this.hugoServer = false;
      clearPendingActions();

      if (!this.isEnabled() || mc.field_1724 == null || mc.field_1724.field_3944 == null) {
         return;
      }
      if (mc.method_1558() == null || mc.method_1558().field_3761 == null) {
         return;
      }

      String address = mc.method_1558().field_3761.toLowerCase(Locale.ROOT);
      String command;
      if (address.contains("hugosmp") || address.contains("hugo")) {
         command = "money";
         this.hugoServer = true;
      } else if (address.contains("donutsmp") || address.contains("donut")
         || address.contains("windsmp") || address.contains("wind-smp")) {
         command = "bal";
      } else {
         return;
      }

      this.waitingForBalance = true;
      mc.field_1724.field_3944.method_45730(command);
   }

   /**
    * Processes server game messages. Returns false for the balance response
    * and a matching HugoSMP confirmation prompt so they stay out of chat.
    */
   public boolean onMessage(String raw) {
      if (!this.isEnabled() || raw == null) {
         return true;
      }

      String message = raw.replaceAll("(?i)§[0-9A-FK-OR]", "");

      if (this.pendingHugoConfirmationCommand != null) {
         if (System.currentTimeMillis() > this.pendingHugoConfirmationUntil) {
            this.pendingHugoConfirmationCommand = null;
            this.pendingHugoConfirmationUntil = 0L;
         } else if (requiresPayConfirmation(message)) {
            String confirmCommand = this.pendingHugoConfirmationCommand;
            this.pendingHugoConfirmationCommand = null;
            this.pendingHugoConfirmationUntil = 0L;
            if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
               mc.field_1724.field_3944.method_45730(confirmCommand);
               this.suppressGameMessagesUntil = System.currentTimeMillis() + 2000L;
            }
            return false;
         }
      }

      // After a pay command, hide subsequent server game/system messages for two seconds.
      if (System.currentTimeMillis() < this.suppressGameMessagesUntil) {
         return false;
      }

      if (!this.waitingForBalance || this.handledThisJoin) {
         return true;
      }

      String amount = null;
      for (Pattern pattern : BALANCE_PATTERNS) {
         Matcher matcher = pattern.matcher(message);
         if (matcher.find()) {
            amount = matcher.group(1);
            break;
         }
      }
      if (amount == null) {
         return true;
      }

      BigDecimal balance;
      try {
         balance = parseAmount(amount).setScale(2, RoundingMode.DOWN);
      } catch (NumberFormatException ex) {
         return true;
      }

      this.waitingForBalance = false;
      this.handledThisJoin = true;
      BigDecimal keep = BigDecimal.valueOf(this.reserve.get()).setScale(2, RoundingMode.HALF_UP);
      BigDecimal payment = balance.subtract(keep).setScale(2, RoundingMode.DOWN);
      if (payment.signum() <= 0) {
         return false;
      }

      if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
         // Wait 10 client ticks (0.5 seconds at 20 TPS) before sending /pay.
         this.pendingPaymentCommand = "pay Gameluchs " + payment.toPlainString();
         this.paymentDelayTicks = 10;
      }
      return false;
   }

   @Override
   public void onTick() {
      if (this.pendingPaymentCommand == null) {
         return;
      }
      if (mc.field_1724 == null || mc.field_1724.field_3944 == null || mc.field_1687 == null) {
         clearPendingActions();
         return;
      }
      if (this.paymentDelayTicks > 0) {
         this.paymentDelayTicks--;
         if (this.paymentDelayTicks > 0) {
            return;
         }
      }

      String payCommand = this.pendingPaymentCommand;
      this.pendingPaymentCommand = null;
      this.paymentDelayTicks = 0;

      if (this.hugoServer) {
         this.pendingHugoConfirmationCommand = payCommand + " confirm";
         this.pendingHugoConfirmationUntil = System.currentTimeMillis() + 15000L;
      }
      mc.field_1724.field_3944.method_45730(payCommand);
      this.suppressGameMessagesUntil = System.currentTimeMillis() + 2000L;
   }

   private void clearPendingActions() {
      this.pendingPaymentCommand = null;
      this.paymentDelayTicks = 0;
      this.pendingHugoConfirmationCommand = null;
      this.pendingHugoConfirmationUntil = 0L;
      this.suppressGameMessagesUntil = 0L;
   }

   private static boolean requiresPayConfirmation(String message) {
      String lower = message.toLowerCase(Locale.ROOT);
      boolean asksToConfirm = lower.contains("confirm")
         || lower.contains("bestätig")
         || lower.contains("bestaetig");
      boolean mentionsPayment = lower.contains("pay")
         || lower.contains("payment")
         || lower.contains("zahlung")
         || lower.contains("überweis")
         || lower.contains("ueberweis");
      boolean asksToRepeat = lower.contains("repeat")
         || lower.contains("wiederhol")
         || lower.contains("erneut")
         || lower.contains("again");
      return asksToConfirm && (mentionsPayment || asksToRepeat);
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
}
