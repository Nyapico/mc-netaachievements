package com.syatiku.netaachievements;

import com.syatiku.netaachievements.command.NetaCommand;
import com.syatiku.netaachievements.listener.BoatListener;
import com.syatiku.netaachievements.listener.DeathListener;
import com.syatiku.netaachievements.listener.MiscListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class NetaAchievementsPlugin extends JavaPlugin {
   private AchievementManager achievementManager;

   public void onEnable() {
      this.saveDefaultConfig();
      this.achievementManager = new AchievementManager(this);
      this.achievementManager.load();
      this.getServer().getPluginManager().registerEvents(new DeathListener(this.achievementManager), this);
      this.getServer().getPluginManager().registerEvents(new MiscListener(this.achievementManager), this);
      this.getServer().getPluginManager().registerEvents(new BoatListener(this.achievementManager), this);
      NetaCommand var1 = new NetaCommand(this.achievementManager);
      PluginCommand var2 = this.getCommand("neta");
      if (var2 != null) {
         var2.setExecutor(var1);
         var2.setTabCompleter(var1);
      } else {
         this.getLogger().warning("コマンド neta の登録に失敗しました（plugin.yml を確認してください）");
      }

      this.getLogger().info("NetaAchievements が有効化されました。");
   }

   public void onDisable() {
      if (this.achievementManager != null) {
         this.achievementManager.save();
      }
   }

   public AchievementManager getAchievementManager() {
      return this.achievementManager;
   }
}
