package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.network.MessageTileTrigger;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class TileEntitySuitDatabase extends TileEntitySH implements MessageTileTrigger.ITileDataCallback {
   public int playersUsing;
   public float openTimer;
   public float prevOpenTimer;

   public TileEntitySuitDatabase() {
   }

   public void func_145845_h() {
      this.prevOpenTimer = this.openTimer;
      if (this.playersUsing <= 0) {
         if (this.openTimer > 0.0F) {
            this.openTimer = this.openTimer - (1.0F - this.openTimer * 0.9F) / 2.0F;
         }
      } else if (this.openTimer < 1.0F) {
         this.openTimer += 0.2F;
      }

      this.openTimer = MathHelper.func_76131_a(this.openTimer, 0.0F, 1.0F);
      this.playersUsing = Math.max(this.playersUsing, 0);
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.func_72330_a(
         this.field_145851_c - 0.5,
         this.field_145848_d + 1,
         this.field_145849_e - 0.5,
         this.field_145851_c + 1.5,
         this.field_145848_d + 2,
         this.field_145849_e + 1.5
      );
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
   }

   @Override
   public void receive(EntityPlayer sender, ByteBuf buf) {
      if (buf.readBoolean()) {
         this.playersUsing++;
      } else {
         this.playersUsing--;
      }
   }
}
