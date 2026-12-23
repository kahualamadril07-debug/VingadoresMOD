package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

public class EntityAIOwnerHurtTarget2 extends EntityAITarget {
   EntityIronMan theIronMan;
   EntityLivingBase theTarget;
   private int attackTime;

   public EntityAIOwnerHurtTarget2(EntityIronMan entity) {
      super(entity, false);
      this.theIronMan = entity;
      this.func_75248_a(1);
   }

   public boolean func_75250_a() {
      EntityLivingBase owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      this.theTarget = owner.func_110144_aD();
      int i = owner.func_142013_aG();
      return i != this.attackTime && this.func_75296_a(this.theTarget, false);
   }

   public void func_75249_e() {
      this.field_75299_d.func_70624_b(this.theTarget);
      EntityLivingBase owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.attackTime = owner.func_142013_aG();
      }

      super.func_75249_e();
   }
}
