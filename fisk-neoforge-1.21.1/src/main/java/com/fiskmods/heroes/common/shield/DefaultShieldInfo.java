package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel integral de DefaultShieldInfo (1.7.10). */
public class DefaultShieldInfo implements ShieldInfo {
   public DefaultShieldInfo() {
   }

   @Override
   public void onShieldHit(LivingEntity entity, ItemStack stack, float damage, boolean wasDestroyed) {
      entity.level()
         .playSound(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            SHSounds.ITEM_SHIELD_HIT.getEvent(),
            SoundSource.NEUTRAL,
            0.6F,
            (wasDestroyed ? 0.6F : 0.8F) + 0.1F * entity.level().random.nextFloat() - Math.min(damage, 10.0F) / 50.0F
         );
   }

   @Override
   public Shield getShield() {
      return Shield.DEFAULT;
   }

   @Override
   public Coverage getCoverage() {
      return Coverage.DEFAULT;
   }

   @Override
   public float getKnockback() {
      return 0.2F;
   }

   @Override
   public ShieldInfo.ShieldType getShieldType() {
      return ShieldInfo.ShieldType.ITEM;
   }
}
