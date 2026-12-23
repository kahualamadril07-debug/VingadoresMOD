package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;

public class MessageWallCrawl extends AbstractMessage<MessageWallCrawl> {
   private int id;
   private int side;
   private boolean includeClient;

   public MessageWallCrawl() {
   }

   public MessageWallCrawl(Entity entity, int side, boolean includeClient) {
      this.id = entity.getEntityId();
      this.side = side;
      this.includeClient = includeClient;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.side = buf.readByte();
      this.includeClient = (this.side & 128) == 128;
      this.side &= 127;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.side & 127 | (this.includeClient ? 128 : 0));
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity != null) {
         if (this.context.side.isServer() || this.includeClient || !FiskHeroes.proxy.isClientPlayer(entity)) {
            Vars.WALL_CRAWLING.get(entity).setWallCrawling(entity, this.side);
         }

         if (this.context.side.isServer()) {
            SHNetworkManager.wrapper.sendToDimension(this, entity.dimension);
         }
      }
   }
}
