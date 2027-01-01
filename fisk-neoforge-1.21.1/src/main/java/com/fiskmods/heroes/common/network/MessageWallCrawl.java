package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de MessageWallCrawl (1.7.10): andar na parede (ambas as direcoes). */
public class MessageWallCrawl extends AbstractMessage<MessageWallCrawl> {
   private int id;
   private int side;
   private boolean includeClient;

   public MessageWallCrawl() {
   }

   public MessageWallCrawl(Entity entity, int side, boolean includeClient) {
      this.id = entity.getId();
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
         if (FMLEnvironment.dist.isDedicatedServer() || this.includeClient || !FiskHeroes.proxy.isClientPlayer(entity)) {
            if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
               Vars.WALL_CRAWLING.get(living).setWallCrawling(living, this.side);
            }
         }

         if (FMLEnvironment.dist.isDedicatedServer()) {
            SHNetworkManager.wrapper.sendToDimension(this, entity.level().dimension());
         }
      }
   }
}
