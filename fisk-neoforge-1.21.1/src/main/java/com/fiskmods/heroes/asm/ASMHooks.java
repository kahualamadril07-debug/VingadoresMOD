package com.fiskmods.heroes.asm;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHConfig;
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
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierControlledFlight;
import com.fiskmods.heroes.common.hero.modifier.ModifierGliding;
import com.fiskmods.heroes.common.hero.modifier.ModifierSuperSpeed;
import com.fiskmods.heroes.common.hero.modifier.ModifierWallCrawling;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterPerms;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Port fiel de ASMHooks (1.7.10): logica dos hooks originalmente injetados
 * por bytecode (transformers CT*). No 1.21.1 nao ha coremod: os metodos
 * ficam disponiveis p/ wiring nos pontos equivalentes (eventos NeoForge);
 * os ja ligados entram nos seus lotes (ver PORT-NEOFORGE.md, F5g).
 */
public class ASMHooks {
   public ASMHooks() {
   }

   public static List<Entity> targetableEntitiesWithinAABB(Mob owner, Class<? extends Entity> clazz, AABB aabb, Predicate<? super Entity> selector) {
      List<Entity> list = new ArrayList<>(owner.level().getEntitiesOfClass(clazz, aabb, selector));
      list.removeIf(t -> DataVar.isTracking(t) && SHHelper.isInvisibleToMobs(t, t.distanceToSqr(owner)));
      return list;
   }

   public static List<Entity> getAllowedPressureEntitiesWithinAABB(Level world, Class<?> clazz, AABB aabb) {
      List<Entity> list = new ArrayList<>();
      world.getEntities((Entity) null, aabb, t -> clazz.isAssignableFrom(t.getClass()) || t instanceof EntityTrickArrow).forEach(list::add);
      return list;
   }

