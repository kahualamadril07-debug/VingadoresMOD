package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockTreadmill;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.BlockDirectional;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class TileEntityTreadmill extends TileEntitySH implements IMultiTile, MessageTileTrigger.ITileDataCallback {
   public int playerId = -1;

   public TileEntityTreadmill() {
   }

   public void func_145845_h() {
      EntityPlayer player = this.getPlayer();
      int metadata = this.func_145832_p();
      int direction = BlockDirectional.func_149895_l(metadata);
      if (player != null) {
         float yaw = direction * 90 % 360;
         double yOffset = player.field_70129_M + 0.32F;
         player.func_70107_b(
            this.field_145851_c + 0.5F + BlockTreadmill.directions[direction][0] * 0.3F,
            this.field_145848_d + yOffset,
            this.field_145849_e + 0.5F + BlockTreadmill.directions[direction][1] * 0.3F
         );
         player.field_70143_R = 0.0F;
         player.field_70761_aq = yaw;
         player.field_70177_z = MathHelper.func_76131_a(player.field_70177_z, yaw - 30.0F, yaw + 30.0F);
         player.func_70031_b(false);
         if (player.func_70093_af() || !SHPredicates.CAN_USE_TREADMILL.test(player)) {
            this.setPlayer(null);
            player.func_70107_b(
               this.field_145851_c + 0.5F - BlockTreadmill.directions[direction][0],
               this.field_145848_d + yOffset,
               this.field_145849_e + 0.5F - BlockTreadmill.directions[direction][1]
            );
         }
      }
   }

   public void setPlayer(EntityPlayer player) {
      if (player == null) {
         this.playerId = -1;
         this.markBlockForUpdate();
      } else if (this.playerId != player.func_145782_y()) {
         this.playerId = player.func_145782_y();
         this.markBlockForUpdate();
      }
   }

   public EntityPlayer getPlayer() {
      return this.playerId >= 0 && this.field_145850_b.func_73045_a(this.playerId) instanceof EntityPlayer
         ? (EntityPlayer)this.field_145850_b.func_73045_a(this.playerId)
         : null;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.func_72330_a(
            this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1, this.field_145849_e + 1
         )
         .func_72314_b(1.0, 0.0, 1.0);
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockTreadmill.isBlockFrontOfTreadmill(metadata)) {
         int[] offsets = BlockTreadmill.directions[BlockDirectional.func_149895_l(metadata)];
         return new int[]{-offsets[0], 0, -offsets[1]};
      } else {
         return new int[3];
      }
   }

   @Override
   public void receive(EntityPlayer sender, ByteBuf buf) {
      this.setPlayer(sender);
   }
}
