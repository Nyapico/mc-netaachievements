package com.syatiku.netaachievements;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class AchievementManager {
   private final NetaAchievementsPlugin plugin;
   private final Map<String, AchievementManager.UnlockRecord> unlocked = new LinkedHashMap<>();
   private final Map<String, Long> counters = new LinkedHashMap<>();
   private File dataFile;
   private boolean loadFailed = false;
   private boolean saveSuppressed = false;
   private boolean saveScheduled = false;

   public AchievementManager(NetaAchievementsPlugin var1) {
      this.plugin = var1;
   }

   public void load() {
      this.dataFile = new File(this.plugin.getDataFolder(), "data.yml");
      if (this.dataFile.exists()) {
         YamlConfiguration var1 = new YamlConfiguration();

         try (FileReader var2 = new FileReader(this.dataFile, StandardCharsets.UTF_8)) {
            var1.load(var2);
         } catch (IOException | InvalidConfigurationException var14) {
            this.loadFailed = true;
            this.plugin.getLogger().log(Level.SEVERE, "data.yml の読み込みに失敗しました（破損の可能性）。退避を試みます。", var14);
            File var3 = new File(this.plugin.getDataFolder(), "data.yml.broken-" + System.currentTimeMillis());
            if (this.dataFile.renameTo(var3)) {
               this.plugin.getLogger().severe("破損した data.yml を " + var3.getName() + " に退避しました。以降は新規ファイルとして扱います。");
            } else {
               this.saveSuppressed = true;
               this.plugin.getLogger().severe("破損した data.yml の退避に失敗しました。事故上書きを避けるため、以降の自動保存を抑止します。");
            }

            return;
         }

         ConfigurationSection var15 = var1.getConfigurationSection("unlocked");
         if (var15 != null) {
            for (String var4 : var15.getKeys(false)) {
               ConfigurationSection var5 = var15.getConfigurationSection(var4);
               if (var5 != null) {
                  String var6 = var5.getString("uuid");
                  String var7 = var5.getString("name");
                  long var8 = var5.getLong("time");
                  if (var6 != null && var7 != null) {
                     try {
                        this.unlocked.put(var4, new AchievementManager.UnlockRecord(UUID.fromString(var6), var7, var8));
                     } catch (IllegalArgumentException var12) {
                        this.plugin.getLogger().warning("data.yml の unlocked." + var4 + ".uuid が不正: " + var6);
                     }
                  }
               }
            }
         }

         ConfigurationSection var17 = var1.getConfigurationSection("counters");
         if (var17 != null) {
            for (String var19 : var17.getKeys(false)) {
               this.counters.put(var19, var17.getLong(var19));
            }
         }
      }
   }

   private synchronized void requestSave() {
      if (!this.plugin.isEnabled()) {
         this.save();
      } else if (!this.saveScheduled) {
         this.saveScheduled = true;
         Bukkit.getScheduler().runTask(this.plugin, () -> {
            synchronized (this) {
               this.saveScheduled = false;
            }

            this.save();
         });
      }
   }

   public synchronized void save() {
      if (this.saveSuppressed) {
         this.plugin.getLogger().warning("data.yml の自動保存は抑止されています（破損ファイルの退避に失敗したため）。手動で確認してください。");
      } else {
         YamlConfiguration var1 = new YamlConfiguration();

         for (Entry var3 : this.unlocked.entrySet()) {
            String var4 = "unlocked." + (String)var3.getKey() + ".";
            AchievementManager.UnlockRecord var5 = (AchievementManager.UnlockRecord)var3.getValue();
            var1.set(var4 + "uuid", var5.uuid.toString());
            var1.set(var4 + "name", var5.playerName);
            var1.set(var4 + "time", var5.epochMillis);
         }

         for (Entry var10 : this.counters.entrySet()) {
            var1.set("counters." + (String)var10.getKey(), var10.getValue());
         }

         try {
            if (this.dataFile == null) {
               this.dataFile = new File(this.plugin.getDataFolder(), "data.yml");
            }

            if (!this.plugin.getDataFolder().exists()) {
               this.plugin.getDataFolder().mkdirs();
            }

            File var9 = new File(this.plugin.getDataFolder(), "data.yml.tmp");
            var1.save(var9);

            try {
               Files.move(var9.toPath(), this.dataFile.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var6) {
               Files.move(var9.toPath(), this.dataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (IOException var7) {
            this.plugin.getLogger().log(Level.WARNING, "data.yml の保存に失敗しました", var7);
         }
      }
   }

   public boolean isEnabled(Achievement var1) {
      return this.plugin.getConfig().getBoolean("achievements." + var1.getId() + ".enabled", true);
   }

   public String getDisplayName(Achievement var1) {
      String var2 = this.plugin.getConfig().getString("achievements." + var1.getId() + ".name");
      return var2 != null && !var2.isEmpty() ? var2 : var1.getDefaultName();
   }

   public synchronized boolean isUnlocked(Achievement var1) {
      return this.unlocked.containsKey(var1.getId());
   }

   public synchronized void tryUnlock(Achievement var1, Player var2) {
      if (this.isEnabled(var1) && !this.isUnlocked(var1)) {
         this.unlocked.put(var1.getId(), new AchievementManager.UnlockRecord(var2.getUniqueId(), var2.getName(), System.currentTimeMillis()));
         this.requestSave();
         this.broadcast(var1, var2);
      }
   }

   public synchronized long incrementCounter(String var1) {
      long var2 = this.counters.getOrDefault(var1, 0L) + 1L;
      this.counters.put(var1, var2);
      this.requestSave();
      return var2;
   }

   public synchronized long getCounter(String var1) {
      return this.counters.getOrDefault(var1, 0L);
   }

   public synchronized void setCounter(String var1, long var2) {
      this.counters.put(var1, var2);
      this.requestSave();
   }

   public synchronized boolean grant(Achievement var1, Player var2) {
      if (this.isUnlocked(var1)) {
         return false;
      }

      this.unlocked.put(var1.getId(), new AchievementManager.UnlockRecord(var2.getUniqueId(), var2.getName(), System.currentTimeMillis()));
      this.requestSave();
      this.broadcast(var1, var2);
      return true;
   }

   public synchronized boolean revoke(Achievement var1) {
      if (this.unlocked.remove(var1.getId()) == null) {
         return false;
      }

      this.requestSave();
      return true;
   }

   public synchronized AchievementManager.UnlockRecord getRecord(Achievement var1) {
      return this.unlocked.get(var1.getId());
   }

   private void broadcast(Achievement var1, Player var2) {
      try {
         String var3 = this.plugin.getConfig().getString("broadcast-format", "<gold>[実績達成]</gold> <yellow>{player}</yellow> が <aqua>「{name}」</aqua> を達成しました！");
         String var4 = var3.replace("{player}", var2.getName()).replace("{name}", this.getDisplayName(var1));

         Object var5;
         try {
            var5 = MiniMessage.miniMessage().deserialize(var4);
         } catch (RuntimeException var8) {
            this.plugin.getLogger().log(Level.WARNING, "broadcast-format のMiniMessage解析に失敗しました。フォールバック放送します。", var8);
            var5 = Component.text("[実績達成] " + var2.getName() + " が「" + this.getDisplayName(var1) + "」を達成しました！");
         }

         Bukkit.broadcast((Component)var5);

         for (Player var7 : Bukkit.getOnlinePlayers()) {
            var7.playSound(var7.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
         }
      } catch (RuntimeException var9) {
         this.plugin.getLogger().log(Level.WARNING, "実績達成の放送に失敗しました（記録自体は成功しています）", var9);
      }
   }

   public static class UnlockRecord {
      public final UUID uuid;
      public final String playerName;
      public final long epochMillis;

      public UnlockRecord(UUID var1, String var2, long var3) {
         this.uuid = var1;
         this.playerName = var2;
         this.epochMillis = var3;
      }
   }
}
