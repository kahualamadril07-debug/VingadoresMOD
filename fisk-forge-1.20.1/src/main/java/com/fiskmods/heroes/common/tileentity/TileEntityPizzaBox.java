package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockPizzaBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;

public class TileEntityPizzaBox extends TileEntityPizza {
   public int rotation;
   private boolean isOpen;
   public float lidOpenTimer;
   public float prevLidOpenTimer;

   public TileEntityPizzaBox() {
   }

   public void updateEntity() {
      this.prevLidOpenTimer = this.lidOpenTimer;
      if (this.isOpen && this.lidOpenTimer == 0.0F) {
         this.worldObj
            .playSoundEffect(
               this.xCoord + 0.5,
               this.yCoord + 0.5,
               this.zCoord + 0.5,
               SHSounds.BLOCK_PIZZABOX_OPEN.toString(),
               0.5F,
               this.worldObj.rand.nextFloat() * 0.1F + 0.9F
            );
      }

      if (this.isOpen ? this.lidOpenTimer < 1.0F : this.lidOpenTimer > 0.0F) {
         if (this.isOpen && this.lidOpenTimer < 1.0F) {
            this.lidOpenTimer = Math.min(this.lidOpenTimer + 0.1F, 1.0F);
         } else if (!this.isOpen && this.lidOpenTimer > 0.0F) {
            this.lidOpenTimer = Math.max(this.lidOpenTimer - 0.1F, 0.0F);
         }

         if (this.prevLidOpenTimer >= 1.0F && this.lidOpenTimer < 1.0F) {
            this.worldObj
               .playSoundEffect(
                  this.xCoord + 0.5,
                  this.yCoord + 0.5,
                  this.zCoord + 0.5,
                  SHSounds.BLOCK_PIZZABOX_CLOSE.toString(),
                  0.5F,
                  this.worldObj.rand.nextFloat() * 0.1F + 0.9F
               );
         }
      }
   }

   public AABB getRenderBoundingBox() {
      float r = 0.5F;
      return AABB.getBoundingBox(
            this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1.5, this.zCoord + 1
         )
         .expand(r, r, r);
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.rotation = nbt.getByte("Rotation");
      this.isOpen = nbt.getBoolean("IsOpen");
      this.lidOpenTimer = this.isOpen ? 1.0F : 0.0F;
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.setByte("Rotation", (byte)this.rotation);
      nbt.setBoolean("IsOpen", this.isOpen);
   }

   public boolean receiveClientEvent(int key, int value) {
      if (key == 1) {
         this.isOpen = value > 0;
         return true;
      } else {
         return super.receiveClientEvent(key, value);
      }
   }

   public void invalidate() {
      this.updateContainingBlockInfo();
      super.invalidate();
   }

   public boolean isOpen() {
      return this.isOpen;
   }

   public void setOpen(boolean open) {
      this.isOpen = open;
      if (this.getBlockType() instanceof BlockPizzaBox) {
         this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), 1, open ? 1 : 0);
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
      }
   }
}
