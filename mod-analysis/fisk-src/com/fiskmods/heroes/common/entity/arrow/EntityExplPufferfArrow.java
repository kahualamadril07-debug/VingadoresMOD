package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityExplPufferfArrow extends EntityPufferfishArrow {
   private int fuse = 30;

   public EntityExplPufferfArrow(World world) {
      super(world);
   }

   public EntityExplPufferfArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityExplPufferfArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityExplPufferfArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.update();
   }

   @Override
   public void inEntityUpdate(EntityLivingBase living) {
      super.inEntityUpdate(living);
      this.update();
   }

   protected void update() {
      if (this.field_70252_j == 1) {
         this.func_85030_a(SHSounds.ENTITY_ARROW_PUFFERFISH_PRIMED.toString(), 1.0F, 1.0F);
      } else if (this.field_70252_j > this.fuse) {
         if (!this.field_70170_p.field_72995_K) {
            this.field_70170_p.func_72876_a(this.getShooter(), this.field_70165_t, this.field_70163_u, this.field_70161_v, 1.5F, false);
            this.func_70106_y();
         }
      } else if (this.field_70252_j > 1) {
         this.field_70170_p.func_72869_a("smoke", this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void func_70037_a(NBTTagCompound compound) {
      super.func_70037_a(compound);
      if (compound.func_150297_b("Fuse", 99)) {
         this.fuse = compound.func_74765_d("Fuse");
      }
   }

   @Override
   public void func_70014_b(NBTTagCompound compound) {
      super.func_70014_b(compound);
      compound.func_74777_a("Fuse", (short)this.fuse);
   }

   @Override
   public void func_70100_b_(EntityPlayer player) {
      if (player == this.getShooter()) {
         super.func_70100_b_(player);
      }
   }
}
