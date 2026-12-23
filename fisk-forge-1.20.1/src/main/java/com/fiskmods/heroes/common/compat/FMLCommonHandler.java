package com.fiskmods.heroes.common.compat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Port fiel da FMLCommonHandler (cpw.mods.fml.common, 1.7.10) — removida no
 * Forge moderno; recriada com o mesmo comportamento para o mod.
 */
public class FMLCommonHandler {
   private static final FMLCommonHandler INSTANCE = new FMLCommonHandler();

   public static FMLCommonHandler instance() {
      return INSTANCE;
   }

   /** No 1.7.10 retornava o bus de ticks do FML; aqui o bus principal do Forge. */
   public IEventBus bus() {
      return MinecraftForge.EVENT_BUS;
   }

   public com.fiskmods.heroes.common.network.Side getSide() {
      return net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
         ? com.fiskmods.heroes.common.network.Side.CLIENT
         : com.fiskmods.heroes.common.network.Side.SERVER;
   }

   public com.fiskmods.heroes.common.network.Side getEffectiveSide() {
      return getSide();
   }

   public net.minecraft.server.MinecraftServer getMinecraftServerInstance() {
      return net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
   }
}
