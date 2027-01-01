package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de MessageFreezeExplosion (1.7.10): explosao de frio visual (servidor -> cliente). */
public class MessageFreezeExplosion extends AbstractMessage<MessageFreezeExplosion> {
   private double posX;
   private double posY;
   private double posZ;
   private float explosionSize;
   private List<BlockPos> affectedBlocks;
   private float motionX;
   private float motionY;
   private float motionZ;

   public MessageFreezeExplosion() {
   }

   public MessageFreezeExplosion(double x, double y, double z, float size, List<BlockPos> list, Vec3 vec3) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.explosionSize = size;
      this.affectedBlocks = new ArrayList<>(list);
      if (vec3 != null) {
         this.motionX = (float) vec3.x;
         this.motionY = (float) vec3.y;
         this.motionZ = (float) vec3.z;
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.posX = buf.readFloat();
      this.posY = buf.readFloat();
      this.posZ = buf.readFloat();
      this.explosionSize = buf.readFloat();
      int x = (int) this.posX;
      int y = (int) this.posY;
      int z = (int) this.posZ;
      int size = buf.readInt();
      this.affectedBlocks = new ArrayList<>(size);

      for (int i = 0; i < size; i++) {
         int x1 = buf.readByte() + x;
         int y1 = buf.readByte() + y;
         int z1 = buf.readByte() + z;
         this.affectedBlocks.add(new BlockPos(x1, y1, z1));
      }

      this.motionX = buf.readFloat();
      this.motionY = buf.readFloat();
      this.motionZ = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float) this.posX);
      buf.writeFloat((float) this.posY);
      buf.writeFloat((float) this.posZ);
      buf.writeFloat(this.explosionSize);
      buf.writeInt(this.affectedBlocks.size());
      int x = (int) this.posX;
      int y = (int) this.posY;
      int z = (int) this.posZ;

      for (BlockPos pos : this.affectedBlocks) {
         int x1 = pos.getX() - x;
         int y1 = pos.getY() - y;
         int z1 = pos.getZ() - z;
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
      Player player = FiskHeroes.proxy.getPlayer();
      FreezeExplosion explosion = new FreezeExplosion(player.level(), null, this.posX, this.posY, this.posZ, this.explosionSize, null);
      explosion.affectedBlockPositions = new java.util.ArrayList<>(this.affectedBlocks);
      explosion.doExplosionB(true);
      player.setDeltaMovement(
         player.getDeltaMovement().x + this.motionX,
         player.getDeltaMovement().y + this.motionY,
         player.getDeltaMovement().z + this.motionZ
      );
   }
}
