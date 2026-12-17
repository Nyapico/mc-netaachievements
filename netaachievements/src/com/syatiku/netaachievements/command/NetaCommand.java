package com.syatiku.netaachievements.command;

import com.syatiku.netaachievements.Achievement;
import com.syatiku.netaachievements.AchievementManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public class NetaCommand implements TabExecutor {
   private static final String PERM_ADMIN = "neta.admin";
   private final AchievementManager manager;

   public NetaCommand(AchievementManager var1) {
      this.manager = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length == 0 || var4[0].equalsIgnoreCase("list")) {
         this.handleList(var1);
         return true;
      } else if (!var4[0].equalsIgnoreCase("admin")) {
         this.sendUsage(var1);
         return true;
      } else if (!var1.hasPermission("neta.admin")) {
         var1.sendMessage(ChatColor.RED + "この操作を行う権限がありません。");
         return true;
      } else {
         this.handleAdmin(var1, var4);
         return true;
      }
   }

   private void handleList(CommandSender var1) {
      SimpleDateFormat var2 = new SimpleDateFormat("yyyy-MM-dd HH:mm");
      int var3 = 0;
      // 逆コンパイルで型引数が落ちていたので復元した（元は ArrayList<String>）
      ArrayList<String> var4 = new ArrayList<>();

      for (Achievement var8 : Achievement.values()) {
         AchievementManager.UnlockRecord var9 = this.manager.getRecord(var8);
         if (var9 != null) {
            var3++;
            var4.add(
               ChatColor.AQUA
                  + "「"
                  + this.manager.getDisplayName(var8)
                  + "」"
                  + ChatColor.RESET
                  + " "
                  + ChatColor.YELLOW
                  + var9.playerName
                  + ChatColor.RESET
                  + " ("
                  + var2.format(new Date(var9.epochMillis))
                  + ")"
            );
         }
      }

      var1.sendMessage(ChatColor.GOLD + "=== ネタ実績 達成一覧 ===");
      if (var3 == 0) {
         var1.sendMessage(ChatColor.GRAY + "まだ誰も達成していません…");
      } else {
         for (String var11 : var4) {
            var1.sendMessage(var11);
         }
      }

      var1.sendMessage(ChatColor.GRAY + "達成状況: " + var3 + " / ?? 個");
   }

   private void handleAdmin(CommandSender var1, String[] var2) {
      if (var2.length < 2) {
         this.sendAdminUsage(var1);
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         switch (var3) {
            case "list":
               this.handleAdminList(var1);
               break;
            case "grant":
               this.handleAdminGrant(var1, var2);
               break;
            case "revoke":
               this.handleAdminRevoke(var1, var2);
               break;
            case "counter":
               this.handleAdminCounter(var1, var2);
               break;
            default:
               this.sendAdminUsage(var1);
         }
      }
   }

   private void handleAdminList(CommandSender var1) {
      var1.sendMessage(ChatColor.GOLD + "=== ネタ実績 全件（管理者用） ===");

      for (Achievement var5 : Achievement.values()) {
         AchievementManager.UnlockRecord var6 = this.manager.getRecord(var5);
         String var7 = var6 != null ? ChatColor.GREEN + var6.playerName : ChatColor.GRAY + "未達成";
         var1.sendMessage(
            ChatColor.WHITE
               + var5.getId()
               + ChatColor.RESET
               + " / "
               + this.manager.getDisplayName(var5)
               + " / "
               + var7
               + ChatColor.RESET
               + " / enabled="
               + this.manager.isEnabled(var5)
         );
      }
   }

   private void handleAdminGrant(CommandSender var1, String[] var2) {
      if (var2.length < 4) {
         var1.sendMessage(ChatColor.RED + "使い方: /neta admin grant <実績ID> <プレイヤー>");
      } else {
         Achievement var3 = Achievement.byId(var2[2]);
         if (var3 == null) {
            var1.sendMessage(ChatColor.RED + "不明な実績ID: " + var2[2]);
         } else {
            Player var4 = Bukkit.getPlayerExact(var2[3]);
            if (var4 == null) {
               var1.sendMessage(ChatColor.RED + "オンラインではないプレイヤーです: " + var2[3]);
            } else if (this.manager.isUnlocked(var3)) {
               var1.sendMessage(ChatColor.RED + "既に達成済みの実績です: " + var3.getId());
            } else {
               this.manager.grant(var3, var4);
               var1.sendMessage(ChatColor.GREEN + var3.getId() + " を " + var4.getName() + " に付与しました。");
               if (!this.manager.isEnabled(var3)) {
                  var1.sendMessage(ChatColor.YELLOW + "警告: この実績は config で無効化されています。");
               }
            }
         }
      }
   }

   private void handleAdminCounter(CommandSender var1, String[] var2) {
      if (var2.length < 3) {
         var1.sendMessage(ChatColor.RED + "使い方: /neta admin counter <key> [value]");
      } else {
         // 逆コンパイルで Object に落ちていたが、var2 は String[] なので String が正しい
         String var3 = var2[2];
         if (var2.length == 3) {
            var1.sendMessage(ChatColor.AQUA + var3 + ChatColor.RESET + " = " + this.manager.getCounter(var3));
         } else {
            long var4;
            try {
               var4 = Long.parseLong(var2[3]);
            } catch (NumberFormatException var7) {
               var1.sendMessage(ChatColor.RED + "value は整数で指定してください: " + var2[3]);
               return;
            }

            this.manager.setCounter(var3, var4);
            var1.sendMessage(ChatColor.GREEN + var3 + " を " + var4 + " に設定しました。");
         }
      }
   }

   private void handleAdminRevoke(CommandSender var1, String[] var2) {
      if (var2.length < 3) {
         var1.sendMessage(ChatColor.RED + "使い方: /neta admin revoke <実績ID>");
      } else {
         Achievement var3 = Achievement.byId(var2[2]);
         if (var3 == null) {
            var1.sendMessage(ChatColor.RED + "不明な実績ID: " + var2[2]);
         } else {
            if (this.manager.revoke(var3)) {
               var1.sendMessage(ChatColor.GREEN + var3.getId() + " の達成記録を取り消しました。");
            } else {
               var1.sendMessage(ChatColor.RED + "その実績は未達成です: " + var3.getId());
            }
         }
      }
   }

   private void sendUsage(CommandSender var1) {
      var1.sendMessage(ChatColor.RED + "使い方: /neta [list]" + (var1.hasPermission("neta.admin") ? " | /neta admin <list|grant|revoke|counter> ..." : ""));
   }

   private void sendAdminUsage(CommandSender var1) {
      var1.sendMessage(ChatColor.RED + "使い方: /neta admin <list|grant <id> <player>|revoke <id>|counter <key> [value]>");
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      ArrayList var5 = new ArrayList();
      if (var4.length == 1) {
         var5.add("list");
         if (var1.hasPermission("neta.admin")) {
            var5.add("admin");
         }

         return this.filter(var5, var4[0]);
      } else {
         if (var4.length >= 2 && var4[0].equalsIgnoreCase("admin") && var1.hasPermission("neta.admin")) {
            if (var4.length == 2) {
               var5.add("list");
               var5.add("grant");
               var5.add("revoke");
               var5.add("counter");
               return this.filter(var5, var4[1]);
            }

            if (var4.length == 3 && (var4[1].equalsIgnoreCase("grant") || var4[1].equalsIgnoreCase("revoke"))) {
               for (Achievement var9 : Achievement.values()) {
                  var5.add(var9.getId());
               }

               return this.filter(var5, var4[2]);
            }

            if (var4.length == 3 && var4[1].equalsIgnoreCase("counter")) {
               var5.add("total_deaths");
               var5.add("fall_deaths");
               return this.filter(var5, var4[2]);
            }

            if (var4.length == 4 && var4[1].equalsIgnoreCase("grant")) {
               for (Player var7 : Bukkit.getOnlinePlayers()) {
                  var5.add(var7.getName());
               }

               return this.filter(var5, var4[3]);
            }
         }

         return var5;
      }
   }

   private List<String> filter(List<String> var1, String var2) {
      ArrayList var3 = new ArrayList();
      String var4 = var2.toLowerCase(Locale.ROOT);

      for (String var6 : var1) {
         if (var6.toLowerCase(Locale.ROOT).startsWith(var4)) {
            var3.add(var6);
         }
      }

      return var3;
   }
}
