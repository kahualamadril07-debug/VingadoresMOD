package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class MessageSyncBiomes extends AbstractMessage<MessageSyncBiomes> {
   private int minX;
   private int minZ;
   private int maxX;
   private int maxZ;
   private int biomeID;

   public MessageSyncBiomes() {
   }

   public MessageSyncBiomes(int minX, int minZ, int maxX, int maxZ, int biomeID) {
      this.minX = minX;
      this.minZ = minZ;
      this.maxX = maxX;
      this.maxZ = maxZ;
      this.biomeID = biomeID;
   }

   public void fromBytes(ByteBuf buf) {
      this.minX = buf.readInt();
      this.minZ = buf.readInt();
      this.maxX = buf.readInt();
      this.maxZ = buf.readInt();
      this.biomeID = buf.readByte() & 255;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.minX);
      buf.writeInt(this.minZ);
      buf.writeInt(this.maxX);
      buf.writeInt(this.maxZ);
      buf.writeByte(this.biomeID);
   }

   @Override
   public void receive() {
      set(this.getWorld(), this.minX, this.minZ, this.maxX, this.maxZ, this.biomeID);
   }

   public static void set(World world, int minX, int minZ, int maxX, int maxZ, int biomeID) {
      for (int i = minX; i <= maxX; i++) {
         for (int j = minZ; j <= maxZ; j++) {
            Chunk c = world.func_72964_e(i, j);
            if (c != null) {
               for (int k = 0; k < c.func_76605_m().length; k++) {
                  c.func_76605_m()[k] = (byte)biomeID;
               }

               c.func_76630_e();
            }
         }
      }
   }
}