   public static boolean doesEntityNotTriggerPressurePlate(boolean result, Entity entity) {
      return result
         || DataVar.isTracking(entity)
            && (Vars.INTANGIBLE.get(entity) || Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) < 0.125F && entity.getBbHeight() < 0.5F);
   }

   public static void unpressPressurePlate(PressurePlateBlock block, Level world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      world.neighborChanged(pos, block, pos);
      AABB aabb = state.getShape(world, pos).bounds().move(pos);

      for (Entity entity : world.getEntities((Entity) null, aabb, t -> true)) {
         if (Vars.SCALE.get(entity) <= 0.125F) {
            entity.push(0.0, 0.3, 0.0);
            entity.setOnGround(true);
         }
      }
   }

   public static Class<?> getButtonPressClass(Class<?> result, boolean isWood) {
      return isWood ? result : EntityTrickArrow.class;
   }

   public static boolean isButtonPressed(boolean result, Level world, BlockPos pos, boolean isWood) {
      if (result) {
         return true;
      }

      AABB aabb = world.getBlockState(pos).getShape(world, pos).bounds().move(pos);
      return !world.getEntitiesOfClass(Entity.class, aabb, t -> t instanceof IButtonActivator).isEmpty();
   }

   public static Player getClosestVulnerablePlayer(Entity entity, double x, double y, double z, double radius) {
      Player entityplayer = null;
      double d = -1.0;

      for (Player player : entity.level().players()) {
         // NOTA (1.21.1): o field_71075_bZ.field_75102_a original (capabilities)
         // nao resolvido — espectador/alive como aproximacao
         if (!player.isSpectator() && player.isAlive()) {
            double d1 = player.distanceToSqr(x, y, z);
            double d2 = radius;
            if (!SHHelper.isInvisibleToMobs(player, d1)) {
               if (player.isCrouching()) {
                  d2 *= 0.8;
               }

               // NOTA (1.21.1): func_82150_aj/func_82243_bO nao resolvidos —
               // lidos como invisivel + altura do olho (fator 0.7*f)
               if (player.isInvisible()) {
                  float f = player.getEyeHeight();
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

   public static float getDrawbackTime(LivingEntity player) {
      return ArmorAttribute.BOW_DRAWBACK.get(player, 20.0F);
   }

   public static float getStrengthScale(Entity entity) {
      if (DataVar.isTracking(entity)) {
         float scale = Vars.SCALE.get(entity);
         return scale > 1.0F ? (float) Math.pow(scale, 0.3333333333333333) : 1.0F;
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
         result = (int) (result * (getModifiedEntityScale(entity) / getStrengthScale(entity)));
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
         return o.isPresent() ? (o.getAsDouble() <= 0.0 ? Integer.MAX_VALUE : Mth.floor(rate / o.getAsDouble())) : rate;
      } else {
         return rate;
      }
   }

   public static void addLiquidCollisionBoxesToList(Level world, BlockPos pos, AABB aabb, List<AABB> list, Entity entity) {
      BlockState state = world.getBlockState(pos);
      VoxelShape shape = state.getCollisionShape(world, pos);
      AABB aabb1 = shape.isEmpty() ? null : shape.bounds().move(pos);
      // NOTA (1.21.1): Blocks.field_150355_j lido como agua fluida
      if (aabb1 == null
         && state.getFluidState().is(Fluids.WATER)
         && !(world.getBlockState(pos.above()).getBlock() instanceof LiquidBlock)
         && HeroTracker.isTracking(entity)
         && entity instanceof LivingEntity living) {
         if (SpeedsterPerms.WATER_RUN.test(living)) {
            double maxY = 1.0 - state.getFluidState().getHeight(world, pos);
            aabb1 = new AABB(pos.getX(), pos.getY() + maxY, pos.getZ(), pos.getX() + 1, pos.getY() + maxY, pos.getZ() + 1);
         }
      }

      if (aabb1 != null && aabb.intersects(aabb1)) {
         list.add(aabb1);
      }
   }

   public static void addLeafCollisionBoxesToList(Level world, BlockPos pos, AABB aabb, List<AABB> list, Entity entity) {
      if (!Vars.SHADOWFORM.get(entity)) {
         VoxelShape shape = world.getBlockState(pos).getCollisionShape(world, pos);
         if (!shape.isEmpty()) {
            AABB aabb1 = shape.bounds().move(pos);
            if (aabb.intersects(aabb1)) {
               list.add(aabb1);
            }
         }
      }
   }

   public static AABB getBedCollisionBoundingBoxFromPool(Level world, BlockPos pos) {
      AABB bounds = world.getBlockState(pos).getShape(world, pos).bounds();
      return new AABB(
         pos.getX() + bounds.minX,
         pos.getY() + 0.1875,
         pos.getZ() + bounds.minZ,
         pos.getX() + bounds.maxX,
         pos.getY() + bounds.maxY,
         pos.getZ() + bounds.maxZ
      );
   }

   // NOTA (1.21.1): Blocks.field_150411_aY assumido IRON_BARS
   public static boolean ignorePaneCollisionBox(BlockState state, Entity entity) {
      return state.getBlock() == Blocks.IRON_BARS && DataVar.isTracking(entity) && (Vars.SHADOWFORM.get(entity) || Vars.SCALE.get(entity) <= 0.25F);
   }

   public static boolean addFenceCollisionBoxesToList(Level world, BlockPos pos, AABB aabb, List<AABB> list, Entity entity) {
      if (!(Vars.SCALE.get(entity) <= 0.25F)) {
         return Vars.SHADOWFORM.get(entity);
      }

      boolean flag = canConnectFence(world, pos.north());
      boolean flag1 = canConnectFence(world, pos.south());
      boolean flag2 = canConnectFence(world, pos.west());
      boolean flag3 = canConnectFence(world, pos.east());
      float f = 0.0625F;
      float minX = f * 6.0F;
      float maxX = f * 10.0F;
      float minZ = f * 6.0F;
      float maxZ = f * 10.0F;
      addCollisionBoxToList(minX, 0.0F, minZ, maxX, 1.0F, maxZ, aabb, list, pos);
      if (flag || flag1) {
         minX = f * 7.0F;
         maxX = f * 9.0F;
         if (flag) {
            minZ = 0.0F;
         }

         if (flag1) {
            maxZ = 1.0F;
         }

         addCollisionBoxToList(minX, f * 6.0F, minZ, maxX, f * 9.0F, maxZ, aabb, list, pos);
         addCollisionBoxToList(minX, f * 12.0F, minZ, maxX, f * 15.0F, maxZ, aabb, list, pos);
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

         addCollisionBoxToList(minX, f * 6.0F, minZ, maxX, f * 9.0F, maxZ, aabb, list, pos);
         addCollisionBoxToList(minX, f * 12.0F, minZ, maxX, f * 15.0F, maxZ, aabb, list, pos);
      }

      return true;
   }

   // NOTA (1.21.1): func_149826_e aproximado por cerca/parede/grades
   private static boolean canConnectFence(Level world, BlockPos pos) {
      Block block = world.getBlockState(pos).getBlock();
      return block instanceof FenceBlock || block instanceof WallBlock || block instanceof IronBarsBlock;
   }

   public static void addTangibleCollisionBoxesToList(Level world, BlockPos pos, AABB aabb, List<AABB> list, Entity entity) {
      if (Vars.SCALE.get(entity) <= 0.125F) {
         BlockState state = world.getBlockState(pos);
         world.neighborChanged(pos, state.getBlock(), pos);
         VoxelShape shape = state.getCollisionShape(world, pos);
         if (!shape.isEmpty()) {
            AABB aabb1 = shape.bounds().move(pos);
            if (aabb.intersects(aabb1)) {
               list.add(aabb1);
            }
         }
      }
   }

   public static void addCollisionBoxToList(
      float minX, float minY, float minZ, float maxX, float maxY, float maxZ, AABB mask, List<AABB> list, BlockPos pos
   ) {
      AABB aabb = new AABB(pos.getX() + minX, pos.getY() + minY, pos.getZ() + minZ, pos.getX() + maxX, pos.getY() + maxY, pos.getZ() + maxZ);
      if (mask.intersects(aabb)) {
         list.add(aabb);
      }
   }

   // NOTA (1.21.1): colisao tangivel faz replace do moveEntity original —
   // sem ponto de injecao no 1.21.1; a matematica de starvation e manual
   // (equivalente aos calculate*Starvation) e o rastreio de passos do
   // original (nextStepDistance via reflection) nao tem campo no port
   public static void noClipCollide(Entity entity, double offsetX, double offsetY, double offsetZ) {
      boolean flag = DataVar.isTracking(entity) && Vars.INTANGIBLE.get(entity);
      if (!flag) {
         entity.setPosRaw(entity.getX() + offsetX, entity.getY() + offsetY, entity.getZ() + offsetZ);
      } else {
         entity.setDeltaMovement(entity.getDeltaMovement().x, entity.getDeltaMovement().y * 0.4F, entity.getDeltaMovement().z);
         double d3 = entity.getX();
         double d4 = entity.getY();
         double d5 = entity.getZ();
         double d6 = offsetX;
         double d7 = offsetY;
         double d8 = offsetZ;
         AABB bb = entity.getBoundingBox();
         boolean flag1 = entity.onGround() && entity.isCrouching() && entity instanceof Player;
         if (flag1) {
            double d9 = 0.05;

            while (offsetX != 0.0 && getCollidingBoundingBoxes(entity, bb.move(offsetX, -1.0, 0.0)).isEmpty()) {
               if (offsetX < d9 && offsetX >= -d9) {
                  offsetX = 0.0;
               } else if (offsetX > 0.0) {
                  offsetX -= d9;
               } else {
                  offsetX += d9;
               }

               d6 = offsetX;
            }

            for (; offsetZ != 0.0 && getCollidingBoundingBoxes(entity, bb.move(0.0, -1.0, offsetZ)).isEmpty(); d8 = offsetZ) {
               if (offsetZ < d9 && offsetZ >= -d9) {
                  offsetZ = 0.0;
               } else if (offsetZ > 0.0) {
                  offsetZ -= d9;
               } else {
                  offsetZ += d9;
               }
            }

            while (offsetX != 0.0 && offsetZ != 0.0 && getCollidingBoundingBoxes(entity, bb.move(offsetX, -1.0, offsetZ)).isEmpty()) {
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

         List<AABB> list = getCollidingBoundingBoxes(entity, bb.move(offsetX, offsetY, offsetZ));
         offsetY = starveY(bb, list, offsetY);
         bb = bb.move(0.0, offsetY, 0.0);
         if (!entity.noPhysics && d7 != offsetY) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         boolean flag2 = entity.onGround() || d7 != offsetY && d7 < 0.0;
         offsetX = starveX(bb, list, offsetX);
         bb = bb.move(offsetX, 0.0, 0.0);
         if (!entity.noPhysics && d6 != offsetX) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         offsetZ = starveZ(bb, list, offsetZ);
         bb = bb.move(0.0, 0.0, offsetZ);
         if (!entity.noPhysics && d8 != offsetZ) {
            offsetZ = 0.0;
            offsetY = 0.0;
            offsetX = 0.0;
         }

         if (entity.maxUpStep() > 0.0 && flag2 && (flag1 || entity.getDeltaMovement().y < 0.05) && (d6 != offsetX || d8 != offsetZ)) {
            double d12 = offsetX;
            double d10 = offsetY;
            double d11 = offsetZ;
            offsetX = d6;
            offsetY = entity.maxUpStep();
            offsetZ = d8;
            AABB bb1 = bb;
            bb = entity.getBoundingBox();
            list = getCollidingBoundingBoxes(entity, bb.move(d6, offsetY, d8));
            offsetY = starveY(bb, list, offsetY);
            bb = bb.move(0.0, offsetY, 0.0);
            if (!entity.noPhysics && d7 != offsetY) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            offsetX = starveX(bb, list, offsetX);
            bb = bb.move(offsetX, 0.0, 0.0);
            if (!entity.noPhysics && d6 != offsetX) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            offsetZ = starveZ(bb, list, offsetZ);
            bb = bb.move(0.0, 0.0, offsetZ);
            if (!entity.noPhysics && d8 != offsetZ) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            }

            if (!entity.noPhysics && d7 != offsetY) {
               offsetZ = 0.0;
               offsetY = 0.0;
               offsetX = 0.0;
            } else {
               offsetY = -entity.maxUpStep();
               offsetY = starveY(bb, list, offsetY);
               bb = bb.move(0.0, offsetY, 0.0);
            }

            if (d12 * d12 + d11 * d11 >= offsetX * offsetX + offsetZ * offsetZ) {
               offsetX = d12;
               offsetY = d10;
               offsetZ = d11;
               bb = bb1;
            }
         }

         entity.setPosRaw((bb.minX + bb.maxX) / 2.0, bb.minY, (bb.minZ + bb.maxZ) / 2.0);
         entity.horizontalCollision = d6 != offsetX || d8 != offsetZ;
         entity.verticalCollision = d7 != offsetY;
         entity.setOnGround(d7 != offsetY && d7 < 0.0);
         double vx = entity.getDeltaMovement().x;
         double vy = entity.getDeltaMovement().y;
         double vz = entity.getDeltaMovement().z;
         entity.setDeltaMovement(d6 != offsetX ? 0.0 : vx, d7 != offsetY ? 0.0 : vy, d8 != offsetZ ? 0.0 : vz);
      }
   }

   private static double starveX(AABB box, List<AABB> boxes, double amt) {
      for (AABB o : boxes) {
         if (box.maxY > o.minY && box.minY < o.maxY && box.maxZ > o.minZ && box.minZ < o.maxZ) {
            if (amt > 0.0 && o.minX >= box.maxX && o.minX - box.maxX < amt) {
               amt = o.minX - box.maxX;
            } else if (amt < 0.0 && o.maxX <= box.minX && box.minX - o.maxX < -amt) {
               amt = o.maxX - box.minX;
            }
         }
      }

      return amt;
   }

   private static double starveY(AABB box, List<AABB> boxes, double amt) {
      for (AABB o : boxes) {
         if (box.maxX > o.minX && box.minX < o.maxX && box.maxZ > o.minZ && box.minZ < o.maxZ) {
            if (amt > 0.0 && o.minY >= box.maxY && o.minY - box.maxY < amt) {
               amt = o.minY - box.maxY;
            } else if (amt < 0.0 && o.maxY <= box.minY && box.minY - o.maxY < -amt) {
               amt = o.maxY - box.minY;
            }
         }
      }

      return amt;
   }

   private static double starveZ(AABB box, List<AABB> boxes, double amt) {
      for (AABB o : boxes) {
         if (box.maxX > o.minX && box.minX < o.maxX && box.maxY > o.minY && box.minY < o.maxY) {
            if (amt > 0.0 && o.minZ >= box.maxZ && o.minZ - box.maxZ < amt) {
               amt = o.minZ - box.maxZ;
            } else if (amt < 0.0 && o.maxZ <= box.minZ && box.minZ - o.maxZ < -amt) {
               amt = o.maxZ - box.minZ;
            }
         }
      }

      return amt;
   }

   public static List<AABB> getCollidingBoundingBoxes(Entity entity, AABB aabb) {
      Level world = entity.level();
      List<AABB> collidingBoundingBoxes = new ArrayList<>();
      int i = Mth.floor(aabb.minX);
      int j = Mth.floor(aabb.maxX + 1.0);
      int k = Mth.floor(aabb.minY);
      int l = Mth.floor(aabb.maxY + 1.0);
      int i1 = Mth.floor(aabb.minZ);
      int j1 = Mth.floor(aabb.maxZ + 1.0);

      for (int k1 = i; k1 < j; k1++) {
         for (int l1 = i1; l1 < j1; l1++) {
            if (world.hasChunkAt(k1, l1)) {
               for (int i2 = k - 1; i2 < l; i2++) {
                  BlockPos pos = new BlockPos(k1, i2, l1);
                  BlockState state;
                  if (k1 >= -30000000 && k1 < 30000000 && l1 >= -30000000 && l1 < 30000000) {
                     state = world.getBlockState(pos);
                  } else {
                     state = Blocks.AIR.defaultBlockState();
                  }

                  if (!SHConfig.get().canPhase(state.getBlock())) {
                     VoxelShape shape = state.getCollisionShape(world, pos, CollisionContext.of(entity));
                     for (AABB box : shape.toAabbs()) {
                        collidingBoundingBoxes.add(box.move(k1, i2, l1));
                     }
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
      if (HeroTracker.isTracking(entity) && (!(entity instanceof Player) || entity.isFallFlying())) {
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

   public static int getIndirectPowerLevelTo(int result, Level world, BlockPos pos) {
      return result == 15 ? result : Math.max(result, SHMapData.get(world).getPower(world, pos.getX(), pos.getY(), pos.getZ()));
   }

   public static boolean isBlockIndirectlyGettingPowered(boolean result, Level world, BlockPos pos) {
      return result || SHMapData.get(world).getPower(world, pos.getX(), pos.getY(), pos.getZ()) > 0;
   }

   // NOTA (1.21.1): pilhas com item nulo nao existem mais (ITEM_EMPTY) — o
   // ramo de migracao de ids numericos do original esta morto; resta o
   // remap de HeroType da armadura
   public static void readFromNBT(ItemStack stack, CompoundTag nbt) {
      if (stack != null && stack.getItem() instanceof ItemHeroArmor) {
         CompoundTag tag = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
         if (tag != null && tag.contains("HeroType")) {
            String s = tag.getString("HeroType");
            String s1 = Hero.REGISTRY.getRemap(s);
            if (s1 != null && !s1.isEmpty() && !s.equals(s1)) {
               com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putString("HeroType", s1);
            }
         }
      }
   }

   public static double getReachDistanceSq(Player player, double distSq) {
      float f = SHHelper.getReachDistance(player, Math.sqrt(distSq));
      return distSq * f * f;
   }

   public static boolean isArrow(Entity entity) {
      return entity instanceof AbstractArrow && !(entity instanceof EntityWebRope);
   }

   // NOTA (1.21.1): a area de colisao original (func_72953_d) nao resolvida —
   // o port dispara o som de passo do heroi sem a checagem de area
   public static void playStepSound(LivingEntity entity, BlockPos pos, BlockState block) {
      Hero hero;
      if (!entity.level().isClientSide && (hero = HeroTracker.get(entity)) != null) {
         hero.dispatchSoundAtEntity(entity, SoundTrigger.STEP);
      }
   }

   public static double getEntityGravity(double result, Entity entity) {
      return result * WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.level()).getGravity(entity);
   }

   public static double getEntityAcceleration(double result, Entity entity) {
      float factor = WorldHelper.getGravityFactor(entity);
      float g = 0.08F - 0.08F * factor * SHMapData.get(entity.level()).getGravity(entity);
      return result + g;
   }

   public static void applyEntityGravity(Entity entity) {
      double vy = entity.getDeltaMovement().y;
      entity.setDeltaMovement(
         entity.getDeltaMovement().x,
         vy - Math.max(0.08 * (WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.level()).getGravity(entity) - 1.0F), 0.0),
         entity.getDeltaMovement().z
      );
   }

   // NOTA (1.21.1): Blocks.field_150480_ab assumido sapling (OAK_SAPLING representativo)
   public static int skipSetBlock(int maxHeight, Level world, BlockPos pos, Block block, int metadata, int flags) {
      return block == Blocks.OAK_SAPLING && world.dimension().hashCode() == ModDimensions.MOON_ID ? -1 : 256;
   }

   // NOTA (1.21.1): Blocks.field_150478_aa assumido TORCH
   public static Block replaceSetBlock(Level world, BlockPos pos, Block block, int metadata, int flags) {
      return world.dimension().hashCode() == ModDimensions.MOON_ID && block == Blocks.TORCH ? ModBlocks.torchUnlit : block;
   }

   public static boolean skipWeatherTick(Level world) {
      return !world.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE);
   }

   public static void onEntityRemoved(Level world, Entity entity) {
      NeoForge.EVENT_BUS.post(new EntityRemovedEvent(world, entity));
   }

   public static ItemStack getCurrentItem(ItemStack result, Inventory inventory) {
      return result;
   }

   // NOTA (1.21.1): SHHelper.attackEntityMelee sem port (lote damage) — o
   // dano melee de heroi usa o caminho vanilla ate la
   public static boolean attackEntityFrom(Entity target, DamageSource source, float amount, Player attacker) {
      return target.hurt(source, amount);
   }

   // NOTA (1.21.1): range de rastreio do fisktag sem hook no 1.21.1
   // (FTHelper completo no lote fisktag) — mantem o range vanilla
   public static int getEntityTrackingRange(int currentRange, Entity entity) {
      return isFiskTagEntity(entity) ? 512 : currentRange;
   }

   public static int getMaxEntityTrackingRange(int defaultRange, Entity entity) {
      return isFiskTagEntity(entity) ? 320 : defaultRange;
   }

   // NOTA (1.21.1): FTHelper.isFiskTagActive sem port — sempre falso ate o
   // lote fisktag (ranges vanilla preservados)
   private static boolean isFiskTagEntity(Entity entity) {
      return false;
   }
}
