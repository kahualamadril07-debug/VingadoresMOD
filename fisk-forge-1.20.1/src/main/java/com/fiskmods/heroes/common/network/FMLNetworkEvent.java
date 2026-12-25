package com.fiskmods.heroes.common.network;

import net.minecraft.network.Connection;

/** Stub fiel de cpw.mods.fml.common.network.FMLNetworkEvent (1.7.10). */
public class FMLNetworkEvent {
   public Connection manager;
   public Object getManager() { return this.manager; }

   public static class ClientConnectedToServerEvent extends FMLNetworkEvent { }
   public static class ServerConnectionFromClientEvent extends FMLNetworkEvent { }
   public static class ClientDisconnectionFromServerEvent extends FMLNetworkEvent { }
   public static class ServerDisconnectionFromClientEvent extends FMLNetworkEvent { }
}
