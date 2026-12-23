package com.fiskmods.heroes.common.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.relauncher.Side;

public class FiskNetworkWrapper extends CustomNetworkWrapper {
   private int nextId = -1;

   protected FiskNetworkWrapper(String channelName) {
      super(channelName);
   }

   protected <T extends IMessage & IMessageHandler<T, IMessage>> void registerMessage(Class<T> msg) {
      this.registerMessage(msg, Side.CLIENT);
      this.registerMessage(msg, Side.SERVER);
   }

   protected <T extends IMessage & IMessageHandler<T, IMessage>> void registerMessage(Class<T> msg, Side side) {
      this.registerMessage(msg, msg, ++this.nextId, side);
   }
}
