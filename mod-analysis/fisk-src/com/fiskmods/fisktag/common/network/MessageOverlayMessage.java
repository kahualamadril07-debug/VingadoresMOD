package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.common.network.AbstractMessage;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent.Serializer;

public class MessageOverlayMessage extends AbstractMessage<MessageOverlayMessage> {
   private IChatComponent message;
   private int slot;
   private int ticks;

   public MessageOverlayMessage() {
   }

   public MessageOverlayMessage(int slot, IChatComponent message, int ticks) {
      this.slot = slot;
      this.message = message;
      this.ticks = ticks;
   }

   public void fromBytes(ByteBuf buf) {
      this.slot = buf.readByte();
      this.ticks = buf.readInt();
      this.message = Serializer.func_150699_a(ByteBufUtils.readUTF8String(buf));
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.slot);
      buf.writeInt(this.ticks);
      ByteBufUtils.writeUTF8String(buf, Serializer.func_150696_a(this.message));
   }

   @Override
   public void receive() {
      this.addMessage();
   }

   @SideOnly(Side.CLIENT)
   public void addMessage() {
      ClientProxyFT.GUI_OVERLAY.addMessage(this.slot, this.message.func_150254_d(), this.ticks);
   }
}
