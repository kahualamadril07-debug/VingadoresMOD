package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

public class EntityAIOwnerHurtByTarget2 extends EntityAITarget {
   EntityIronMan theIronMan;
   EntityLivingBase theOwnerAttacker;
   private int revenge;

   public EntityAIOwnerHurtByTarget2(EntityIronMan entity) {
      super(entity, false);
      this.theIronMan = entity;
      this.func_75248_a(1);
   }

   public boolean func_75250_a() {
      EntityLivingBase owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      this.theOwnerAttacker = owner.func_70643_av();
      int i = owner.func_142015_aE();
      return i != this.revenge && this.func_75296_a(this.theOwnerAttacker, false);
   }

   public void func_75249_e() {
      this.field_75299_d.func_70624_b(this.theOwnerAttacker);
      EntityLivingBase owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.revenge = owner.func_142015_aE();
      }

      super.func_75249_e();
   }
}
