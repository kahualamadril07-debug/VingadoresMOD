package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ItemHeatGun extends ItemUntextured {
   public ItemHeatGun() {
      this.setMaxStackSize(1);
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && SHHelper.hasPermission(player, "USE_HEAT_GUN")) {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      }

      return stack;
   }

   public void onUsingTick(ItemStack stack, Player player, int count) {
      Level world = player.worldObj;
      Hero hero;
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && (hero = HeroTracker.get(player)) != null && hero.hasPermission(player, "USE_HEAT_GUN")) {
         double range = Rule.RANGE_HEATGUN.get(player, hero).floatValue();
         MovingObjectPosition mop = Raytrace.rayTrace(player, range, 0, 1.0F);
         if (mop != null) {
            if (mop.typeOfHit == MovingObjectType.BLOCK && !player.worldObj.isRemote) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
               int x = mop.blockX + dir.offsetX;
               int y = mop.blockY + dir.offsetY;
               int z = mop.blockZ + dir.offsetZ;
               if (GriefRules.HEATGUN.get()) {
                  if (player.canPlayerEdit(x, y, z, mop.sideHit, stack)
                     && world.isAirBlock(x, y, z)
                     && world.getBlock(mop.blockX, mop.blockY, mop.blockZ)
                        .isFlammable(world, mop.blockX, mop.blockY, mop.blockZ, dir)) {
                     world.setBlock(x, y, z, Blocks.fire);
                  } else if (FiskServerUtils.canEntityEdit(player, mop, stack)) {
                     Griefing.melt(world, mop.blockX, mop.blockY, mop.blockZ, 7);
                  }
               }
            } else if (mop.entityHit != null) {
               if (mop.entityHit.attackEntityFrom(ModDamageSources.BURN.apply(player), Rule.DMG_HEATGUN.get(player, hero))) {
                  SHHelper.ignite(mop.entityHit, 5);
               }

               ModifierMetalSkin.HeatSource.HEAT_GUN.applyHeat(mop.entityHit);
            }
         }

         if (player.worldObj.isRemote) {
            double length = mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range;
            float spread = 0.2F;
            float motion = 0.05F;
            Vec3 src = Vectors.getOffsetCoords(player, -0.375, -0.05, 0.8);
            Vec3 dest = Vectors.getOffsetCoords(player, 0.0, 0.0, length);
            length = src.distanceTo(dest);

            for (double point = 0.0; point <= length; point += 0.15) {
               Vec3 vec3 = Vectors.interpolateD(dest, src, point);
               SHParticleType.SHORT_FLAME
                  .spawn(
                     vec3.xCoord + (Math.random() - 0.5) * spread,
                     vec3.yCoord + (Math.random() - 0.5) * spread,
                     vec3.zCoord + (Math.random() - 0.5) * spread,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion
                  );
            }
         }
      } else {
         player.stopUsingItem();
      }
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 72000;
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }
}
