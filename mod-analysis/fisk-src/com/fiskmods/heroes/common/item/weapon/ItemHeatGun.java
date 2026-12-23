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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemHeatGun extends ItemUntextured {
   public ItemHeatGun() {
      this.func_77625_d(1);
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && SHHelper.hasPermission(player, "USE_HEAT_GUN")) {
         player.func_71008_a(stack, this.func_77626_a(stack));
      }

      return stack;
   }

   public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
      World world = player.field_70170_p;
      Hero hero;
      if (Vars.AIMING_TIMER.get(player) >= 1.0F && (hero = HeroTracker.get(player)) != null && hero.hasPermission(player, "USE_HEAT_GUN")) {
         double range = Rule.RANGE_HEATGUN.get(player, hero).floatValue();
         MovingObjectPosition mop = Raytrace.rayTrace(player, range, 0, 1.0F);
         if (mop != null) {
            if (mop.field_72313_a == MovingObjectType.BLOCK && !player.field_70170_p.field_72995_K) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
               int x = mop.field_72311_b + dir.offsetX;
               int y = mop.field_72312_c + dir.offsetY;
               int z = mop.field_72309_d + dir.offsetZ;
               if (GriefRules.HEATGUN.get()) {
                  if (player.func_82247_a(x, y, z, mop.field_72310_e, stack)
                     && world.func_147437_c(x, y, z)
                     && world.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d)
                        .isFlammable(world, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, dir)) {
                     world.func_147449_b(x, y, z, Blocks.field_150480_ab);
                  } else if (FiskServerUtils.canEntityEdit(player, mop, stack)) {
                     Griefing.melt(world, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, 7);
                  }
               }
            } else if (mop.field_72308_g != null) {
               if (mop.field_72308_g.func_70097_a(ModDamageSources.BURN.apply(player), Rule.DMG_HEATGUN.get(player, hero))) {
                  SHHelper.ignite(mop.field_72308_g, 5);
               }

               ModifierMetalSkin.HeatSource.HEAT_GUN.applyHeat(mop.field_72308_g);
            }
         }

         if (player.field_70170_p.field_72995_K) {
            double length = mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range;
            float spread = 0.2F;
            float motion = 0.05F;
            Vec3 src = Vectors.getOffsetCoords(player, -0.375, -0.05, 0.8);
            Vec3 dest = Vectors.getOffsetCoords(player, 0.0, 0.0, length);
            length = src.func_72438_d(dest);

            for (double point = 0.0; point <= length; point += 0.15) {
               Vec3 vec3 = Vectors.interpolateD(dest, src, point);
               SHParticleType.SHORT_FLAME
                  .spawn(
                     vec3.field_72450_a + (Math.random() - 0.5) * spread,
                     vec3.field_72448_b + (Math.random() - 0.5) * spread,
                     vec3.field_72449_c + (Math.random() - 0.5) * spread,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion
                  );
            }
         }
      } else {
         player.func_71034_by();
      }
   }

   public int func_77626_a(ItemStack stack) {
      return 72000;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }
}
