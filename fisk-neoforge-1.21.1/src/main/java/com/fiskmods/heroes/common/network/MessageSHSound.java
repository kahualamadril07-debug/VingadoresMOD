// Port fiel de MessageSHSound (1.7.10) — pede ao cliente para tocar um som do mod numa entidade.
package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

public class MessageSHSound extends AbstractMessage<MessageSHSound> {
   private int id;
   private String sound;

   public MessageSHSound() {
   }

   public MessageSHSound(LivingEntity entity, String s) {
      this.id = entity.getId();
      this.sound = s;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      byte[] bytes = new byte[buf.readShort() & 65535];
      buf.readBytes(bytes);
      this.sound = new String(bytes, StandardCharsets.UTF_8);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      byte[] bytes = this.sound.getBytes(StandardCharsets.UTF_8);
      buf.writeShort(bytes.length);
      buf.writeBytes(bytes);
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
      if (entity instanceof LivingEntity) {
         FiskHeroes.proxy.playSound((LivingEntity) entity, this.sound, 1.0F, 1.0F);
      }
   }
}
