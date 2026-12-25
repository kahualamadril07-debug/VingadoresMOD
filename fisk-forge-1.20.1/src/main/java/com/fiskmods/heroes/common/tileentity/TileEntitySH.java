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

   public final void save(CompoundTag nbt) {
      super.save(nbt);
      this.writeCustomNBT(nbt);
   }

   public void sendBlockUpdated() {
      this.level.sendBlockUpdated(this.x, this.y, this.z);
   }

   public Packet getDescriptionPacket() {
      CompoundTag tag = new CompoundTag();
      this.writeCustomNBT(tag);
      return new ClientboundBlockEntityDataPacket(this.x, this.y, this.z, 1, tag);
   }

   public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
      this.readCustomNBT(pkt.getNbtCompound());
   }

   public void markDirty() {
      super.markDirty();
      BlockEntity tile = SHTileHelper.getTileBase(this);
      if (tile == this) {
         int y = this.y;

         while (SHTileHelper.getTileBase(this.level.getBlockEntity(this.x, ++y, this.z)) == this) {
            this.level.sendBlockUpdated(this.x, y, this.z);
         }
      } else if (tile != null) {
         this.level.sendBlockUpdated(tile.x, tile.y, tile.z);
      }

      this.sendBlockUpdated();
   }

   protected abstract void writeCustomNBT(CompoundTag var1);

   protected abstract void readCustomNBT(CompoundTag var1);
}
