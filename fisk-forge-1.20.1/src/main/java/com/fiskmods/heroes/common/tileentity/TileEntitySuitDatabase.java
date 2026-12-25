package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

public class TileEntitySuitDatabase extends TileEntitySH implements MessageTileTrigger.ITileDataCallback {
   public int playersUsing;
   public float openTimer;
   public float prevOpenTimer;

   public TileEntitySuitDatabase() {
   }

   public void updateEntity() {
      this.prevOpenTimer = this.openTimer;
      if (this.playersUsing <= 0) {
         if (this.openTimer > 0.0F) {
            this.openTimer = this.openTimer - (1.0F - this.openTimer * 0.9F) / 2.0F;
         }
      } else if (this.openTimer < 1.0F) {
         this.openTimer += 0.2F;
      }

      this.openTimer = Mth.clamp(this.openTimer, 0.0F, 1.0F);
      this.playersUsing = Math.max(this.playersUsing, 0);
   }

   @SideOnly(Side.CLIENT)
   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
         this.x - 0.5,
         this.y + 1,
         this.z - 0.5,
         this.x + 1.5,
         this.y + 2,
         this.z + 1.5
      );
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
   }

   @Override
   public void receive(Player sender, ByteBuf buf) {
      if (buf.readBoolean()) {
         this.playersUsing++;
      } else {
         this.playersUsing--;
      }
   }
}
