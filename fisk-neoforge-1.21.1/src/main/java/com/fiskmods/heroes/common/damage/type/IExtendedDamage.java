package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Port fiel de IExtendedDamage (1.7.10): fonte de dano estendida do mod — interface original integral
 * (getExtendedDamage/put×2/inherit(DamageSource)/inherit(DamageProfile)/setIndirect/isIndirect/
 * setMelee/isMelee/setExplosion/isExplosion/setFireDamage/isFireDamage/setMagicDamage/isMagicDamage).
 * 1.21.1: flags vanilla só-leitura lidas por tags do DamageType (datapack fase 7).
 */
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
      ExtendedDamage ext = ExtendedDamage.get(source);
      if (ext != null) {
         // fiel: propaga as flags do source original (1.7.10 lia da DamageSource vanilla)
         if (ext.isDamageBypassesInvulnerability()) {
            t.setDamageBypassesInvulnerability();
         }

         if (ext.isDamageBypassesArmor() || ext.isDamageAbsolute()) {
            t.setDamageBypassesArmor();
         }

         if (ext.isIndirect()) {
            t.setIndirect();
         }

         if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            t.setExplosion();
         }

         if (source.is(DamageTypeTags.IS_FIRE)) {
            t.setFireDamage();
         }

         if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
            t.setMagicDamage();
         }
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

   default DamageSource setDamageBypassesArmor() {
      this.getExtendedDamage().setDamageBypassesArmor();
      return (DamageSource)this;
   }

   default DamageSource setDamageIsAbsolute() {
      this.getExtendedDamage().setDamageIsAbsolute();
      return (DamageSource)this;
   }

   default DamageSource setDamageBypassesInvulnerability() {
      this.getExtendedDamage().setDamageBypassesInvulnerability();
      return (DamageSource)this;
   }

   default DamageSource setDamageAllowedInCreativeMode() {
      this.getExtendedDamage().setDamageAllowedInCreativeMode();
      return (DamageSource)this;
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
