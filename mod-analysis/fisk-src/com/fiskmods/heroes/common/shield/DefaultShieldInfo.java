package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class DefaultShieldInfo implements ShieldInfo {
   public DefaultShieldInfo() {
   }

   @Override
   public void onShieldHit(EntityLivingBase entity, ItemStack stack, float damage, boolean wasDestroyed) {
      entity.field_70170_p
         .func_72956_a(
            entity,
            SHSounds.ITEM_SHIELD_HIT.toString(),
            0.6F,
            (wasDestroyed ? 0.6F : 0.8F) + 0.1F * entity.func_70681_au().nextFloat() - Math.min(damage, 10.0F) / 50.0F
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
