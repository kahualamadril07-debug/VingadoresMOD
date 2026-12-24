package com.fiskmods.fisktag.common.proxy;

import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.event.CommonEventHandlerFT;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.interaction.FTInteractions;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import com.fiskmods.heroes.common.compat.MinecraftForge;

public class CommonProxyFT {
   public CommonProxyFT() {
   }

   public void preInit() {
      FTModifiers.register();
      FTNetworkManager.registerPackets();
      this.registerEventHandler(CommonEventHandlerFT.INSTANCE);
   }

   public void init() {
      FTBlocks.register();
      FTItems.register();
      FTInteractions.register();
   }

   public void registerEventHandler(Object obj) {
      MinecraftForge.EVENT_BUS.register(obj);
      FMLCommonHandler.instance().bus().register(obj);
   }
}
