package com.fiskmods.heroes.common.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Port fiel da classe MessageContext (cpw.mods.fml 1.7.10).
 * Expoe side e getServerHandler() como no original.
 */
public class MessageContext {
   public final Side side;
   private final NetworkEvent.Context ctx;

   public MessageContext(NetworkEvent.Context ctx) {
      this.ctx = ctx;
      this.side = ctx.getDirection().getReceptionSide().isClient() ? Side.CLIENT : Side.SERVER;
   }

   public NetworkEvent.Context getInner() {
      return this.ctx;
   }

   public ServerHandler getServerHandler() {
      return new ServerHandler(this.ctx.getSender());
   }

   /** Equivalente minimo do NetHandlerPlayServer 1.7.10 usado pelo mod (campo player). */
   public static class ServerHandler {
      public final ServerPlayer player;

      public ServerHandler(ServerPlayer player) {
         this.player = player;
      }
   }
}
