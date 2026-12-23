package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockLiquid;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;

public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;
   private static List<AABB> collidingBoundingBoxes = new ArrayList<>();

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.SPEEDING.get(player) && hero.isKeyPressed(player, "SUPER_SPEED") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      speedChanged = true;
      Vars.SPEED.set(player, (byte)Mth.clamp_int(Vars.SPEED.get(player) + scroll, 1, SpeedsterHelper.getMaxSpeedSetting(player))).sync();
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (entity instanceof Player
         && Vars.SPEEDING.get(entity)
         && this.isActive(entity)
         && Vars.SPEED.get(entity) > 1
         && Vars.MOVING.get(entity)
         && !(attacker instanceof Player)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.hurtResistantTime == 0) {
            entity.hurtResistantTime = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return Vars.SPEED.get(entity) > 0 && !StatusEffect.has(entity, StatEffect.SPEED_DAMPENER);
   }

   public static double moveEntityStepDown(Entity entity, double y, double y0) {
      float height = SHHelper.getStepDownHeight(entity);
      if (height > 0.0F && entity.onGround && y0 == y && y < 0.0) {
         double d = y;
         y = -height;

         for (AABB aabb : getCollidingBoundingBoxes(entity, entity.boundingBox.addCoord(0.0, y, 0.0))) {
            y = aabb.calculateYOffset(entity.boundingBox, y);
         }

         if (!entity.field_70135_K && y0 != y) {
            y = 0.0;
         } else if (y > -height) {
            entity.boundingBox.offset(0.0, y, 0.0);
         } else {
            y = d;
         }
      }

      return y;
   }

   private static List getCollidingBoundingBoxes(Entity entity, AABB aabb) {
      collidingBoundingBoxes.clear();
      int minX = Mth.floor_double(aabb.minX);
      int maxX = Mth.floor_double(aabb.maxX + 1.0);
      int minY = Mth.floor_double(aabb.minY);
      int maxY = Mth.floor_double(aabb.maxY + 1.0);
      int minZ = Mth.floor_double(aabb.minZ);
      int maxZ = Mth.floor_double(aabb.maxZ + 1.0);

      for (int x = minX; x < maxX; x++) {
         for (int z = minZ; z < maxZ; z++) {
            if (entity.worldObj.blockExists(x, 64, z)) {
               for (int y = maxY - 1; y >= minY; y--) {
                  Block block;
                  if (x >= -30000000 && x < 30000000 && z >= -30000000 && z < 30000000) {
                     block = entity.worldObj.getBlock(x, y, z);
                  } else {
                     block = Blocks.stone;
                  }

                  if (block instanceof BlockLiquid) {
                     break;
                  }

                  block.addCollisionBoxesToList(entity.worldObj, x, y, z, aabb, collidingBoundingBoxes, entity);
               }
            }
         }
      }

      double d = 0.25;

      for (Entity entity1 : entity.worldObj.getEntitiesWithinAABBExcludingEntity(entity, aabb.expand(d, d, d))) {
         AABB aabb1 = entity1.getBoundingBox();
         if (aabb1 != null && aabb1.intersectsWith(aabb)) {
            collidingBoundingBoxes.add(aabb1);
         }

         aabb1 = entity.getCollisionBox(entity1);
         if (aabb1 != null && aabb1.intersectsWith(aabb)) {
            collidingBoundingBoxes.add(aabb1);
         }
      }

      return collidingBoundingBoxes;
   }
}
