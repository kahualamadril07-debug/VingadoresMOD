package com.fiskmods.heroes.common.network.handshake;

import net.minecraft.network.Connection;

/** Stub fiel de cpw.mods.fml.common.network.handshake.NetworkDispatcher (1.7.10). */
public class NetworkDispatcher {
   public static NetworkDispatcher get(Connection manager) { return new NetworkDispatcher(); }
   public void sendHandshake(Object packet) { }
   public void sendProxy(Object packet) { }
   public boolean isLocal() { return false; }
}
