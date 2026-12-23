package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.world.damagesource.DamageSource;

public interface IExtendedDamage<T extends DamageSource & IExtendedDamage<T>> {
   ExtendedDamage getExtendedDamage();

   default T put(DamageType type, float fraction) {
      this.getExtendedDamage().put(type, fraction);
      return (T)this;
   }

   default T put(DamageType type1, float fraction1, DamageType type2, float fraction2) {
      this.getExtendedDamage().put(type1, fraction1);
      this.getExtendedDamage().put(type2, fraction2);
      return (T)this;
   }

   default T inherit(DamageSource source) {
      T t = (T)this;
      if (source.isDamageAbsolute()) {
         t.setDamageIsAbsolute();
      }

      if (source.isDifficultyScaled()) {
         t.setDifficultyScaled();
      }

      if (source.isExplosion()) {
         t.setExplosion();
      }

      if (source.isFireDamage()) {
         t.setFireDamage();
      }

      if (source.isMagicDamage()) {
         t.setMagicDamage();
      }

      if (source.isProjectile()) {
         t.setProjectile();
      }

      if (source.isUnblockable()) {
         t.setDamageBypassesArmor();
      }

      if (source.canHarmInCreative()) {
         t.setDamageAllowedInCreativeMode();
      }

      return t;
   }

   default T inherit(DamageProfile profile) {
      profile.types().forEach(this.getExtendedDamage()::put);
      return (T)this;
   }

   default T setIndirect() {
      this.getExtendedDamage().setIndirect();
      return (T)this;
   }

   default boolean isIndirect() {
      return this.getExtendedDamage().isIndirect();
   }

   default T setMelee() {
      this.getExtendedDamage().setMelee();
      return (T)this;
   }

   default boolean isMelee() {
      return this.getExtendedDamage().isMelee();
   }

   default DamageSource setExplosion() {
      this.getExtendedDamage().put(DamageType.EXPLOSION, 1.0F);
      return (DamageSource)this;
   }

   default boolean isExplosion() {
      return this.getExtendedDamage().get(DamageType.EXPLOSION) >= 0.5F;
   }

   default DamageSource setFireDamage() {
      this.getExtendedDamage().put(DamageType.FIRE, 1.0F);
      return (DamageSource)this;
   }

   default boolean isFireDamage() {
      return this.getExtendedDamage().get(DamageType.FIRE) >= 0.5F;
   }

   default DamageSource setMagicDamage() {
      this.getExtendedDamage().put(DamageType.MAGIC, 1.0F);
      return (DamageSource)this;
   }

   default boolean isMagicDamage() {
      return this.getExtendedDamage().get(DamageType.MAGIC) >= 0.5F;
   }
}
