package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.damagesource.DamageSource;

public class DamageSourceSH extends DamageSource implements IExtendedDamage<DamageSourceSH> {
   private ExtendedDamage extendedDamage = new ExtendedDamage();

   public DamageSourceSH(String s) {
      super("fiskheroes." + s);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }

   public DamageSource setExplosion() {
      return IExtendedDamage.super.setExplosion();
   }

   public boolean isExplosion() {
      return IExtendedDamage.super.isExplosion();
   }

   public DamageSource setFireDamage() {
      return IExtendedDamage.super.setFireDamage();
   }

   public boolean isFireDamage() {
      return IExtendedDamage.super.isFireDamage();
   }

   public DamageSource setMagicDamage() {
      return IExtendedDamage.super.setMagicDamage();
   }

   public boolean isMagicDamage() {
      return IExtendedDamage.super.isMagicDamage();
   }
}
