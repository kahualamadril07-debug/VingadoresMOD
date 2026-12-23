package com.fiskmods.heroes.common.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Payload server->client (PLAY_TO_CLIENT). */
public class FiskPayloadClientbound extends FiskPayloadBase {

   public FiskPayloadClientbound() {
   }

   public FiskPayloadClientbound(int id, IMessage message) {
      super(id, message);
   }

   public static void encode(FiskPayloadClientbound payload, FriendlyByteBuf buf) {
      payload.encodeMessage(buf);
   }

   public static FiskPayloadClientbound decode(FriendlyByteBuf buf) {
      FiskPayloadClientbound payload = new FiskPayloadClientbound();
      payload.decodeMessage(buf);
      return payload;
   }

   public static void handle(FiskPayloadClientbound payload, Supplier<NetworkEvent.Context> ctxSupplier) {
      NetworkEvent.Context ctx = ctxSupplier.get();
      ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> payload.handle(ctx)));
      ctx.setPacketHandled(true);
   }
}
