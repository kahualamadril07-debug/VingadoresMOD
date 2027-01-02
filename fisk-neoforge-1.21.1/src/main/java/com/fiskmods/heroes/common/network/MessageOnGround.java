package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de MessageOnGround (1.7.10): sincroniza onGround do cliente ao servidor. */
public class MessageOnGround extends AbstractMessage<MessageOnGround> {
   private int id;
   private boolean onGround;

   public MessageOnGround() {
   }

   public MessageOnGround(Entity entity) {
      this.id = entity.getId();
      this.onGround = entity.onGround();
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.onGround = (this.id >> 31 & 1) == 1;
      this.id &= Integer.MAX_VALUE;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id & 2147483647 | (this.onGround ? Integer.MIN_VALUE : 0));
   }

   @Override
   public void receive() {
      // NOTA (1.21.1): ramo cliente isolado em @OnlyIn (refs cliente em metodo comum quebram
      // a verificacao da classe no servidor — crash DIST)
      if (FMLEnvironment.dist.isClient()) {
         this.receiveClient();
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void receiveClient() {
      Entity entity = net.minecraft.client.Minecraft.getInstance().level.getEntity(this.id);
      if (entity != null) {
         entity.setOnGround(this.onGround);
      }
   }
}
