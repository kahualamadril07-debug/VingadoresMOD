package com.fiskmods.heroes.common.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Payload client->server (PLAY_TO_SERVER). */
public class FiskPayloadServerbound extends FiskPayloadBase {

   public FiskPayloadServerbound() {
   }

   public FiskPayloadServerbound(int id, IMessage message) {
      super(id, message);
   }

   public static void encode(FiskPayloadServerbound payload, FriendlyByteBuf buf) {
      payload.encodeMessage(buf);
   }

   public static FiskPayloadServerbound decode(FriendlyByteBuf buf) {
      FiskPayloadServerbound payload = new FiskPayloadServerbound();
      payload.decodeMessage(buf);
      return payload;
   }

   public static void handle(FiskPayloadServerbound payload, Supplier<NetworkEvent.Context> ctxSupplier) {
      NetworkEvent.Context ctx = ctxSupplier.get();
      ctx.enqueueWork(() -> payload.handle(ctx));
      ctx.setPacketHandled(true);
   }
}
