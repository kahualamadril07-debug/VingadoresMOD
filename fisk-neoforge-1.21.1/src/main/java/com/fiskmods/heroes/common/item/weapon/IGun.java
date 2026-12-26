package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de IGun (1.7.10).
 * Adaptacao: getRange/getSpread/getCooldownTime viram defaults 0 (assinaturas originais;
 * valores reais nas armas concretas na fase de armas).
 */
public interface IGun extends IReloadableWeapon {
   String TAG_TYPE = "AmmoType";

   default float getRange(ItemStack stack, LivingEntity entity) {
      return 0.0F;
   }

   default float getSpread(ItemStack stack, LivingEntity entity) {
      return 0.0F;
   }

   default int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return 0;
   }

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

   // fiel: tipo de bala do NBT "AmmoType" (short & 65535)
   public static Bullet getBulletType(ItemStack stack) {
      net.minecraft.nbt.CompoundTag tag = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return tag != null && tag.contains("AmmoType", 99) ? new Bullet(tag.getShort("AmmoType") & 65535) : null;
   }

   static Bullet getPreferredBulletType(ItemStack stack) {
      return IReloadableWeapon.getAmmo(stack) > 0 ? getBulletType(stack) : null;
   }

   static ItemStack setBulletType(ItemStack stack, Bullet type) {
      if (type == null) {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).remove("AmmoType");
         return stack;
      } else {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putShort("AmmoType", (short)type.hash);
         return stack;
      }
   }
}
