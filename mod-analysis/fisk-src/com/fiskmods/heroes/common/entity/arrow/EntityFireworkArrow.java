package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityFireworkArrow extends EntityTrickArrow {
   private int fireworkAge;
   private int lifetime;
   private int strength;
   private float radius;

   public EntityFireworkArrow(World world) {
      super(world);
   }

   public EntityFireworkArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireworkArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireworkArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.fireworkAge++;
      if (this.fireworkAge > this.lifetime) {
         this.trigger(null);
      }
   }

   @Override
   public EntityTrickArrow setArrowItem(ItemStack stack) {
      boolean flag = stack != null && !ItemStack.func_77970_a(stack, this.getArrowItem());
      super.setArrowItem(stack);
      if (flag) {
         NBTTagCompound firework = this.getFireworksTag();
         List<Integer> types = new ArrayList<>();
         boolean flicker = false;
         boolean trail = false;
         int flight = 1;
         if (firework != null) {
            flight += firework.func_74771_c("Flight");
            if (firework.func_150297_b("Explosions", 9)) {
               NBTTagList explosions = firework.func_150295_c("Explosions", 10);

               for (int i = 0; i < explosions.func_74745_c(); i++) {
                  NBTTagCompound tag = explosions.func_150305_b(i);
                  flicker |= tag.func_74767_n("Flicker");
                  trail |= tag.func_74767_n("Trail");
                  types.add(Integer.valueOf(tag.func_74771_c("Type")));
               }
            }
         }

         this.lifetime = (10 * flight + this.field_70146_Z.nextInt(6) + this.field_70146_Z.nextInt(7)) / 2;
         this.strength = 120;
         if (flicker) {
            this.strength += 20;
         }

         if (trail) {
            this.strength += 30;
         }

         for (Integer type : types) {
            switch (type) {
               case 1:
                  this.radius = Math.max(this.radius, 8.0F);
                  break;
               case 2:
                  this.radius = Math.max(this.radius, 5.0F);
                  break;
               case 3:
               default:
                  this.radius = Math.max(this.radius, 4.0F);
                  break;
               case 4:
                  this.strength += 20;
                  this.radius = Math.max(this.radius, 3.0F);
            }
         }
      }

      return this;
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      this.field_70159_w = 0.0;
      this.field_70181_x = 0.0;
      this.field_70179_y = 0.0;
      if (mop.field_72308_g != null && mop.field_72307_f != null) {
         double x = mop.field_72307_f.field_72450_a;
         double y = mop.field_72307_f.field_72448_b + mop.field_72308_g.field_70131_O / 2.0F;
         double z = mop.field_72307_f.field_72449_c;
         float f = 0.5F;
         this.field_70165_t = this.field_70165_t + (x - this.field_70165_t) * f;
         this.field_70163_u = this.field_70163_u + (y - this.field_70163_u) * f;
         this.field_70161_v = this.field_70161_v + (z - this.field_70161_v) * f;
      }

      this.trigger(mop.field_72308_g);
   }

   @Override
   public boolean onCaught(EntityLivingBase entity) {
      this.trigger(entity);
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void func_70103_a(byte b) {
      if (b == 17 && this.field_70170_p.field_72995_K && this.getArrowItem() != null) {
         NBTTagCompound firework = this.getFireworksTag();
         if (firework != null) {
            this.field_70170_p
               .func_92088_a(this.field_70165_t, this.field_70163_u, this.field_70161_v, this.field_70159_w, this.field_70181_x, this.field_70179_y, firework);
         }
      }

      super.func_70103_a(b);
   }

   public void trigger(Entity entityHit) {
      if (!this.field_70170_p.field_72995_K) {
         this.field_70170_p.func_72960_a(this, (byte)17);
         this.func_70106_y();
      }

      if (this.radius > 0.0F) {
         AxisAlignedBB aabb = this.field_70121_D
            .func_72314_b(this.radius, this.radius, this.radius)
            .func_72331_e(this.field_70130_N / 2.0F, this.field_70131_O / 2.0F, this.field_70130_N / 2.0F);
         List<EntityLivingBase> list = this.field_70170_p.func_72872_a(EntityLivingBase.class, aabb);
         EntityLivingBase shooter = null;
         if (this.getShooter() instanceof EntityLivingBase) {
            shooter = (EntityLivingBase)this.getShooter();
         }

         for (EntityLivingBase entity : list) {
            if (entity instanceof EntityCreeper) {
               ((EntityCreeper)entity).func_146079_cb();
            } else {
               float amount = entity == entityHit ? 1.0F : FiskMath.getScaledDistance(Vectors.centerOf(this), Vectors.centerOf(entity), this.radius);
               StatusEffect.add(entity, StatEffect.FLASHBANG, MathHelper.func_76123_f(amount * this.strength), 0);
            }
         }
      }
   }

   public NBTTagCompound getFireworksTag() {
      NBTTagCompound nbttagcompound = null;
      ItemStack stack = ItemTrickArrow.getItem(this.getArrowItem());
      if (stack == null) {
         stack = new ItemStack(Items.field_151152_bP);
         stack.func_77982_d(new NBTTagCompound());
      }

      if (stack != null && stack.func_77942_o()) {
         nbttagcompound = stack.func_77978_p().func_74775_l("Fireworks");
      }

      return nbttagcompound;
   }

   @Override
   public void func_70014_b(NBTTagCompound compound) {
      super.func_70014_b(compound);
      compound.func_74768_a("Life", this.fireworkAge);
      compound.func_74768_a("LifeTime", this.lifetime);
      compound.func_74768_a("Strength", this.strength);
      compound.func_74776_a("Radius", this.radius);
   }

   @Override
   public void func_70037_a(NBTTagCompound compound) {
      super.func_70037_a(compound);
      this.fireworkAge = compound.func_150297_b("Life", 3) ? compound.func_74762_e("Life") : this.fireworkAge;
      this.lifetime = compound.func_150297_b("LifeTime", 3) ? compound.func_74762_e("LifeTime") : this.lifetime;
      this.strength = compound.func_150297_b("Strength", 3) ? compound.func_74762_e("Strength") : this.strength;
      this.radius = compound.func_150297_b("Radius", 5) ? compound.func_74760_g("Radius") : this.radius;
   }
}
