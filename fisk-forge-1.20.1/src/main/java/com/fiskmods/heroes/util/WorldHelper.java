package com.fiskmods.heroes.util;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.world.ModDimensions;
import java.util.List;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityGolem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.level.Level;

public class WorldHelper {
   public WorldHelper() {
   }

   public static boolean hasAtmosphere(Level world) {
      return world.provider.dimensionId != ModDimensions.QUANTUM_REALM_ID && world.provider.dimensionId != ModDimensions.MOON_ID;
   }

   public static boolean hasAtmosphere(Entity entity) {
      return entity.dimension != ModDimensions.QUANTUM_REALM_ID && entity.dimension != ModDimensions.MOON_ID;
   }

   public static float getGravityFactor(Level world) {
      int id = world.provider.dimensionId;
      return id == ModDimensions.QUANTUM_REALM_ID ? 0.25F : (id == ModDimensions.MOON_ID ? 0.2F : 1.0F);
   }

   public static float getGravityFactor(Entity entity) {
      return entity instanceof Player && ((Player)entity).capabilities.isFlying ? 1.0F : getGravityFactor(entity.worldObj);
   }

   public static float getExtraGravity(Level world) {
      float factor = getGravityFactor(world);
      return 0.08F - 0.08F * factor;
   }

   public static float getExtraGravity(Entity entity) {
      return entity instanceof Player && ((Player)entity).capabilities.isFlying ? 0.0F : getExtraGravity(entity.worldObj);
   }

   public static boolean canBreatheInSpace(LivingEntity entity, HeroIteration iter) {
      return entity.isEntityUndead()
         || entity instanceof AbstractGolem
         || entity instanceof INonBreathing
         || entity.isPotionActive(SHPotions.spaceBreathing)
         || Hero.Property.BREATHE_SPACE.test(entity, iter);
   }

   public static List<AABB> getCollidingBoundingBoxes(Entity entity, AABB aabb) {
      return Vars.INTANGIBLE.get(entity) ? ASMHooks.getCollidingBoundingBoxes(entity, aabb) : entity.worldObj.getCollidingBoundingBoxes(entity, aabb);
   }
}
