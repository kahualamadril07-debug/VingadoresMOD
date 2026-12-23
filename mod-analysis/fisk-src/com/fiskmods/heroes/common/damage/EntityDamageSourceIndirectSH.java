package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.ExtendedDamage;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

public class EntityDamageSourceIndirectSH extends EntityDamageSourceIndirect implements IExtendedDamage<EntityDamageSourceIndirectSH> {
   private ExtendedDamage extendedDamage = new ExtendedDamage();

   public EntityDamageSourceIndirectSH(String s, Entity entity, Entity indirectEntity) {
      super("fiskheroes." + s, entity, indirectEntity);
   }

   @Override
   public ExtendedDamage getExtendedDamage() {
      return this.extendedDamage;
   }

   public DamageSource func_94540_d() {
      return IExtendedDamage.super.setExplosion();
   }

   public boolean func_94541_c() {
      return IExtendedDamage.super.isExplosion();
   }

   public DamageSource func_76361_j() {
      return IExtendedDamage.super.setFireDamage();
   }

   public boolean func_76347_k() {
      return IExtendedDamage.super.isFireDamage();
   }

   public DamageSource func_82726_p() {
      return IExtendedDamage.super.setMagicDamage();
   }

   public boolean func_82725_o() {
      return IExtendedDamage.super.isMagicDamage();
   }
}
