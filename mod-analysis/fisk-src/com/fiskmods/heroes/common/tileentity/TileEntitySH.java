package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.util.SHTileHelper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public abstract class TileEntitySH extends TileEntity {
   public TileEntitySH() {
   }

   public final void func_145839_a(NBTTagCompound nbt) {
      super.func_145839_a(nbt);
      this.readCustomNBT(nbt);
   }

   public final void func_145841_b(NBTTagCompound nbt) {
      super.func_145841_b(nbt);
      this.writeCustomNBT(nbt);
   }

   public void markBlockForUpdate() {
      this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
   }

   public Packet func_145844_m() {
      NBTTagCompound tag = new NBTTagCompound();
      this.writeCustomNBT(tag);
      return new S35PacketUpdateTileEntity(this.field_145851_c, this.field_145848_d, this.field_145849_e, 1, tag);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readCustomNBT(pkt.func_148857_g());
   }

   public void func_70296_d() {
      super.func_70296_d();
      TileEntity tile = SHTileHelper.getTileBase(this);
      if (tile == this) {
         int y = this.field_145848_d;

         while (SHTileHelper.getTileBase(this.field_145850_b.func_147438_o(this.field_145851_c, ++y, this.field_145849_e)) == this) {
            this.field_145850_b.func_147471_g(this.field_145851_c, y, this.field_145849_e);
         }
      } else if (tile != null) {
         this.field_145850_b.func_147471_g(tile.field_145851_c, tile.field_145848_d, tile.field_145849_e);
      }

      this.markBlockForUpdate();
   }

   protected abstract void writeCustomNBT(NBTTagCompound var1);

   protected abstract void readCustomNBT(NBTTagCompound var1);
}
