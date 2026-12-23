package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class SuitShieldInfo implements ShieldInfo {
   private final ModifierEntry entry;

   public SuitShieldInfo(ModifierEntry entry) {
      this.entry = entry;
   }

   @Override
   public void onShieldHit(EntityLivingBase entity, ItemStack stack, float damage, boolean wasDestroyed) {
      if (!entity.field_70170_p.field_72995_K) {
         this.entry.dispatchSoundAtEntity(entity, wasDestroyed ? SoundTrigger.DISARM : SoundTrigger.DEFLECT);
      }
   }

   @Override
   public Shield getShield() {
      return this.entry.get(PowerProperty.SHIELD);
   }

   @Override
   public Coverage getCoverage() {
      return this.entry.get(PowerProperty.COVERAGE);
   }

   @Override
   public float getKnockback() {
      return this.entry.get(PowerProperty.KNOCKBACK);
   }

   @Override
   public ShieldInfo.ShieldType getShieldType() {
      return ShieldInfo.ShieldType.SUIT;
   }
}
