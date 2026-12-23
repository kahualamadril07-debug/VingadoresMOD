package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIFollowOwner2 extends EntityAIBase {
   private EntityIronMan theIronMan;
   private EntityLivingBase theOwner;
   World theWorld;
   private double field_75336_f;
   private PathNavigate petPathfinder;
   private int field_75343_h;
   float maxDist;
   float minDist;
   private boolean field_75344_i;

   public EntityAIFollowOwner2(EntityIronMan entity, double d, float min, float max) {
      this.theIronMan = entity;
      this.theWorld = entity.field_70170_p;
      this.field_75336_f = d;
      this.petPathfinder = entity.func_70661_as();
      this.minDist = min;
      this.maxDist = max;
      this.func_75248_a(3);
   }

   public boolean func_75250_a() {
      EntityLivingBase entitylivingbase = this.theIronMan.getOwner();
      if (entitylivingbase == null) {
         return false;
      }

      if (Vars.SUIT_OPEN.get(this.theIronMan)) {
         return false;
      }

      if (this.theIronMan.func_70068_e(entitylivingbase) < this.minDist * this.minDist) {
         return false;
      }

      this.theOwner = entitylivingbase;
      return true;
   }

   public boolean func_75253_b() {
      return !this.petPathfinder.func_75500_f()
         && this.theIronMan.func_70068_e(this.theOwner) > this.maxDist * this.maxDist
         && !Vars.SUIT_OPEN.get(this.theIronMan);
   }

   public void func_75249_e() {
      this.field_75343_h = 0;
      this.field_75344_i = this.theIronMan.func_70661_as().func_75486_a();
      this.theIronMan.func_70661_as().func_75491_a(false);
   }

   public void func_75251_c() {
      this.theOwner = null;
      this.petPathfinder.func_75499_g();
      this.theIronMan.func_70661_as().func_75491_a(this.field_75344_i);
   }

   public void func_75246_d() {
      this.theIronMan.func_70671_ap().func_75651_a(this.theOwner, 10.0F, this.theIronMan.func_70646_bf());
      if (!Vars.SUIT_OPEN.get(this.theIronMan) && --this.field_75343_h <= 0) {
         this.field_75343_h = 10;
         if (!this.petPathfinder.func_75497_a(this.theOwner, this.field_75336_f)
            && !this.theIronMan.func_110167_bD()
            && this.theIronMan.func_70068_e(this.theOwner) >= 144.0) {
            int i = MathHelper.func_76128_c(this.theOwner.field_70165_t) - 2;
            int j = MathHelper.func_76128_c(this.theOwner.field_70161_v) - 2;
            int k = MathHelper.func_76128_c(this.theOwner.field_70121_D.field_72338_b);

            for (int l = 0; l <= 4; l++) {
               for (int i1 = 0; i1 <= 4; i1++) {
                  if ((l < 1 || i1 < 1 || l > 3 || i1 > 3)
                     && World.func_147466_a(this.theWorld, i + l, k - 1, j + i1)
                     && !this.theWorld.func_147439_a(i + l, k, j + i1).func_149721_r()
                     && !this.theWorld.func_147439_a(i + l, k + 1, j + i1).func_149721_r()) {
                     this.theIronMan.func_70012_b(i + l + 0.5F, k, j + i1 + 0.5F, this.theIronMan.field_70177_z, this.theIronMan.field_70125_A);
                     this.petPathfinder.func_75499_g();
                     return;
                  }
               }
            }
         }
      }
   }
}
