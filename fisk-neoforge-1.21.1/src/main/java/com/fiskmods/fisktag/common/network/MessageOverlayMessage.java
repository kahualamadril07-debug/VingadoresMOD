package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de MessageOverlayMessage (fisktag 1.7.10): mensagem de overlay (slot + componente + ticks).
 * NOTA (1.21.1): o recebimento desenha via ClientProxyFT.GUI_OVERLAY (HUD do fisktag, ainda não portado)
 * e fica adiado com esse lote; a serialização JSON do componente usa RegistryAccess.EMPTY.
 */
public class MessageOverlayMessage extends AbstractMessage<MessageOverlayMessage> {
   private Component message;
   private int slot;
   private int ticks;

   public MessageOverlayMessage() {
   }

   public MessageOverlayMessage(int slot, Component message, int ticks) {
      this.slot = slot;
      this.message = message;
      this.ticks = ticks;
   }

   public void fromBytes(ByteBuf buf) {
      this.slot = buf.readByte();
      this.ticks = buf.readInt();
      this.message = Component.Serializer.fromJson(SaveHelper.readUTF8String(buf), RegistryAccess.EMPTY);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.slot);
      buf.writeInt(this.ticks);
      SaveHelper.writeUTF8String(buf, Component.Serializer.toJson(this.message, RegistryAccess.EMPTY));
   }

   @Override
   public void receive() {
      this.addMessage();
   }

   @OnlyIn(Dist.CLIENT)
   public void addMessage() {
      ClientProxyFT.GUI_OVERLAY.addMessage(this.slot, this.message.getString(), this.ticks);
   }
}
