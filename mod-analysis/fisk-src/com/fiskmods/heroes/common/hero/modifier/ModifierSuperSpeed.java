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
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;
   private static List<AxisAlignedBB> collidingBoundingBoxes = new ArrayList<>();

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return Vars.SPEEDING.get(player) && hero.isKeyPressed(player, "SUPER_SPEED") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      speedChanged = true;
      Vars.SPEED.set(player, (byte)MathHelper.func_76125_a(Vars.SPEED.get(player) + scroll, 1, SpeedsterHelper.getMaxSpeedSetting(player))).sync();
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (entity instanceof EntityPlayer
         && Vars.SPEEDING.get(entity)
         && this.isActive(entity)
         && Vars.SPEED.get(entity) > 1
         && Vars.MOVING.get(entity)
         && !(attacker instanceof EntityPlayer)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.field_70172_ad == 0) {
            entity.field_70172_ad = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(EntityLivingBase entity) {
      return Vars.SPEED.get(entity) > 0 && !StatusEffect.has(entity, StatEffect.SPEED_DAMPENER);
   }

   public static double moveEntityStepDown(Entity entity, double y, double y0) {
      float height = SHHelper.getStepDownHeight(entity);
      if (height > 0.0F && entity.field_70122_E && y0 == y && y < 0.0) {
         double d = y;
         y = -height;

         for (AxisAlignedBB aabb : getCollidingBoundingBoxes(entity, entity.field_70121_D.func_72321_a(0.0, y, 0.0))) {
            y = aabb.func_72323_b(entity.field_70121_D, y);
         }

         if (!entity.field_70135_K && y0 != y) {
            y = 0.0;
         } else if (y > -height) {
            entity.field_70121_D.func_72317_d(0.0, y, 0.0);
         } else {
            y = d;
         }
      }

      return y;
   }

   private static List getCollidingBoundingBoxes(Entity entity, AxisAlignedBB aabb) {
      collidingBoundingBoxes.clear();
      int minX = MathHelper.func_76128_c(aabb.field_72340_a);
      int maxX = MathHelper.func_76128_c(aabb.field_72336_d + 1.0);
      int minY = MathHelper.func_76128_c(aabb.field_72338_b);
      int maxY = MathHelper.func_76128_c(aabb.field_72337_e + 1.0);
      int minZ = MathHelper.func_76128_c(aabb.field_72339_c);
      int maxZ = MathHelper.func_76128_c(aabb.field_72334_f + 1.0);

      for (int x = minX; x < maxX; x++) {
         for (int z = minZ; z < maxZ; z++) {
            if (entity.field_70170_p.func_72899_e(x, 64, z)) {
               for (int y = maxY - 1; y >= minY; y--) {
                  Block block;
                  if (x >= -30000000 && x < 30000000 && z >= -30000000 && z < 30000000) {
                     block = entity.field_70170_p.func_147439_a(x, y, z);
                  } else {
                     block = Blocks.field_150348_b;
                  }

                  if (block instanceof BlockLiquid) {
                     break;
                  }

                  block.func_149743_a(entity.field_70170_p, x, y, z, aabb, collidingBoundingBoxes, entity);
               }
            }
         }
      }

      double d = 0.25;

      for (Entity entity1 : entity.field_70170_p.func_72839_b(entity, aabb.func_72314_b(d, d, d))) {
         AxisAlignedBB aabb1 = entity1.func_70046_E();
         if (aabb1 != null && aabb1.func_72326_a(aabb)) {
            collidingBoundingBoxes.add(aabb1);
         }

         aabb1 = entity.func_70114_g(entity1);
         if (aabb1 != null && aabb1.func_72326_a(aabb)) {
            collidingBoundingBoxes.add(aabb1);
         }
      }

      return collidingBoundingBoxes;
   }
}
