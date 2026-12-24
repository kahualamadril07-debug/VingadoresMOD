package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Stub fiel de net.minecraftforge.event.ForgeEventFactory (1.7.10). */
public class ForgeEventFactory {
   public static boolean onEntitySpawn(Entity entity, Level world, double x, double y, double z) { return false; }
   public static boolean onPlayerSpawn(Entity player, Level world, float x, float y, float z) { return false; }
   public static boolean onPlayerWakeup(net.minecraft.world.entity.player.Player p, boolean wakeImmediately, boolean updateWorld) { return false; }
   public static float getItemSmeltingExperience(Object stack) { return 0.0F; }
   public static void onPlayerCrafting(net.minecraft.world.entity.player.Player player, Object stack, Object matrix) { }
   public static boolean onProjectileImpact(Object entity, Object hit) { return false; }
   public static boolean canEntityDespawn(Entity entity) { return true; }
}
