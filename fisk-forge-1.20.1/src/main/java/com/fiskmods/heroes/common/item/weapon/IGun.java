package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public interface IGun extends IReloadableWeapon {
   String TAG_TYPE = "AmmoType";

   float getRange(ItemStack var1, LivingEntity var2);

   float getSpread(ItemStack var1, LivingEntity var2);

   int getCooldownTime(ItemStack var1, LivingEntity var2, Hero var3);

   default float negateScope(LivingEntity entity, float f) {
      return entity != null ? f * (1.0F - 0.6F * Vars.SCOPE_TIMER.get(entity)) : f;
   }

   default ProjectileRay createRay(ItemStack stack, LivingEntity entity) {
      Bullet type = getBulletType(stack);
      float range = this.getRange(stack, entity);
      float spread = this.getSpread(stack, entity);
      float speed = 25.0F;
      if (type != null) {
         range *= type.getRange();
         spread /= type.getAccuracy();
         speed *= type.getSpeed();
      }

      return ProjectileRay.castFrom(entity, range, speed, 0.0, spread).setTrailLength(2);
   }

   static Bullet getBulletType(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().hasKey("AmmoType", 99)
         ? new Bullet(stack.getTagCompound().getShort("AmmoType") & 65535)
         : null;
   }

   static Bullet getPreferredBulletType(ItemStack stack) {
      return IReloadableWeapon.getAmmo(stack) > 0 ? getBulletType(stack) : null;
   }

   static ItemStack setBulletType(ItemStack stack, Bullet type) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      if (type == null) {
         stack.getTagCompound().removeTag("AmmoType");
         return stack;
      } else {
         stack.getTagCompound().setShort("AmmoType", (short)type.hash);
         return stack;
      }
   }
}
