package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.util.DamageSource;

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
      if (source.func_151517_h()) {
         t.func_151518_m();
      }

      if (source.func_76350_n()) {
         t.func_76351_m();
      }

      if (source.func_94541_c()) {
         t.func_94540_d();
      }

      if (source.func_76347_k()) {
         t.func_76361_j();
      }

      if (source.func_82725_o()) {
         t.func_82726_p();
      }

      if (source.func_76352_a()) {
         t.func_76349_b();
      }

      if (source.func_76363_c()) {
         t.func_76348_h();
      }

      if (source.func_76357_e()) {
         t.func_76359_i();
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
