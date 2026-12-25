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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PressurePlateBlock.Sensitivity;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.MinecraftForge;

public class ASMHooks {
   public ASMHooks() {
   }

   public static List targetableEntitiesWithinAABB(PathfinderMob owner, Class clazz, AABB aabb, IEntitySelector selector) {
      List<Entity> list = owner.level.selectEntitiesWithinAABB(clazz, aabb, selector);
      list.removeIf(t -> DataVar.isTracking(t) && SHHelper.isInvisibleToMobs(t, t.distanceToSqr(owner)));
      return list;
   }

   public static List getAllowedPressureEntitiesWithinAABB(Level world, Class clazz, AABB aabb) {
      List<Entity> list = world.getEntities(null, aabb, null);
      list.removeIf(t -> !clazz.isAssignableFrom(t.getClass()) && !(t instanceof EntityTrickArrow));
      return list;
   }

   public static boolean doesEntityNotTriggerPressurePlate(boolean result, Entity entity, Sensitivity sensitivity) {
      return result
         || DataVar.isTracking(entity)
            && (Vars.INTANGIBLE.get(entity) || Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) < 0.125F && entity.fallDistance < 0.5F);
   }

   public static void unpressPressurePlate(BasePressurePlateBlock block, Level world, int x, int y, int z) {
      block.setBlockBoundsBasedOnState(world, x, y, z);

      for (Entity entity : world.getEntitiesOfClass(
         Entity.class,
         AABB.getBoundingBox(
            x + block.getBlockBoundsMinX(),
            y + block.getBlockBoundsMinY(),
            z + block.getBlockBoundsMinZ(),
            x + block.getBlockBoundsMaxX(),
            y + block.getBlockBoundsMaxY(),
            z + block.getBlockBoundsMaxZ()
         )
      )) {
         if (Vars.SCALE.get(entity) <= 0.125F) {
            entity.push(0.0, 0.3, 0.0);
            entity.velocityChanged = true;
         }
      }
   }

   public static Class getButtonPressClass(Class result, boolean isWood) {
      return isWood ? result : EntityTrickArrow.class;
   }

   public static boolean isButtonPressed(boolean result, Block block, Level world, int x, int y, int z, boolean isWood) {
      if (result) {
         return true;
      }

      AABB aabb = AABB.getBoundingBox(
         x + block.getBlockBoundsMinX(),
         y + block.getBlockBoundsMinY(),
         z + block.getBlockBoundsMinZ(),
         x + block.getBlockBoundsMaxX(),
         y + block.getBlockBoundsMaxY(),
         z + block.getBlockBoundsMaxZ()
      );
      return !world.getEntitiesOfClass(IButtonActivator.class, aabb).isEmpty();
   }

   public static Player getClosestVulnerablePlayer(Entity entity, double x, double y, double z, double radius) {
      Player entityplayer = null;
      double d = -1.0;

      for (Object obj : entity.level.players()) {
         Player player = (Player)obj;
         if (!player.getAbilities.invulnerable && player.isAlive()) {
            double d1 = player.distanceToSqr(x, y, z);
            double d2 = radius;
            if (!SHHelper.isInvisibleToMobs(player, d1)) {
               if (player.isShiftKeyDown()) {
                  d2 *= 0.8;
               }

               if (player.isInvisible()) {
                  float f = player.getArmorVisibility();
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

   public static float getDrawbackTime(Player player) {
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

   public static int getArmSwingAnimationEnd(int result, LivingEntity entity) {
      if (DataVar.isTracking(entity)) {
         result = (int)(result * (getModifiedEntityScale(entity) / getStrengthScale(entity)));
         if (Vars.SPEEDING.get(entity)) {
            result /= 2;
         }
      }

      return result;
   }

   public static int getHealRate(Player player, int rate) {
      Hero hero = HeroTracker.get(player);
      if (hero != null) {
         OptionalDouble o = hero.getEnabledModifiers(player, Modifier.REGENERATION).mapToDouble(t -> t.get(PowerProperty.FACTOR).floatValue()).max();
         return o.isPresent() ? (o.getAsDouble() <= 0.0 ? Integer.MAX_VALUE : Mth.ceil(rate / o.getAsDouble())) : rate;
      } else {
         return rate;
      }
   }

   public static void addLiquidCollisionBoxesToList(LiquidBlock block, Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      AABB aabb1 = block.getCollisionShape(world, x, y, z);
      if (aabb1 == null
         && block == Blocks.water
         && !(world.getBlockState(x, y + 1, z) instanceof LiquidBlock)
         && HeroTracker.isTracking(entity)
         && entity instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)entity;
         if (SpeedsterPerms.WATER_RUN.test(living)) {
            double maxY = 1.0F - LiquidBlock.getLiquidHeightPercent(world.getBlockMetadata(x, y, z));
            aabb1 = AABB.getBoundingBox(
               x + block.getBlockBoundsMinX(), y + maxY, z + block.getBlockBoundsMinZ(), x + block.getBlockBoundsMaxX(), y + maxY, z + block.getBlockBoundsMaxZ()
            );
         }
      }

      if (aabb1 != null && aabb.intersectsWith(aabb1)) {
         list.add(aabb1);
      }
   }

   public static void addLeafCollisionBoxesToList(LeavesBlock block, Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      if (!Vars.SHADOWFORM.get(entity)) {
         AABB aabb1 = block.getCollisionShape(world, x, y, z);
         if (aabb1 != null && aabb.intersectsWith(aabb1)) {
            list.add(aabb1);
         }
      }
   }

   public static AABB getBedCollisionBoundingBoxFromPool(BedBlock block, Level world, int x, int y, int z) {
      return AABB.getBoundingBox(
         x + block.getBlockBoundsMinX(), y + 0.1875F, z + block.getBlockBoundsMinZ(), x + block.getBlockBoundsMaxX(), y + block.getBlockBoundsMaxY(), z + block.getBlockBoundsMaxZ()
      );
   }

   public static boolean ignorePaneCollisionBox(IronBarsBlock block, Entity entity) {
      return block == Blocks.iron_bars && DataVar.isTracking(entity) && (Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) <= 0.25F);
   }

   public static boolean addFenceCollisionBoxesToList(FenceBlock block, Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      if (!(Vars.SCALE.get(entity) <= 0.25F)) {
         return Vars.SHADOWFORM.get(entity);
      }

      boolean flag = block.canConnectFenceTo(world, x, y, z - 1);
      boolean flag1 = block.canConnectFenceTo(world, x, y, z + 1);
      boolean flag2 = block.canConnectFenceTo(world, x - 1, y, z);
      boolean flag3 = block.canConnectFenceTo(world, x + 1, y, z);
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

   public static void addTangibleCollisionBoxesToList(Block block, Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      if (Vars.SCALE.get(entity) <= 0.125F) {
         block.setBlockBoundsBasedOnState(world, x, y, z);
         AABB aabb1 = AABB.getBoundingBox(
            x + block.getBlockBoundsMinX(),
            y + block.getBlockBoundsMinY(),
            z + block.getBlockBoundsMinZ(),
            x + block.getBlockBoundsMaxX(),
            y + block.getBlockBoundsMaxY(),
            z + block.getBlockBoundsMaxZ()
         );
         if (aabb1 != null && aabb.intersectsWith(aabb1)) {
            list.add(aabb1);
         }
      }
   }

   public static void addCollisionBoxToList(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, AABB mask, List list, int x, int y, int z
   ) {
      AABB aabb = AABB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
      if (aabb != null && mask.intersectsWith(aabb)) {
         list.add(aabb);
      }
   }

   public static void noClipCollide(Entity entity, double offsetX, double offsetY, double offsetZ) {
      boolean flag = DataVar.isTracking(entity) && Vars.INTANGIBLE.get(entity);
      if (!flag) {
         entity.getBoundingBox().offset(offsetX, offsetY, offsetZ);
         entity.posX = (entity.getBoundingBox().minX + entity.getBoundingBox().maxX) / 2.0;
         entity.posY = entity.getBoundingBox().minY + entity.yOffset - entity.yOffset2;
         entity.posZ = (entity.getBoundingBox().minZ + entity.getBoundingBox().maxZ) / 2.0;
      } else {
         int nextStepDistance = SHReflection.nextStepDistanceField.get(entity);
         entity.level.theProfiler.startSection("move");
         entity.yOffset2 *= 0.4F;
         double d3 = entity.getX();
         double d4 = entity.getY();
         double d5 = entity.getZ();
         double d6 = offsetX;
         double d7 = offsetY;
         double d8 = offsetZ;
         AABB axisalignedbb = entity.getBoundingBox().copy();
         boolean flag1 = entity.onGround && entity.isShiftKeyDown() && entity instanceof Player;
         if (flag1) {
            double d9 = 0.05;

            while (offsetX != 0.0 && getCollisions(entity, entity.getBoundingBox().getOffsetBoundingBox(offsetX, -1.0, 0.0)).isEmpty()) {
               if (offsetX < d9 && offsetX >= -d9) {
                  offsetX = 0.0;
               } else if (offsetX > 0.0) {
                  offsetX -= d9;
               } else {
                  offsetX += d9;
               }

               d6 = offsetX;
            }

            for (; offsetZ != 0.0 && getCollisions(entity, entity.getBoundingBox().getOffsetBoundingBox(0.0, -1.0, offsetZ)).isEmpty(); d8 = offsetZ) {
               if (offsetZ < d9 && offsetZ >= -d9) {
                  offsetZ = 0.0;
               } else if (offsetZ > 0.0) {
                  offsetZ -= d9;
               } else {
                  offsetZ += d9;
               }
            }

            while (offsetX != 0.0 && offsetZ != 0.0 && getCollisions(entity, entity.getBoundingBox().getOffsetBoundingBox(offsetX, -1.0, offsetZ)).isEmpty()) {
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

         List list = getCollisions(entity, entity.getBoundingBox().addCoord(offsetX, offsetY, offsetZ));

         for (Object aList : list) {
            offsetY = ((AABB)aList).calculateYOffset(entity.getBoundingBox(), offsetY);
         }

         entity.getBoundingBox().offset(0.0, offsetY, 0.0);
         if (!entity.field_70135_K && d7 != offsetY) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         boolean flag2 = entity.onGround || d7 != offsetY && d7 < 0.0;

         for (int j = 0; j < list.size(); j++) {
            offsetX = ((AABB)list.get(j)).calculateXOffset(entity.getBoundingBox(), offsetX);
         }

         entity.getBoundingBox().offset(offsetX, 0.0, 0.0);
         if (!entity.field_70135_K && d6 != offsetX) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         for (int var42 = 0; var42 < list.size(); var42++) {
            offsetZ = ((AABB)list.get(var42)).calculateZOffset(entity.getBoundingBox(), offsetZ);
         }

         entity.getBoundingBox().offset(0.0, 0.0, offsetZ);
         if (!entity.field_70135_K && d8 != offsetZ) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         if (entity.stepHeight > 0.0F && flag2 && (flag1 || entity.yOffset2 < 0.05F) && (d6 != offsetX || d8 != offsetZ)) {
            double d12 = offsetX;
            double d10 = offsetY;
            double d11 = offsetZ;
            offsetX = d6;
            offsetY = entity.stepHeight;
            offsetZ = d8;
            AABB axisalignedbb1 = entity.getBoundingBox().copy();
            entity.getBoundingBox().setBB(axisalignedbb);
            list = getCollisions(entity, entity.getBoundingBox().addCoord(d6, offsetY, d8));

            for (int k = 0; k < list.size(); k++) {
               offsetY = ((AABB)list.get(k)).calculateYOffset(entity.getBoundingBox(), offsetY);
            }

            entity.getBoundingBox().offset(0.0, offsetY, 0.0);
            if (!entity.field_70135_K && d7 != offsetY) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            for (int var45 = 0; var45 < list.size(); var45++) {
               offsetX = ((AABB)list.get(var45)).calculateXOffset(entity.getBoundingBox(), offsetX);
            }

            entity.getBoundingBox().offset(offsetX, 0.0, 0.0);
            if (!entity.field_70135_K && d6 != offsetX) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            for (int var46 = 0; var46 < list.size(); var46++) {
               offsetZ = ((AABB)list.get(var46)).calculateZOffset(entity.getBoundingBox(), offsetZ);
            }

            entity.getBoundingBox().offset(0.0, 0.0, offsetZ);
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
               offsetY = -entity.stepHeight;

               for (int var47 = 0; var47 < list.size(); var47++) {
                  offsetY = ((AABB)list.get(var47)).calculateYOffset(entity.getBoundingBox(), offsetY);
               }

               entity.getBoundingBox().offset(0.0, offsetY, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= offsetX * offsetX + offsetZ * offsetZ) {
               offsetX = d12;
               offsetY = d10;
               offsetZ = d11;
               entity.getBoundingBox().setBB(axisalignedbb1);
            }
         }

         entity.level.theProfiler.endSection();
         entity.level.theProfiler.startSection("rest");
         entity.posX = (entity.getBoundingBox().minX + entity.getBoundingBox().maxX) / 2.0;
         entity.posY = entity.getBoundingBox().minY + entity.yOffset - entity.yOffset2;
         entity.posZ = (entity.getBoundingBox().minZ + entity.getBoundingBox().maxZ) / 2.0;
         entity.isCollidedHorizontally = d6 != offsetX || d8 != offsetZ;
         entity.isCollidedVertically = d7 != offsetY;
         entity.onGround = d7 != offsetY && d7 < 0.0;
         entity.isCollided = entity.isCollidedHorizontally || entity.isCollidedVertically;
         if (d6 != offsetX) {
            entity.motionX = 0.0;
         }

         if (d7 != offsetY) {
            entity.motionY = 0.0;
         }

         if (d8 != offsetZ) {
            entity.motionZ = 0.0;
         }

         double d12 = entity.getX() - d3;
         double d10 = entity.getY() - d4;
         double d11 = entity.getZ() - d5;
         if (SHReflection.canTriggerWalking(entity) && !flag1 && entity.ridingEntity == null) {
            int j1 = Mth.floor(entity.getX());
            int k = Mth.floor(entity.getY() - 0.2 - entity.yOffset);
            int l = Mth.floor(entity.getZ());
            Block block = entity.level.getBlockState(j1, k, l);
            int i1 = entity.level.getBlockState(j1, k - 1, l).getRenderShape();
            if (i1 == 11 || i1 == 32 || i1 == 21) {
               block = entity.level.getBlockState(j1, k - 1, l);
            }

            if (block != Blocks.ladder) {
               d10 = 0.0;
            }

            entity.distanceWalkedModified = (float)(entity.distanceWalkedModified + Mth.sqrt(d12 * d12 + d11 * d11) * 0.6);
            entity.distanceWalkedOnStepModified = (float)(entity.distanceWalkedOnStepModified + Mth.sqrt(d12 * d12 + d10 * d10 + d11 * d11) * 0.6);
            if (entity.distanceWalkedOnStepModified > nextStepDistance && block.defaultBlockState() != Material.air) {
               nextStepDistance = (int)entity.distanceWalkedOnStepModified + 1;
            }
         }

         entity.level.theProfiler.endSection();
         SHReflection.nextStepDistanceField.set(entity, nextStepDistance);
      }
   }

   public static List<AABB> getCollisions(Entity entity, AABB aabb) {
      Level world = entity.level;
      List<AABB> collidingBoundingBoxes = new ArrayList<>();
      int i = Mth.floor(aabb.minX);
      int j = Mth.floor(aabb.maxX + 1.0);
      int k = Mth.floor(aabb.minY);
      int l = Mth.floor(aabb.maxY + 1.0);
      int i1 = Mth.floor(aabb.minZ);
      int j1 = Mth.floor(aabb.maxZ + 1.0);

      for (int k1 = i; k1 < j; k1++) {
         for (int l1 = i1; l1 < j1; l1++) {
            if (world.hasChunkAt(k1, 64, l1)) {
               for (int i2 = k - 1; i2 < l; i2++) {
                  Block block;
                  if (k1 >= -30000000 && k1 < 30000000 && l1 >= -30000000 && l1 < 30000000) {
                     block = world.getBlockState(k1, i2, l1);
                  } else {
                     block = Blocks.stone;
                  }

                  if (!SHConfig.get().canPhase(block)) {
                     block.addCollisionBoxesToList(world, k1, i2, l1, aabb, collidingBoundingBoxes, entity);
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

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (HeroTracker.isTracking(entity) && (!(entity instanceof Player) || entity.isServerWorld())) {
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

   public static int getIndirectPowerLevelTo(int result, Level world, Block block, int x, int y, int z) {
      return result == 15 ? result : Math.max(result, SHMapData.get(world).getPower(world, x, y, z));
   }

   public static boolean hasNeighborSignal(boolean result, Level world, int x, int y, int z) {
      return result || SHMapData.get(world).getPower(world, x, y, z) > 0;
   }

   public static void readFromNBT(ItemStack stack, CompoundTag nbt) {
      if (stack.getItem() == null) {
         Pair<String, Integer> p = LegacyHeroManager.fromId(nbt.getShort("id"));
         if (p != null) {
            stack.setItem(ModItems.heroArmor[p.getValue()]);
            nbt.putShort("id", (short)Item.getIdFromItem(stack.getItem()));
            if (!stack.hasTag()) {
               stack.setTag(new CompoundTag());
            }

            if (!stack.getTag().contains("HeroType", 8)) {
               stack.getTag().putString("HeroType", p.getKey());
            }
         }
      } else if (stack.getItem() instanceof ItemHeroArmor && stack.hasTag() && stack.getTag().contains("HeroType", 8)) {
         String s = stack.getTag().getString("HeroType");
         String s1 = Hero.REGISTRY.getRemap(s);
         if (!s.equals(s1) && !StringUtil.isNullOrEmpty(s1)) {
            stack.getTag().putString("HeroType", s1);
         }
      }
   }

   public static double getReachDistanceSq(ServerGamePacketListenerImpl handler, double distSq) {
      float f = SHHelper.getReachDistance(handler.playerEntity, Math.sqrt(distSq));
      return distSq * f * f;
   }

   public static boolean isArrow(Entity entity) {
      return entity instanceof AbstractArrow && !(entity instanceof EntityWebRope);
   }

   public static void playStepSound(LivingEntity entity, int x, int y, int z, Block block) {
      Hero hero;
      if (!entity.level.isClientSide
         && !entity.level
            .isAnyLiquid(
               entity.getBoundingBox()
                  .contract(0.0, entity.height / 2.0F, 0.0)
                  .offset(0.0, -entity.height / 2.0F - 0.01, 0.0)
                  .addCoord(0.0, -0.99, 0.0)
            )
         && (hero = HeroTracker.get(entity)) != null) {
         hero.dispatchSoundAtEntity(entity, SoundTrigger.STEP);
      }
   }

   public static double getEntityGravity(double result, Entity entity) {
      return result * WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.level).getGravity(entity);
   }

   public static double getEntityAcceleration(double result, Entity entity) {
      float factor = WorldHelper.getGravityFactor(entity);
      float g = 0.08F - 0.08F * factor * SHMapData.get(entity.level).getGravity(entity);
      return result + g;
   }

   public static void applyEntityGravity(Entity entity) {
      entity.motionY = entity.getDeltaMovement().y
         - Math.max(0.08 * (WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.level).getGravity(entity) - 1.0F), 0.0);
   }

   public static int skipSetBlock(int maxHeight, Level world, int x, int y, int z, Block block, int metadata, int flags) {
      return block == Blocks.fire && world.provider.dimensionId == ModDimensions.MOON_ID ? -1 : 256;
   }

   public static Block replaceSetBlock(Level world, int x, int y, int z, Block block, int metadata, int flags) {
      return world.provider.dimensionId == ModDimensions.MOON_ID && block == Blocks.torch ? ModBlocks.torchUnlit : block;
   }

   public static boolean skipWeatherTick(Level world) {
      return !world.getGameRules().getGameRuleBooleanValue("doWeatherCycle");
   }

   public static void onEntityRemoved(Level world, Entity entity) {
      MinecraftForge.EVENT_BUS.post(new EntityRemovedEvent(world, entity));
   }

   public static ItemStack getMainHandItem(ItemStack result, Inventory inventory) {
      return result;
   }

   public static boolean hurt(Entity target, DamageSource source, float amount, Player attacker) {
      Hero hero;
      return !(source instanceof IExtendedDamage) && (hero = HeroTracker.get(attacker)) != null
         ? SHHelper.attackEntityMelee(source, amount, target, attacker, hero)
         : target.hurt(source, amount);
   }

   public static int getEntityTrackingRange(int currentRange, Entity entity, int defaultRange) {
      return isFiskTagEntity(entity) ? 512 : currentRange;
   }

   public static int getMaxEntityTrackingRange(int defaultRange, Entity entity) {
      return isFiskTagEntity(entity) ? PlayerManager.getFurthestViewableBlock(320) : defaultRange;
   }

   private static boolean isFiskTagEntity(Entity entity) {
      return (entity instanceof Player || entity instanceof Projectile) && FTHelper.isFiskTagActive(entity.level);
   }
}
