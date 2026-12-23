package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockTreadmill;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

public class TileEntityTreadmill extends TileEntitySH implements IMultiTile, MessageTileTrigger.ITileDataCallback {
   public int playerId = -1;

   public TileEntityTreadmill() {
   }

   public void updateEntity() {
      Player player = this.getPlayer();
      int metadata = this.getBlockMetadata();
      int direction = HorizontalDirectionalBlock.getDirection(metadata);
      if (player != null) {
         float yaw = direction * 90 % 360;
         double yOffset = player.yOffset + 0.32F;
         player.setPosition(
            this.xCoord + 0.5F + BlockTreadmill.directions[direction][0] * 0.3F,
            this.yCoord + yOffset,
            this.zCoord + 0.5F + BlockTreadmill.directions[direction][1] * 0.3F
         );
         player.fallDistance = 0.0F;
         player.renderYawOffset = yaw;
         player.rotationYaw = Mth.clamp_float(player.rotationYaw, yaw - 30.0F, yaw + 30.0F);
         player.setSprinting(false);
         if (player.isSneaking() || !SHPredicates.CAN_USE_TREADMILL.test(player)) {
            this.setPlayer(null);
            player.setPosition(
               this.xCoord + 0.5F - BlockTreadmill.directions[direction][0],
               this.yCoord + yOffset,
               this.zCoord + 0.5F - BlockTreadmill.directions[direction][1]
            );
         }
      }
   }

   public void setPlayer(Player player) {
      if (player == null) {
         this.playerId = -1;
         this.markBlockForUpdate();
      } else if (this.playerId != player.getEntityId()) {
         this.playerId = player.getEntityId();
         this.markBlockForUpdate();
      }
   }

   public Player getPlayer() {
      return this.playerId >= 0 && this.worldObj.getEntityByID(this.playerId) instanceof Player
         ? (Player)this.worldObj.getEntityByID(this.playerId)
         : null;
   }

   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
            this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1
         )
         .expand(1.0, 0.0, 1.0);
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockTreadmill.isBlockFrontOfTreadmill(metadata)) {
         int[] offsets = BlockTreadmill.directions[HorizontalDirectionalBlock.getDirection(metadata)];
         return new int[]{-offsets[0], 0, -offsets[1]};
      } else {
         return new int[3];
      }
   }

   @Override
   public void receive(Player sender, ByteBuf buf) {
      this.setPlayer(sender);
   }
}
