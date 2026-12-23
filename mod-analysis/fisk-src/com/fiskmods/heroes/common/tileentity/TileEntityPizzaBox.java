package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockPizzaBox;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityPizzaBox extends TileEntityPizza {
   public int rotation;
   private boolean isOpen;
   public float lidOpenTimer;
   public float prevLidOpenTimer;

   public TileEntityPizzaBox() {
   }

   public void func_145845_h() {
      this.prevLidOpenTimer = this.lidOpenTimer;
      if (this.isOpen && this.lidOpenTimer == 0.0F) {
         this.field_145850_b
            .func_72908_a(
               this.field_145851_c + 0.5,
               this.field_145848_d + 0.5,
               this.field_145849_e + 0.5,
               SHSounds.BLOCK_PIZZABOX_OPEN.toString(),
               0.5F,
               this.field_145850_b.field_73012_v.nextFloat() * 0.1F + 0.9F
            );
      }

      if (this.isOpen ? this.lidOpenTimer < 1.0F : this.lidOpenTimer > 0.0F) {
         if (this.isOpen && this.lidOpenTimer < 1.0F) {
            this.lidOpenTimer = Math.min(this.lidOpenTimer + 0.1F, 1.0F);
         } else if (!this.isOpen && this.lidOpenTimer > 0.0F) {
            this.lidOpenTimer = Math.max(this.lidOpenTimer - 0.1F, 0.0F);
         }

         if (this.prevLidOpenTimer >= 1.0F && this.lidOpenTimer < 1.0F) {
            this.field_145850_b
               .func_72908_a(
                  this.field_145851_c + 0.5,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + 0.5,
                  SHSounds.BLOCK_PIZZABOX_CLOSE.toString(),
                  0.5F,
                  this.field_145850_b.field_73012_v.nextFloat() * 0.1F + 0.9F
               );
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      float r = 0.5F;
      return AxisAlignedBB.func_72330_a(
            this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1.5, this.field_145849_e + 1
         )
         .func_72314_b(r, r, r);
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
      super.readCustomNBT(nbt);
      this.rotation = nbt.func_74771_c("Rotation");
      this.isOpen = nbt.func_74767_n("IsOpen");
      this.lidOpenTimer = this.isOpen ? 1.0F : 0.0F;
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
      super.writeCustomNBT(nbt);
      nbt.func_74774_a("Rotation", (byte)this.rotation);
      nbt.func_74757_a("IsOpen", this.isOpen);
   }

   public boolean func_145842_c(int key, int value) {
      if (key == 1) {
         this.isOpen = value > 0;
         return true;
      } else {
         return super.func_145842_c(key, value);
      }
   }

   public void func_145843_s() {
      this.func_145836_u();
      super.func_145843_s();
   }

   public boolean isOpen() {
      return this.isOpen;
   }

   public void setOpen(boolean open) {
      this.isOpen = open;
      if (this.func_145838_q() instanceof BlockPizzaBox) {
         this.field_145850_b.func_147452_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q(), 1, open ? 1 : 0);
         this.field_145850_b.func_147459_d(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q());
      }
   }
}
