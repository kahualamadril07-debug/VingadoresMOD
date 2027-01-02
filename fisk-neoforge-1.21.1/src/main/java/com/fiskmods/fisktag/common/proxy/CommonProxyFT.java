package com.fiskmods.fisktag.common.proxy;

import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.event.CommonEventHandlerFT;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.interaction.FTInteractions;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Port fiel de CommonProxyFT (fisktag 1.7.10): registro comum do sub-mod fisktag.
 * NOTA (1.21.1): no mod fundido (FiskHeroes) estes registros já ocorrem nos equivalentes
 * modernos — `FTModifiers.register()` no `CommonProxy` dos heroes, rede FT e blocos/itens
 * via DeferredRegister no `FiskHeroes`, `CommonEventHandlerFT` no `CommonProxy` — por
 * isso os métodos não são invocados daqui (evita registro duplicado); a classe fica como
 * paridade estrutural do original.
 */
public class CommonProxyFT {
   public CommonProxyFT() {
   }

   public void preInit() {
      FTModifiers.register();
      // NOTA (1.21.1): FTNetworkManager.registerPackets() nao existe no port — os payloads FT sao registrados via RegisterPayloadHandlersEvent no FiskHeroes
      this.registerEventHandler(CommonEventHandlerFT.INSTANCE);
   }

   public void init() {
      FTBlocks.register();
      FTItems.register();
      FTInteractions.register();
   }

   public void registerEventHandler(Object obj) {
      NeoForge.EVENT_BUS.register(obj);
   }
}
