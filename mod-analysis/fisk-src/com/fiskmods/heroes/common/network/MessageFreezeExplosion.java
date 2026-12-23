package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;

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
         this.motionX = (float)vec3.field_72450_a;
         this.motionY = (float)vec3.field_72448_b;
         this.motionZ = (float)vec3.field_72449_c;
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.posX = buf.readFloat();
      this.posY = buf.readFloat();
      this.posZ = buf.readFloat();
      this.explosionSize = buf.readFloat();
      int x = (int)this.posX;
      int y = (int)this.posY;
      int z = (int)this.posZ;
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
      buf.writeFloat((float)this.posX);
      buf.writeFloat((float)this.posY);
      buf.writeFloat((float)this.posZ);
      buf.writeFloat(this.explosionSize);
      buf.writeInt(this.affectedBlocks.size());
      int x = (int)this.posX;
      int y = (int)this.posY;
      int z = (int)this.posZ;

      for (ChunkPosition pos : this.affectedBlocks) {
         int x1 = pos.field_151329_a - x;
         int y1 = pos.field_151327_b - y;
         int z1 = pos.field_151328_c - z;
         buf.writeByte(x1);
         buf.writeByte(y1);
         buf.writeByte(z1);
      }

      buf.writeFloat(this.motionX);
      buf.writeFloat(this.motionY);
      buf.writeFloat(this.motionZ);
   }

   @Override
   public void receive() {
      EntityPlayer player = FiskHeroes.proxy.getPlayer();
      FreezeExplosion explosion = new FreezeExplosion(player.field_70170_p, null, this.posX, this.posY, this.posZ, this.explosionSize, null);
      explosion.affectedBlockPositions = this.affectedBlocks;
      explosion.doExplosionB(true);
      player.field_70159_w = player.field_70159_w + this.motionX;
      player.field_70181_x = player.field_70181_x + this.motionY;
      player.field_70179_y = player.field_70179_y + this.motionZ;
   }
}
