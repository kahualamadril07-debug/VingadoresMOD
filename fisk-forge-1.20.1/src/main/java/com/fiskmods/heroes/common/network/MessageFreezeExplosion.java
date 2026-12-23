package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ChunkPosition;

public class MessageFreezeExplosion extends AbstractMessage<MessageFreezeExplosion> {
   private double posX;
   private double posY;
   private double posZ;
   private float explosionSize;
   private List affectedBlocks;
   private float motionX;
   private float motionY;
   private float motionZ;

   public MessageFreezeExplosion() {
   }

   public MessageFreezeExplosion(double x, double y, double z, float size, List list, Vec3 vec3) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.explosionSize = size;
      this.affectedBlocks = new ArrayList(list);
      if (vec3 != null) {
         this.motionX = (float)vec3.x;
         this.motionY = (float)vec3.y;
         this.motionZ = (float)vec3.z;
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.posX = buf.readFloat();
      this.posY = buf.readFloat();
      this.posZ = buf.readFloat();
      this.explosionSize = buf.readFloat();
      int x = (int)this.getX();
      int y = (int)this.getY();
      int z = (int)this.getZ();
      int size = buf.readInt();
      this.affectedBlocks = new ArrayList(size);

      for (int i = 0; i < size; i++) {
         int x1 = buf.readByte() + x;
         int y1 = buf.readByte() + y;
         int z1 = buf.readByte() + z;
         this.affectedBlocks.add(new ChunkPosition(x1, y1, z1));
      }

      this.motionX = buf.readFloat();
      this.motionY = buf.readFloat();
      this.motionZ = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float)this.getX());
      buf.writeFloat((float)this.getY());
      buf.writeFloat((float)this.getZ());
      buf.writeFloat(this.explosionSize);
      buf.writeInt(this.affectedBlocks.size());
      int x = (int)this.getX();
      int y = (int)this.getY();
      int z = (int)this.getZ();

      for (ChunkPosition pos : this.affectedBlocks) {
         int x1 = pos.chunkPosX - x;
         int y1 = pos.chunkPosY - y;
         int z1 = pos.chunkPosZ - z;
         buf.writeByte(x1);
         buf.writeByte(y1);
         buf.writeByte(z1);
      }

      buf.writeFloat(this.getDeltaMovement().x);
      buf.writeFloat(this.getDeltaMovement().y);
      buf.writeFloat(this.getDeltaMovement().z);
   }

   @Override
   public void receive() {
      Player player = FiskHeroes.proxy.getPlayer();
      FreezeExplosion explosion = new FreezeExplosion(player.level, null, this.getX(), this.getY(), this.getZ(), this.explosionSize, null);
      explosion.affectedBlockPositions = this.affectedBlocks;
      explosion.doExplosionB(true);
      player.motionX = player.getDeltaMovement().x + this.getDeltaMovement().x;
      player.motionY = player.getDeltaMovement().y + this.getDeltaMovement().y;
      player.motionZ = player.getDeltaMovement().z + this.getDeltaMovement().z;
   }
}
