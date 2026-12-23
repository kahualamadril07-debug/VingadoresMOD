package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingHook;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingPair;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemGrapplingGun extends ItemUntextured implements IPunchWeapon {
   public ItemGrapplingGun() {
      this.setMaxStackSize(1);
      this.setMaxDurability(256);
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (SHHelper.hasPermission(player, "USE_GRAPPLING_GUN") && !Vars.GLIDING.get(player)) {
         if (!world.isRemote) {
            Entity entity = null;

            for (Entity e : world.loadedEntityList) {
               if (e instanceof EntityGrapplingHook && !(e instanceof EntityGrapplingPair)) {
                  EntityGrapplingHook hook = (EntityGrapplingHook)e;
                  if (hook.isEntityAlive() && hook.getShooter() == player && hook.hookedEntity != null) {
                     entity = new EntityGrapplingPair(world, player, hook.hookedEntity);
                     hook.setDead();
                     break;
                  }
               }
            }

            if (entity == null) {
               entity = new EntityGrapplingHook(world, player);
            }

            world.spawnEntityInWorld(entity);
         }

         stack.damageItem(1, player);
      }

      return stack;
   }
}
