package com.syatiku.netaachievements.listener;

import com.syatiku.netaachievements.Achievement;
import com.syatiku.netaachievements.AchievementManager;
import org.bukkit.World.Environment;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {
   private final AchievementManager manager;

   public DeathListener(AchievementManager var1) {
      this.manager = var1;
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onPlayerDeath(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      long var3 = this.manager.incrementCounter("total_deaths");
      if (var3 == 100L) {
         this.manager.tryUnlock(Achievement.DEATH_100, var2);
      }

      EntityDamageEvent var5 = var2.getLastDamageCause();
      if (var5 != null && !var5.isCancelled()) {
         switch (var5.getCause()) {
            case LAVA:
               this.manager.tryUnlock(Achievement.FIRST_LAVA_BATH, var2);
               break;
            case FALL:
               this.manager.tryUnlock(Achievement.FIRST_FALL_DEATH, var2);
               long var10 = this.manager.incrementCounter("fall_deaths");
               if (var10 == 100L) {
                  this.manager.tryUnlock(Achievement.FALL_DEATH_100, var2);
               }
               break;
            case DROWNING:
               this.manager.tryUnlock(Achievement.FIRST_DROWN, var2);
               break;
            case STARVATION:
               this.manager.tryUnlock(Achievement.FIRST_STARVE, var2);
               break;
            case CONTACT:
               this.manager.tryUnlock(Achievement.FIRST_CACTUS, var2);
               break;
            case VOID:
               this.manager.tryUnlock(Achievement.FIRST_VOID, var2);
               break;
            case FLY_INTO_WALL:
               this.manager.tryUnlock(Achievement.FIRST_ELYTRA_CRASH, var2);
               break;
            case FALLING_BLOCK:
               this.manager.tryUnlock(Achievement.FIRST_ANVIL, var2);
               break;
            case BLOCK_EXPLOSION:
               Environment var9 = var2.getWorld().getEnvironment();
               if (var9 == Environment.NETHER || var9 == Environment.THE_END) {
                  this.manager.tryUnlock(Achievement.FIRST_BED_BOOM, var2);
               }
               break;
            case ENTITY_EXPLOSION:
               if (var5 instanceof EntityDamageByEntityEvent) {
                  Entity var8 = ((EntityDamageByEntityEvent)var5).getDamager();
                  if (var8 instanceof TNTPrimed) {
                     Entity var7 = ((TNTPrimed)var8).getSource();
                     if (var7 != null && var7.getUniqueId().equals(var2.getUniqueId())) {
                        this.manager.tryUnlock(Achievement.FIRST_OWN_TNT, var2);
                     }
                  } else if (var8 instanceof Creeper) {
                     this.manager.tryUnlock(Achievement.FIRST_CREEPER, var2);
                  }
               }
               break;
            case ENTITY_ATTACK:
               if (var5 instanceof EntityDamageByEntityEvent) {
                  Entity var6 = ((EntityDamageByEntityEvent)var5).getDamager();
                  if (var6.getType() == EntityType.ZOMBIE) {
                     this.manager.tryUnlock(Achievement.FIRST_ZOMBIE, var2);
                  } else if (var6.getType() == EntityType.ENDERMAN) {
                     this.manager.tryUnlock(Achievement.FIRST_ENDERMAN, var2);
                  }
               }
         }
      }
   }
}
