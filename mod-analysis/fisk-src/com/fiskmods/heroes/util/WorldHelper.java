package com.fiskmods.heroes.util;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.world.ModDimensions;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class WorldHelper {
   public WorldHelper() {
   }

   public static boolean hasAtmosphere(World world) {
      return world.field_73011_w.field_76574_g != ModDimensions.QUANTUM_REALM_ID && world.field_73011_w.field_76574_g != ModDimensions.MOON_ID;
   }

   public static boolean hasAtmosphere(Entity entity) {
      return entity.field_71093_bK != ModDimensions.QUANTUM_REALM_ID && entity.field_71093_bK != ModDimensions.MOON_ID;
   }

   public static float getGravityFactor(World world) {
      int id = world.field_73011_w.field_76574_g;
      return id == ModDimensions.QUANTUM_REALM_ID ? 0.25F : (id == ModDimensions.MOON_ID ? 0.2F : 1.0F);
   }

   public static float getGravityFactor(Entity entity) {
      return entity instanceof EntityPlayer && ((EntityPlayer)entity).field_71075_bZ.field_75100_b ? 1.0F : getGravityFactor(entity.field_70170_p);
   }

   public static float getExtraGravity(World world) {
      float factor = getGravityFactor(world);
      return 0.08F - 0.08F * factor;
   }

   public static float getExtraGravity(Entity entity) {
      return entity instanceof EntityPlayer && ((EntityPlayer)entity).field_71075_bZ.field_75100_b ? 0.0F : getExtraGravity(entity.field_70170_p);
   }

   public static boolean canBreatheInSpace(EntityLivingBase entity, HeroIteration iter) {
      return entity.func_70662_br()
         || entity instanceof EntityGolem
         || entity instanceof INonBreathing
         || entity.func_70644_a(SHPotions.spaceBreathing)
         || Hero.Property.BREATHE_SPACE.test(entity, iter);
   }

   public static List<AxisAlignedBB> getCollidingBoundingBoxes(Entity entity, AxisAlignedBB aabb) {
      return Vars.INTANGIBLE.get(entity) ? ASMHooks.getCollidingBoundingBoxes(entity, aabb) : entity.field_70170_p.func_72945_a(entity, aabb);
   }
}
