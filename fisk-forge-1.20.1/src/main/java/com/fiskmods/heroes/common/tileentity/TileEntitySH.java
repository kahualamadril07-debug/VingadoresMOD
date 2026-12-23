package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.util.SHTileHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class TileEntitySH extends BlockEntity {
   public TileEntitySH() {
   }

   public final void readFromNBT(CompoundTag nbt) {
      super.readFromNBT(nbt);
      this.readCustomNBT(nbt);
   }

   public final void writeToNBT(CompoundTag nbt) {
      super.writeToNBT(nbt);
      this.writeCustomNBT(nbt);
   }

   public void markBlockForUpdate() {
      this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
   }

   public Packet getDescriptionPacket() {
      CompoundTag tag = new CompoundTag();
      this.writeCustomNBT(tag);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, tag);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readCustomNBT(pkt.getNbtCompound());
   }

   public void markDirty() {
      super.markDirty();
      BlockEntity tile = SHTileHelper.getTileBase(this);
      if (tile == this) {
         int y = this.yCoord;

         while (SHTileHelper.getTileBase(this.worldObj.getTileEntity(this.xCoord, ++y, this.zCoord)) == this) {
            this.worldObj.markBlockForUpdate(this.xCoord, y, this.zCoord);
         }
      } else if (tile != null) {
         this.worldObj.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord);
      }

      this.markBlockForUpdate();
   }

   protected abstract void writeCustomNBT(CompoundTag var1);

   protected abstract void readCustomNBT(CompoundTag var1);
}
