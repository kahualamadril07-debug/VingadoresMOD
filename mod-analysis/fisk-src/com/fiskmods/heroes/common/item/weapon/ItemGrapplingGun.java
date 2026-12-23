package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingHook;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingPair;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemGrapplingGun extends ItemUntextured implements IPunchWeapon {
   public ItemGrapplingGun() {
      this.func_77625_d(1);
      this.func_77656_e(256);
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d;
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (SHHelper.hasPermission(player, "USE_GRAPPLING_GUN") && !Vars.GLIDING.get(player)) {
         if (!world.field_72995_K) {
            Entity entity = null;

            for (Entity e : world.field_72996_f) {
               if (e instanceof EntityGrapplingHook && !(e instanceof EntityGrapplingPair)) {
                  EntityGrapplingHook hook = (EntityGrapplingHook)e;
                  if (hook.func_70089_S() && hook.getShooter() == player && hook.hookedEntity != null) {
                     entity = new EntityGrapplingPair(world, player, hook.hookedEntity);
                     hook.func_70106_y();
                     break;
                  }
               }
            }

            if (entity == null) {
               entity = new EntityGrapplingHook(world, player);
            }

            world.func_72838_d(entity);
         }

         stack.func_77972_a(1, player);
      }

      return stack;
   }
}
