package com.fiskmods.heroes.asm;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.entity.projectile.IButtonActivator;
import com.fiskmods.heroes.common.event.EntityRemovedEvent;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.LegacyHeroManager;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierControlledFlight;
import com.fiskmods.heroes.common.hero.modifier.ModifierGliding;
import com.fiskmods.heroes.common.hero.modifier.ModifierSuperSpeed;
import com.fiskmods.heroes.common.hero.modifier.ModifierWallCrawling;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterPerms;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPressurePlate.Sensitivity;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

public class ASMHooks {
   public ASMHooks() {
   }

   public static List targetableEntitiesWithinAABB(EntityCreature owner, Class clazz, AxisAlignedBB aabb, IEntitySelector selector) {
      List<Entity> list = owner.field_70170_p.func_82733_a(clazz, aabb, selector);
      list.removeIf(t -> DataVar.isTracking(t) && SHHelper.isInvisibleToMobs(t, t.func_70068_e(owner)));
      return list;
   }

   public static List getAllowedPressureEntitiesWithinAABB(World world, Class clazz, AxisAlignedBB aabb) {
      List<Entity> list = world.func_94576_a(null, aabb, null);
      list.removeIf(t -> !clazz.isAssignableFrom(t.getClass()) && !(t instanceof EntityTrickArrow));
      return list;
   }

