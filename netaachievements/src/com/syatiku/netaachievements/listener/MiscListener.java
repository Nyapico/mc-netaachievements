package com.syatiku.netaachievements.listener;

import com.syatiku.netaachievements.Achievement;
import com.syatiku.netaachievements.AchievementManager;
import java.time.LocalTime;
import java.time.ZoneId;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerJoinEvent;

public class MiscListener implements Listener {
   private static final ZoneId JST = ZoneId.of("Asia/Tokyo");
   private final AchievementManager manager;

   public MiscListener(AchievementManager var1) {
      this.manager = var1;
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEntityDamage(EntityDamageEvent var1) {
      if (var1.getCause() == DamageCause.LIGHTNING) {
         Entity var2 = var1.getEntity();
         if (var2 instanceof Player) {
            this.manager.tryUnlock(Achievement.FIRST_LIGHTNING, (Player)var2);
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEntityDeath(EntityDeathEvent var1) {
      LivingEntity var2 = var1.getEntity();
      if (var2 instanceof Tameable var3) {
         if (var3.isTamed()) {
            Player var4 = var2.getKiller();
            if (var4 != null) {
               if (var4.getUniqueId().equals(var3.getOwnerUniqueId())) {
                  this.manager.tryUnlock(Achievement.FIRST_KILL_OWN_PET, var4);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEntityDamageByEntity(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Villager) {
         if (var1.getDamager() instanceof Player) {
            this.manager.tryUnlock(Achievement.FIRST_VILLAGER_PUNCH, (Player)var1.getDamager());
         }
      }
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent var1) {
      int var2 = LocalTime.now(JST).getHour();
      if (var2 == 3) {
         this.manager.tryUnlock(Achievement.FIRST_MIDNIGHT_LOGIN, var1.getPlayer());
      }
   }
}
