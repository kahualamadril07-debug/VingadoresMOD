package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

public class TileEntityCreetleJar extends TileEntitySH {
   public static final int MAX_FOOD = 8;
   private EntityCreetle creetle;
   private String customName;
   private int foodLevel;
   private int power;

   public TileEntityCreetleJar() {
   }

   public void func_145845_h() {
      if (this.creetle != null) {
         this.creetle.field_70722_aY = this.creetle.field_70721_aZ;
         double d0 = Math.min(Math.abs((this.creetle.field_70761_aq - this.creetle.field_70760_ar) * 0.15), 0.7);
         this.creetle.field_70721_aZ = (float)(this.creetle.field_70721_aZ + (d0 - this.creetle.field_70721_aZ) * 0.4F);
         this.creetle.field_70754_ba = this.creetle.field_70754_ba + this.creetle.field_70721_aZ;
         this.creetle.field_82151_R = (float)(this.creetle.field_82151_R + d0 * 0.1);
         if (this.creetle.field_82151_R > SHReflection.nextStepDistanceField.get(this.creetle).intValue()) {
            SHReflection.nextStepDistanceField.set(this.creetle, (int)this.creetle.field_82151_R + 1);
            this.creetle.func_145780_a(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q());
         }

         this.creetle.field_70126_B = this.creetle.field_70177_z;
         this.creetle.field_70758_at = this.creetle.field_70759_as;
         this.creetle.field_70760_ar = this.creetle.field_70761_aq;
         this.creetle.field_70127_C = this.creetle.field_70125_A;
         EntityPlayer player = null;
         float range = 8.0F * (1.0F + this.getFoodLevel() / 8.0F);
         double maxDist = -1.0;

         for (EntityPlayer player1 : this.field_145850_b.field_73010_i) {
            if (this.customName == null || this.customName.equals(player1.func_70005_c_())) {
               double dist = player1.func_70092_e(this.field_145851_c + 0.5F, this.field_145848_d + 0.5F, this.field_145849_e + 0.5F);
               if (dist < range * range && (maxDist == -1.0 || dist < maxDist)) {
                  maxDist = dist;
                  player = player1;
               }
            }
         }

         if (player != null) {
            this.creetle.func_70671_ap().func_75651_a(player, 20.0F, 20.0F);
            this.creetle.setAngry(true);
            double dist = player.func_70011_f(this.field_145851_c + 0.5F, this.field_145848_d + 0.5F, this.field_145849_e + 0.5F) - 0.5;
            int i = 16 - MathHelper.func_76143_f(dist / range * 15.0);
            if (this.power != i) {
               this.power = i;
               this.func_70296_d();
            }
         } else {
            this.creetle.setAngry(false);
            if (this.power != 0) {
               this.power = 0;
               this.func_70296_d();
            }
         }

         if (this.field_145850_b.field_73012_v.nextInt(1000) < ++this.creetle.field_70757_a) {
            this.creetle.field_70757_a = -this.creetle.func_70627_aG();
            this.creetle.func_70642_aH();
         }

         this.creetle.func_70671_ap().func_75649_a();
         this.creetle.field_70761_aq = this.creetle.field_70759_as;
         this.creetle.field_70122_E = true;

         while (this.creetle.field_70177_z - this.creetle.field_70126_B < -180.0F) {
            this.creetle.field_70126_B -= 360.0F;
         }

         while (this.creetle.field_70177_z - this.creetle.field_70126_B >= 180.0F) {
            this.creetle.field_70126_B += 360.0F;
         }

         while (this.creetle.field_70761_aq - this.creetle.field_70760_ar < -180.0F) {
            this.creetle.field_70760_ar -= 360.0F;
         }

         while (this.creetle.field_70761_aq - this.creetle.field_70760_ar >= 180.0F) {
            this.creetle.field_70760_ar += 360.0F;
         }

         while (this.creetle.field_70125_A - this.creetle.field_70127_C < -180.0F) {
            this.creetle.field_70127_C -= 360.0F;
         }

         while (this.creetle.field_70125_A - this.creetle.field_70127_C >= 180.0F) {
            this.creetle.field_70127_C += 360.0F;
         }

         while (this.creetle.field_70759_as - this.creetle.field_70758_at < -180.0F) {
            this.creetle.field_70758_at -= 360.0F;
         }

         while (this.creetle.field_70759_as - this.creetle.field_70758_at >= 180.0F) {
            this.creetle.field_70758_at += 360.0F;
         }
      }
   }

   public EntityCreetle getCreetle() {
      return this.creetle;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public void setFoodLevel(int foodLevel) {
      this.foodLevel = foodLevel;
   }

   public int getPower() {
      return this.power;
   }

   public float getScale() {
      return 0.8F + 1.2F * (this.getFoodLevel() / 8.0F);
   }

   public String getCustomName() {
      return this.customName;
   }

   public void setCustomName(String customName) {
      this.customName = customName;
   }

   public void feed() {
      if (++this.foodLevel >= 8) {
         EntityCreetle entity = new EntityCreetle(this.field_145850_b);
         entity.setSize(2);
         entity.func_70012_b(
            this.creetle.field_70165_t, this.creetle.field_70163_u, this.creetle.field_70161_v, this.creetle.field_70761_aq, this.creetle.field_70125_A
         );
         entity.field_70761_aq = this.creetle.field_70761_aq;
         if (this.customName != null) {
            entity.func_94058_c(this.customName);
         }

         this.field_145850_b.func_147480_a(this.field_145851_c, this.field_145848_d, this.field_145849_e, false);
         this.field_145850_b.func_72838_d(entity);
      } else {
         this.func_70296_d();
      }
   }

   public void func_145829_t() {
      super.func_145829_t();
      if (this.creetle == null) {
         this.creetle = new EntityCreetle(this.field_145850_b);
      }

      this.creetle.func_70012_b(this.field_145851_c + 0.5, this.field_145848_d, this.field_145849_e + 0.5, 0.0F, 0.0F);
   }

   public void func_145843_s() {
      super.func_145843_s();
      if (this.creetle != null) {
         this.creetle.func_70106_y();
         this.creetle = null;
      }
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
      nbt.func_74768_a("Food", this.foodLevel);
      nbt.func_74768_a("Power", this.power);
      if (this.customName != null) {
         nbt.func_74778_a("CustomName", this.customName);
      }
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
      this.foodLevel = nbt.func_74762_e("Food");
      this.power = nbt.func_74762_e("Power");
      if (nbt.func_150297_b("CustomName", 8)) {
         this.customName = nbt.func_74779_i("CustomName");
      }
   }
}
