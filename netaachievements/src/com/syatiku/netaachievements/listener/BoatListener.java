package com.syatiku.netaachievements.listener;

import com.syatiku.netaachievements.Achievement;
import com.syatiku.netaachievements.AchievementManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.Boat;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;

public class BoatListener implements Listener {
   private static final double REQUIRED_DISTANCE = 10.0;
   private final AchievementManager manager;
   private final Map<UUID, Double> landDistance = new HashMap<>();

   public BoatListener(AchievementManager var1) {
      this.manager = var1;
   }

   @EventHandler
   public void onVehicleMove(VehicleMoveEvent var1) {
      Vehicle var2 = var1.getVehicle();
      if (var2 instanceof Boat) {
         if (this.manager.isEnabled(Achievement.FIRST_BOAT_LAND)) {
            if (!this.manager.isUnlocked(Achievement.FIRST_BOAT_LAND)) {
               List var3 = var2.getPassengers();
               if (!var3.isEmpty() && var3.get(0) instanceof Player) {
                  Player var4 = (Player)var3.get(0);
                  UUID var5 = var4.getUniqueId();
                  Location var6 = var1.getFrom();
                  Location var7 = var1.getTo();
                  World var8 = var6.getWorld();
                  World var9 = var7.getWorld();
                  if (var8 != null && var9 != null && var8.equals(var9)) {
                     Block var10 = var7.clone().subtract(0.0, 1.0, 0.0).getBlock();
                     Block var11 = var7.getBlock();
                     boolean var12 = var11.isLiquid() || this.isWaterlogged(var11);
                     boolean var13 = var10.isSolid() && !this.isIce(var10.getType()) && !var12;
                     if (!var13) {
                        this.landDistance.remove(var5);
                     } else {
                        double var14 = var7.getX() - var6.getX();
                        double var16 = var7.getZ() - var6.getZ();
                        double var18 = Math.sqrt(var14 * var14 + var16 * var16);
                        double var20 = this.landDistance.getOrDefault(var5, 0.0) + var18;
                        if (var20 >= 10.0) {
                           this.manager.tryUnlock(Achievement.FIRST_BOAT_LAND, var4);
                           this.landDistance.clear();
                        } else {
                           this.landDistance.put(var5, var20);
                        }
                     }
                  } else {
                     this.landDistance.remove(var5);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent var1) {
      this.landDistance.remove(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void onVehicleExit(VehicleExitEvent var1) {
      LivingEntity var2 = var1.getExited();
      if (var2 instanceof Player) {
         this.landDistance.remove(var2.getUniqueId());
      }
   }

   private boolean isIce(Material var1) {
      return var1 == Material.ICE || var1 == Material.PACKED_ICE || var1 == Material.BLUE_ICE || var1 == Material.FROSTED_ICE;
   }

   private boolean isWaterlogged(Block var1) {
      return var1.getBlockData() instanceof Waterlogged var2 && var2.isWaterlogged();
   }
}