   public static boolean doesEntityNotTriggerPressurePlate(boolean result, Entity entity, Sensitivity sensitivity) {
      return result
         || DataVar.isTracking(entity)
            && (Vars.INTANGIBLE.get(entity) || Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) < 0.125F && entity.field_70143_R < 0.5F);
   }

   public static void unpressPressurePlate(BlockBasePressurePlate block, World world, int x, int y, int z) {
      block.func_149719_a(world, x, y, z);

      for (Entity entity : world.func_72872_a(
         Entity.class,
         AxisAlignedBB.func_72330_a(
            x + block.func_149704_x(),
            y + block.func_149665_z(),
            z + block.func_149706_B(),
            x + block.func_149753_y(),
            y + block.func_149669_A(),
            z + block.func_149693_C()
         )
      )) {
         if (Vars.SCALE.get(entity) <= 0.125F) {
            entity.func_70024_g(0.0, 0.3, 0.0);
            entity.field_70133_I = true;
         }
      }
   }

   public static Class getButtonPressClass(Class result, boolean isWood) {
      return isWood ? result : EntityTrickArrow.class;
   }

   public static boolean isButtonPressed(boolean result, Block block, World world, int x, int y, int z, boolean isWood) {
      if (result) {
         return true;
      }

      AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(
         x + block.func_149704_x(),
         y + block.func_149665_z(),
         z + block.func_149706_B(),
         x + block.func_149753_y(),
         y + block.func_149669_A(),
         z + block.func_149693_C()
      );
      return !world.func_72872_a(IButtonActivator.class, aabb).isEmpty();
   }

   public static EntityPlayer getClosestVulnerablePlayer(Entity entity, double x, double y, double z, double radius) {
      EntityPlayer entityplayer = null;
      double d = -1.0;

      for (Object obj : entity.field_70170_p.field_73010_i) {
         EntityPlayer player = (EntityPlayer)obj;
         if (!player.field_71075_bZ.field_75102_a && player.func_70089_S()) {
            double d1 = player.func_70092_e(x, y, z);
            double d2 = radius;
            if (!SHHelper.isInvisibleToMobs(player, d1)) {
               if (player.func_70093_af()) {
                  d2 *= 0.8;
               }

               if (player.func_82150_aj()) {
                  float f = player.func_82243_bO();
                  if (f < 0.1F) {
                     f = 0.1F;
                  }

                  d2 *= 0.7F * f;
               }

               if ((radius < 0.0 || d1 < d2 * d2) && (d == -1.0 || d1 < d)) {
                  d = d1;
                  entityplayer = player;
               }
            }
         }
      }

      return entityplayer;
   }

   public static float getDrawbackTime(EntityPlayer player) {
      return ArmorAttribute.BOW_DRAWBACK.get(player, 20.0F);
   }

   public static float getStrengthScale(Entity entity) {
      if (DataVar.isTracking(entity)) {
         float scale = Vars.SCALE.get(entity);
         return scale > 1.0F ? (float)Math.pow(scale, 0.3333333333333333) : 1.0F;
      } else {
         return 1.0F;
      }
   }

   public static float getModifiedEntityScale(Entity entity) {
      return Math.max(Vars.SCALE.get(entity), 1.0F);
   }

   public static float getStepDistance(Entity entity, int dist) {
      return dist * getModifiedEntityScale(entity);
   }

   public static boolean shouldProduceSprintParticles(boolean result, Entity entity) {
      return result && Vars.SCALE.get(entity) > 0.2F;
   }

   public static String getPotionParticleName(Entity entity, String baseName) {
      return baseName + "_" + Vars.SCALE.get(entity);
   }

   public static int getArmSwingAnimationEnd(int result, EntityLivingBase entity) {
      if (DataVar.isTracking(entity)) {
         result = (int)(result * (getModifiedEntityScale(entity) / getStrengthScale(entity)));
         if (Vars.SPEEDING.get(entity)) {
            result /= 2;
         }
      }

      return result;
   }

   public static int getHealRate(EntityPlayer player, int rate) {
      Hero hero = HeroTracker.get(player);
      if (hero != null) {
         OptionalDouble o = hero.getEnabledModifiers(player, Modifier.REGENERATION).mapToDouble(t -> t.get(PowerProperty.FACTOR).floatValue()).max();
         return o.isPresent() ? (o.getAsDouble() <= 0.0 ? Integer.MAX_VALUE : MathHelper.func_76143_f(rate / o.getAsDouble())) : rate;
      } else {
         return rate;
      }
   }

   public static void addLiquidCollisionBoxesToList(BlockLiquid block, World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      AxisAlignedBB aabb1 = block.func_149668_a(world, x, y, z);
      if (aabb1 == null
         && block == Blocks.field_150355_j
         && !(world.func_147439_a(x, y + 1, z) instanceof BlockLiquid)
         && HeroTracker.isTracking(entity)
         && entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         if (SpeedsterPerms.WATER_RUN.test(living)) {
            double maxY = 1.0F - BlockLiquid.func_149801_b(world.func_72805_g(x, y, z));
            aabb1 = AxisAlignedBB.func_72330_a(
               x + block.func_149704_x(), y + maxY, z + block.func_149706_B(), x + block.func_149753_y(), y + maxY, z + block.func_149693_C()
            );
         }
      }

      if (aabb1 != null && aabb.func_72326_a(aabb1)) {
         list.add(aabb1);
      }
   }

   public static void addLeafCollisionBoxesToList(BlockLeavesBase block, World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      if (!Vars.SHADOWFORM.get(entity)) {
         AxisAlignedBB aabb1 = block.func_149668_a(world, x, y, z);
         if (aabb1 != null && aabb.func_72326_a(aabb1)) {
            list.add(aabb1);
         }
      }
   }

   public static AxisAlignedBB getBedCollisionBoundingBoxFromPool(BlockBed block, World world, int x, int y, int z) {
      return AxisAlignedBB.func_72330_a(
         x + block.func_149704_x(), y + 0.1875F, z + block.func_149706_B(), x + block.func_149753_y(), y + block.func_149669_A(), z + block.func_149693_C()
      );
   }

   public static boolean ignorePaneCollisionBox(BlockPane block, Entity entity) {
      return block == Blocks.field_150411_aY && DataVar.isTracking(entity) && (Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) <= 0.25F);
   }

   public static boolean addFenceCollisionBoxesToList(BlockFence block, World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      if (!(Vars.SCALE.get(entity) <= 0.25F)) {
         return Vars.SHADOWFORM.get(entity);
      }

      boolean flag = block.func_149826_e(world, x, y, z - 1);
      boolean flag1 = block.func_149826_e(world, x, y, z + 1);
      boolean flag2 = block.func_149826_e(world, x - 1, y, z);
      boolean flag3 = block.func_149826_e(world, x + 1, y, z);
      float f = 0.0625F;
      float minX = f * 6.0F;
      float maxX = f * 10.0F;
      float minZ = f * 6.0F;
      float maxZ = f * 10.0F;
      addCollisionBoxToList(minX, 0.0F, minZ, maxX, 1.0F, maxZ, aabb, list, x, y, z);
      if (flag || flag1) {
         minX = f * 7.0F;
         maxX = f * 9.0F;
         if (flag) {
            minZ = 0.0F;
         }

         if (flag1) {
            maxZ = 1.0F;
         }

         addCollisionBoxToList(minX, f * 6.0F, minZ, maxX, f * 9.0F, maxZ, aabb, list, x, y, z);
         addCollisionBoxToList(minX, f * 12.0F, minZ, maxX, f * 15.0F, maxZ, aabb, list, x, y, z);
      }

      if (flag2 || flag3) {
         minZ = f * 7.0F;
         maxZ = f * 9.0F;
         if (flag2) {
            minX = 0.0F;
         }

         if (flag3) {
            maxX = 1.0F;
         }

         addCollisionBoxToList(minX, f * 6.0F, minZ, maxX, f * 9.0F, maxZ, aabb, list, x, y, z);
         addCollisionBoxToList(minX, f * 12.0F, minZ, maxX, f * 15.0F, maxZ, aabb, list, x, y, z);
      }

      return true;
   }

   public static void addTangibleCollisionBoxesToList(Block block, World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      if (Vars.SCALE.get(entity) <= 0.125F) {
         block.func_149719_a(world, x, y, z);
         AxisAlignedBB aabb1 = AxisAlignedBB.func_72330_a(
            x + block.func_149704_x(),
            y + block.func_149665_z(),
            z + block.func_149706_B(),
            x + block.func_149753_y(),
            y + block.func_149669_A(),
            z + block.func_149693_C()
         );
         if (aabb1 != null && aabb.func_72326_a(aabb1)) {
            list.add(aabb1);
         }
      }
   }

   public static void addCollisionBoxToList(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, AxisAlignedBB mask, List list, int x, int y, int z
   ) {
      AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
      if (aabb != null && mask.func_72326_a(aabb)) {
         list.add(aabb);
      }
   }

   public static void noClipCollide(Entity entity, double offsetX, double offsetY, double offsetZ) {
      boolean flag = DataVar.isTracking(entity) && Vars.INTANGIBLE.get(entity);
      if (!flag) {
         entity.field_70121_D.func_72317_d(offsetX, offsetY, offsetZ);
         entity.field_70165_t = (entity.field_70121_D.field_72340_a + entity.field_70121_D.field_72336_d) / 2.0;
         entity.field_70163_u = entity.field_70121_D.field_72338_b + entity.field_70129_M - entity.field_70139_V;
         entity.field_70161_v = (entity.field_70121_D.field_72339_c + entity.field_70121_D.field_72334_f) / 2.0;
      } else {
         int nextStepDistance = SHReflection.nextStepDistanceField.get(entity);
         entity.field_70170_p.field_72984_F.func_76320_a("move");
         entity.field_70139_V *= 0.4F;
         double d3 = entity.field_70165_t;
         double d4 = entity.field_70163_u;
         double d5 = entity.field_70161_v;
         double d6 = offsetX;
         double d7 = offsetY;
         double d8 = offsetZ;
         AxisAlignedBB axisalignedbb = entity.field_70121_D.func_72329_c();
         boolean flag1 = entity.field_70122_E && entity.func_70093_af() && entity instanceof EntityPlayer;
         if (flag1) {
            double d9 = 0.05;

            while (offsetX != 0.0 && getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72325_c(offsetX, -1.0, 0.0)).isEmpty()) {
               if (offsetX < d9 && offsetX >= -d9) {
                  offsetX = 0.0;
               } else if (offsetX > 0.0) {
                  offsetX -= d9;
               } else {
                  offsetX += d9;
               }

               d6 = offsetX;
            }

            for (; offsetZ != 0.0 && getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72325_c(0.0, -1.0, offsetZ)).isEmpty(); d8 = offsetZ) {
               if (offsetZ < d9 && offsetZ >= -d9) {
                  offsetZ = 0.0;
               } else if (offsetZ > 0.0) {
                  offsetZ -= d9;
               } else {
                  offsetZ += d9;
               }
            }

            while (offsetX != 0.0 && offsetZ != 0.0 && getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72325_c(offsetX, -1.0, offsetZ)).isEmpty()) {
               if (offsetX < d9 && offsetX >= -d9) {
                  offsetX = 0.0;
               } else if (offsetX > 0.0) {
                  offsetX -= d9;
               } else {
                  offsetX += d9;
               }

               if (offsetZ < d9 && offsetZ >= -d9) {
                  offsetZ = 0.0;
               } else if (offsetZ > 0.0) {
                  offsetZ -= d9;
               } else {
                  offsetZ += d9;
               }

               d6 = offsetX;
               d8 = offsetZ;
            }
         }

         List list = getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72321_a(offsetX, offsetY, offsetZ));

         for (Object aList : list) {
            offsetY = ((AxisAlignedBB)aList).func_72323_b(entity.field_70121_D, offsetY);
         }

         entity.field_70121_D.func_72317_d(0.0, offsetY, 0.0);
         if (!entity.field_70135_K && d7 != offsetY) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         boolean flag2 = entity.field_70122_E || d7 != offsetY && d7 < 0.0;

         for (int j = 0; j < list.size(); j++) {
            offsetX = ((AxisAlignedBB)list.get(j)).func_72316_a(entity.field_70121_D, offsetX);
         }

         entity.field_70121_D.func_72317_d(offsetX, 0.0, 0.0);
         if (!entity.field_70135_K && d6 != offsetX) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         for (int var42 = 0; var42 < list.size(); var42++) {
            offsetZ = ((AxisAlignedBB)list.get(var42)).func_72322_c(entity.field_70121_D, offsetZ);
         }

         entity.field_70121_D.func_72317_d(0.0, 0.0, offsetZ);
         if (!entity.field_70135_K && d8 != offsetZ) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         if (entity.field_70138_W > 0.0F && flag2 && (flag1 || entity.field_70139_V < 0.05F) && (d6 != offsetX || d8 != offsetZ)) {
            double d12 = offsetX;
            double d10 = offsetY;
            double d11 = offsetZ;
            offsetX = d6;
            offsetY = entity.field_70138_W;
            offsetZ = d8;
            AxisAlignedBB axisalignedbb1 = entity.field_70121_D.func_72329_c();
            entity.field_70121_D.func_72328_c(axisalignedbb);
            list = getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72321_a(d6, offsetY, d8));

            for (int k = 0; k < list.size(); k++) {
               offsetY = ((AxisAlignedBB)list.get(k)).func_72323_b(entity.field_70121_D, offsetY);
            }

            entity.field_70121_D.func_72317_d(0.0, offsetY, 0.0);
            if (!entity.field_70135_K && d7 != offsetY) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            for (int var45 = 0; var45 < list.size(); var45++) {
               offsetX = ((AxisAlignedBB)list.get(var45)).func_72316_a(entity.field_70121_D, offsetX);
            }

            entity.field_70121_D.func_72317_d(offsetX, 0.0, 0.0);
            if (!entity.field_70135_K && d6 != offsetX) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            for (int var46 = 0; var46 < list.size(); var46++) {
               offsetZ = ((AxisAlignedBB)list.get(var46)).func_72322_c(entity.field_70121_D, offsetZ);
            }

            entity.field_70121_D.func_72317_d(0.0, 0.0, offsetZ);
            if (!entity.field_70135_K && d8 != offsetZ) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            if (!entity.field_70135_K && d7 != offsetY) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            } else {
               offsetY = -entity.field_70138_W;

               for (int var47 = 0; var47 < list.size(); var47++) {
                  offsetY = ((AxisAlignedBB)list.get(var47)).func_72323_b(entity.field_70121_D, offsetY);
               }

               entity.field_70121_D.func_72317_d(0.0, offsetY, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= offsetX * offsetX + offsetZ * offsetZ) {
               offsetX = d12;
               offsetY = d10;
               offsetZ = d11;
               entity.field_70121_D.func_72328_c(axisalignedbb1);
            }
         }

         entity.field_70170_p.field_72984_F.func_76319_b();
         entity.field_70170_p.field_72984_F.func_76320_a("rest");
         entity.field_70165_t = (entity.field_70121_D.field_72340_a + entity.field_70121_D.field_72336_d) / 2.0;
         entity.field_70163_u = entity.field_70121_D.field_72338_b + entity.field_70129_M - entity.field_70139_V;
         entity.field_70161_v = (entity.field_70121_D.field_72339_c + entity.field_70121_D.field_72334_f) / 2.0;
         entity.field_70123_F = d6 != offsetX || d8 != offsetZ;
         entity.field_70124_G = d7 != offsetY;
         entity.field_70122_E = d7 != offsetY && d7 < 0.0;
         entity.field_70132_H = entity.field_70123_F || entity.field_70124_G;
         if (d6 != offsetX) {
            entity.field_70159_w = 0.0;
         }

         if (d7 != offsetY) {
            entity.field_70181_x = 0.0;
         }

         if (d8 != offsetZ) {
            entity.field_70179_y = 0.0;
         }

         double d12 = entity.field_70165_t - d3;
         double d10 = entity.field_70163_u - d4;
         double d11 = entity.field_70161_v - d5;
         if (SHReflection.canTriggerWalking(entity) && !flag1 && entity.field_70154_o == null) {
            int j1 = MathHelper.func_76128_c(entity.field_70165_t);
            int k = MathHelper.func_76128_c(entity.field_70163_u - 0.2 - entity.field_70129_M);
            int l = MathHelper.func_76128_c(entity.field_70161_v);
            Block block = entity.field_70170_p.func_147439_a(j1, k, l);
            int i1 = entity.field_70170_p.func_147439_a(j1, k - 1, l).func_149645_b();
            if (i1 == 11 || i1 == 32 || i1 == 21) {
               block = entity.field_70170_p.func_147439_a(j1, k - 1, l);
            }

            if (block != Blocks.field_150468_ap) {
               d10 = 0.0;
            }

            entity.field_70140_Q = (float)(entity.field_70140_Q + MathHelper.func_76133_a(d12 * d12 + d11 * d11) * 0.6);
            entity.field_82151_R = (float)(entity.field_82151_R + MathHelper.func_76133_a(d12 * d12 + d10 * d10 + d11 * d11) * 0.6);
            if (entity.field_82151_R > nextStepDistance && block.func_149688_o() != Material.field_151579_a) {
               nextStepDistance = (int)entity.field_82151_R + 1;
            }
         }

         entity.field_70170_p.field_72984_F.func_76319_b();
         SHReflection.nextStepDistanceField.set(entity, nextStepDistance);
      }
   }

   public static List<AxisAlignedBB> getCollidingBoundingBoxes(Entity entity, AxisAlignedBB aabb) {
      World world = entity.field_70170_p;
      List<AxisAlignedBB> collidingBoundingBoxes = new ArrayList<>();
      int i = MathHelper.func_76128_c(aabb.field_72340_a);
      int j = MathHelper.func_76128_c(aabb.field_72336_d + 1.0);
      int k = MathHelper.func_76128_c(aabb.field_72338_b);
      int l = MathHelper.func_76128_c(aabb.field_72337_e + 1.0);
      int i1 = MathHelper.func_76128_c(aabb.field_72339_c);
      int j1 = MathHelper.func_76128_c(aabb.field_72334_f + 1.0);

      for (int k1 = i; k1 < j; k1++) {
         for (int l1 = i1; l1 < j1; l1++) {
            if (world.func_72899_e(k1, 64, l1)) {
               for (int i2 = k - 1; i2 < l; i2++) {
                  Block block;
                  if (k1 >= -30000000 && k1 < 30000000 && l1 >= -30000000 && l1 < 30000000) {
                     block = world.func_147439_a(k1, i2, l1);
                  } else {
                     block = Blocks.field_150348_b;
                  }

                  if (!SHConfig.get().canPhase(block)) {
                     block.func_149743_a(world, k1, i2, l1, aabb, collidingBoundingBoxes, entity);
                  }
               }
            }
         }
      }

      return collidingBoundingBoxes;
   }

   public static double moveEntityStepDown(Entity entity, double y, double y0) {
      return ModifierSuperSpeed.moveEntityStepDown(entity, y, y0);
   }

   public static boolean moveEntityWithHeading(EntityLivingBase entity, float strafe, float forward) {
      if (HeroTracker.isTracking(entity) && (!(entity instanceof EntityPlayer) || entity.func_70613_aW())) {
         if (ModifierGliding.moveEntityWithHeading(entity, strafe, forward)) {
            return true;
         }

         if (ModifierControlledFlight.moveEntityWithHeading(entity, strafe, forward)) {
            return true;
         }

         if (ModifierWallCrawling.moveEntityWithHeading(entity, strafe, forward)) {
            return true;
         }
      }

      return false;
   }

   public static int getIndirectPowerLevelTo(int result, World world, Block block, int x, int y, int z) {
      return result == 15 ? result : Math.max(result, SHMapData.get(world).getPower(world, x, y, z));
   }

   public static boolean isBlockIndirectlyGettingPowered(boolean result, World world, int x, int y, int z) {
      return result || SHMapData.get(world).getPower(world, x, y, z) > 0;
   }

   public static void readFromNBT(ItemStack stack, NBTTagCompound nbt) {
      if (stack.func_77973_b() == null) {
         Pair<String, Integer> p = LegacyHeroManager.fromId(nbt.func_74765_d("id"));
         if (p != null) {
            stack.func_150996_a(ModItems.heroArmor[p.getValue()]);
            nbt.func_74777_a("id", (short)Item.func_150891_b(stack.func_77973_b()));
            if (!stack.func_77942_o()) {
               stack.func_77982_d(new NBTTagCompound());
            }

            if (!stack.func_77978_p().func_150297_b("HeroType", 8)) {
               stack.func_77978_p().func_74778_a("HeroType", p.getKey());
            }
         }
      } else if (stack.func_77973_b() instanceof ItemHeroArmor && stack.func_77942_o() && stack.func_77978_p().func_150297_b("HeroType", 8)) {
         String s = stack.func_77978_p().func_74779_i("HeroType");
         String s1 = Hero.REGISTRY.getRemap(s);
         if (!s.equals(s1) && !StringUtils.func_151246_b(s1)) {
            stack.func_77978_p().func_74778_a("HeroType", s1);
         }
      }
   }

   public static double getReachDistanceSq(NetHandlerPlayServer handler, double distSq) {
      float f = SHHelper.getReachDistance(handler.field_147369_b, Math.sqrt(distSq));
      return distSq * f * f;
   }

   public static boolean isArrow(Entity entity) {
      return entity instanceof EntityArrow && !(entity instanceof EntityWebRope);
   }

   public static void playStepSound(EntityLivingBase entity, int x, int y, int z, Block block) {
      Hero hero;
      if (!entity.field_70170_p.field_72995_K
         && !entity.field_70170_p
            .func_72953_d(
               entity.field_70121_D
                  .func_72331_e(0.0, entity.field_70131_O / 2.0F, 0.0)
                  .func_72317_d(0.0, -entity.field_70131_O / 2.0F - 0.01, 0.0)
                  .func_72321_a(0.0, -0.99, 0.0)
            )
         && (hero = HeroTracker.get(entity)) != null) {
         hero.dispatchSoundAtEntity(entity, SoundTrigger.STEP);
      }
   }

   public static double getEntityGravity(double result, Entity entity) {
      return result * WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.field_70170_p).getGravity(entity);
   }

   public static double getEntityAcceleration(double result, Entity entity) {
      float factor = WorldHelper.getGravityFactor(entity);
      float g = 0.08F - 0.08F * factor * SHMapData.get(entity.field_70170_p).getGravity(entity);
      return result + g;
   }

   public static void applyEntityGravity(Entity entity) {
      entity.field_70181_x = entity.field_70181_x
         - Math.max(0.08 * (WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.field_70170_p).getGravity(entity) - 1.0F), 0.0);
   }

   public static int skipSetBlock(int maxHeight, World world, int x, int y, int z, Block block, int metadata, int flags) {
      return block == Blocks.field_150480_ab && world.field_73011_w.field_76574_g == ModDimensions.MOON_ID ? -1 : 256;
   }

   public static Block replaceSetBlock(World world, int x, int y, int z, Block block, int metadata, int flags) {
      return world.field_73011_w.field_76574_g == ModDimensions.MOON_ID && block == Blocks.field_150478_aa ? ModBlocks.torchUnlit : block;
   }

   public static boolean skipWeatherTick(World world) {
      return !world.func_82736_K().func_82766_b("doWeatherCycle");
   }

   public static void onEntityRemoved(World world, Entity entity) {
      MinecraftForge.EVENT_BUS.post(new EntityRemovedEvent(world, entity));
   }

   public static ItemStack getCurrentItem(ItemStack result, InventoryPlayer inventory) {
      return result;
   }

   public static boolean attackEntityFrom(Entity target, DamageSource source, float amount, EntityPlayer attacker) {
      Hero hero;
      return !(source instanceof IExtendedDamage) && (hero = HeroTracker.get(attacker)) != null
         ? SHHelper.attackEntityMelee(source, amount, target, attacker, hero)
         : target.func_70097_a(source, amount);
   }

   public static int getEntityTrackingRange(int currentRange, Entity entity, int defaultRange) {
      return isFiskTagEntity(entity) ? 512 : currentRange;
   }

   public static int getMaxEntityTrackingRange(int defaultRange, Entity entity) {
      return isFiskTagEntity(entity) ? PlayerManager.func_72686_a(320) : defaultRange;
   }

   private static boolean isFiskTagEntity(Entity entity) {
      return (entity instanceof EntityPlayer || entity instanceof IProjectile) && FTHelper.isFiskTagActive(entity.field_70170_p);
   }
}
