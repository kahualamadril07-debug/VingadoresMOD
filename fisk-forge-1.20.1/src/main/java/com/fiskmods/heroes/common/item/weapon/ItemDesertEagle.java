package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ItemDesertEagle extends ItemDualOptGun implements IScopeWeapon {
   public ItemDesertEagle() {
      super(
         Rule.AMMO_DESERTEAGLE,
         Rule.RANGE_DESERTEAGLE,
         Rule.SPREAD_DESERTEAGLE,
         Rule.COOLDOWN_DESERTEAGLE,
         Rule.TICKS_RELOAD_DESERT_EAGLE,
         Rule.DMGMULT_DESERTEAGLE,
         Rule.RECOIL_DESERTEAGLE
      );
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile projectile, LivingEntity entity, ItemStack stack, boolean isFirstPerson) {
      BodyPart part = this.getSide(projectile);
      double m = part == BodyPart.RIGHT_ARM ? -1.0 : 1.0;
      Vec3 v;
      if (isFirstPerson) {
         float f = Vars.SCOPE_TIMER.get(entity);
         v = Vec3.createVectorHelper(m * 4.7 * (1.0F - f), 3.75 - f * 2.75, -13.0F - f * 2.0F);
      } else {
         v = Vec3.createVectorHelper(m * 0.5, 13.0, -3.0);
      }

      return Pair.of(part, v);
   }

   @Override
   protected void shoot(LivingEntity entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      super.shoot(entity, iter, stack, side);
      entity.playSound(SHSounds.ITEM_GUN_DEAGLE_SHOOT.toString(), 4.0F, 1.0F / (itemRand.nextFloat() * 0.3F + 0.7F));
   }
}
