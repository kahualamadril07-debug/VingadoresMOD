// Port fiel de ItemDesertEagle (1.7.10): pistola pesada dual com mira (scope).
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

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

   @OnlyIn(Dist.CLIENT)
   @Override
   public Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile projectile, LivingEntity entity, ItemStack stack, boolean isFirstPerson) {
      BodyPart part = this.getSide(projectile);
      double m = part == BodyPart.RIGHT_ARM ? -1.0 : 1.0;
      Vec3 v;
      if (isFirstPerson) {
         float f = Vars.SCOPE_TIMER.get(entity);
         v = new Vec3(m * 4.7 * (1.0F - f), 3.75 - f * 2.75, -13.0F - f * 2.0F);
      } else {
         v = new Vec3(m * 0.5, 13.0, -3.0);
      }

      return Pair.of(part, v);
   }

   @Override
   protected void shoot(LivingEntity entity, HeroIteration iter, ItemStack stack, SplitShort side) {
      super.shoot(entity, iter, stack, side);
      entity.level()
         .playSound(null, entity.blockPosition(), SHSounds.ITEM_GUN_DEAGLE_SHOOT.getEvent(), SoundSource.PLAYERS, 4.0F, 1.0F / (entity.getRandom().nextFloat() * 0.3F + 0.7F));
   }
}
