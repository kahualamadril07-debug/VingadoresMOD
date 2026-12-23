package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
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
      Minecraft.getMinecraft().renderGlobal.loadRenderers();
   }
}
