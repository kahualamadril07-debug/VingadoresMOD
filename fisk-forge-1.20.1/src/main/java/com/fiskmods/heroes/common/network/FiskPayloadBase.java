package com.fiskmods.heroes.common.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * Ponte entre o sistema de mensagens 1.7.10 (IMessage) e a rede moderna
 * SimpleChannel do Forge 1.20.1. Um payload carrega o id da mensagem; o
 * registro por id recria a mensagem do lado receptor, exatamente como o
 * SimpleIndexedCodec original do 1.7.10 fazia (codec unico compartilhado
 * entre os lados).
 */
public abstract class FiskPayloadBase {
   protected int id;
   protected IMessage message;

   /** Registro unico id -> fabrica, igual ao codec compartilhado do 1.7.10. */
   protected static final Map<Integer, Supplier<IMessage>> REGISTRY = new HashMap<>();

   protected FiskPayloadBase() {
   }

   protected FiskPayloadBase(int id, IMessage message) {
      this.id = id;
      this.message = message;
   }

   public IMessage getMessage() {
      return this.message;
   }

   protected void encodeMessage(FriendlyByteBuf buf) {
      buf.writeByte(this.id);
      this.message.toBytes(buf);
   }

   protected void decodeMessage(FriendlyByteBuf buf) {
      this.id = buf.readByte();
      Supplier<IMessage> factory = REGISTRY.get(this.id);
      if (factory != null) {
         this.message = factory.get();
         this.message.fromBytes(buf);
      }
   }

   protected void handle(NetworkEvent.Context ctx) {
      if (this.message == null) {
         return;
      }
      MessageContext msgCtx = new MessageContext(ctx);
      if (this.message instanceof IMessageHandler) {
         @SuppressWarnings("unchecked")
         IMessageHandler<IMessage, IMessage> handler = (IMessageHandler<IMessage, IMessage>)this.message;
         handler.onMessage(this.message, msgCtx);
      }
   }
}
