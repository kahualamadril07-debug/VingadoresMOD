package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel integral de SuitShieldInfo (1.7.10). */
public class SuitShieldInfo implements ShieldInfo {
   private final ModifierEntry entry;

   public SuitShieldInfo(ModifierEntry entry) {
      this.entry = entry;
   }

   @Override
   public void onShieldHit(LivingEntity entity, ItemStack stack, float damage, boolean wasDestroyed) {
      if (!entity.level().isClientSide()) {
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
