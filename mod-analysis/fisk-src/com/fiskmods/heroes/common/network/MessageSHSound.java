package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;

public class MessageSHSound extends AbstractMessage<MessageSHSound> {
   private int id;
   private String sound;

   public MessageSHSound() {
   }

   public MessageSHSound(EntityLivingBase entity, String s) {
      this.id = entity.func_145782_y();
      this.sound = s;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.sound = ByteBufUtils.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      ByteBufUtils.writeUTF8String(buf, this.sound);
   }

   @Override
   public void receive() {
      EntityLivingBase entity = this.getEntity(EntityLivingBase.class, this.id);
      if (entity != null) {
         FiskHeroes.proxy.playSound(entity, this.sound, 1.0F, 1.0F);
      }
   }
}
