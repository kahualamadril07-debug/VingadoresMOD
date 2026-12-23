package com.fiskmods.heroes.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityGrappleRope extends Entity {
   public EntityLivingBase entity;
   public EntityPlayer player;
   public int primaryColor = 8349260;
   public int secondaryColor = 5916470;

   public EntityGrappleRope(World world) {
      super(world);
      this.field_70145_X = true;
      this.field_70155_l = 10.0;
      this.field_70158_ak = true;
      this.field_70156_m = false;
      this.func_70105_a(0.1F, 0.1F);
   }

   public EntityGrappleRope(World world, EntityLivingBase entity, EntityPlayer player) {
      this(world);
      this.entity = entity;
      this.player = player;
      this.func_70012_b(
         entity.field_70165_t, entity.field_70163_u + entity.field_70131_O / 2.0F, entity.field_70161_v, entity.field_70177_z, entity.field_70125_A
      );
   }

   public EntityGrappleRope setColor(int primary, int secondary) {
      this.primaryColor = primary;
      this.secondaryColor = secondary;
      return this;
   }

   public void func_70071_h_() {
      if (this.field_70173_aa > 1) {
         this.func_70106_y();
      }
   }

   public void func_70037_a(NBTTagCompound nbt) {
   }

   public void func_70014_b(NBTTagCompound nbt) {
   }

   protected void func_70088_a() {
   }
}
