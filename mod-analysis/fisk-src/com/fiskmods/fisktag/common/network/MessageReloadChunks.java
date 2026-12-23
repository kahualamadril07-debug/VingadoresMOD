package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

public class MessageReloadChunks extends AbstractMessage<MessageReloadChunks> {
   public MessageReloadChunks() {
   }

   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void receive() {
      this.reload();
   }

   @SideOnly(Side.CLIENT)
   public void reload() {
      Minecraft.func_71410_x().field_71438_f.func_72712_a();
   }
}
