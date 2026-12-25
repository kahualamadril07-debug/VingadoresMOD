package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EntityDamageSourceIndirect;

public class EntityDamageSourceIndirectSH extends EntityDamageSourceIndirect implements IExtendedDamage<EntityDamageSourceIndirectSH> {
   private ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceIndirectSH(String s, Entity entity, Entity indirectEntity) {
      super("fiskheroes." + s, entity, indirectEntity);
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
