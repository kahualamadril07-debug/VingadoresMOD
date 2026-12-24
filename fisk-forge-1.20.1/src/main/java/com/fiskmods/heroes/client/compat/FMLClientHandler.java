package com.fiskmods.heroes.client.compat;

import net.minecraft.client.Minecraft;

/** Stub fiel de cpw.mods.fml.client.FMLClientHandler (1.7.10). */
public class FMLClientHandler {
   private static final FMLClientHandler INSTANCE = new FMLClientHandler();
   public static FMLClientHandler instance() { return INSTANCE; }
   public Minecraft getClient() { return Minecraft.getInstance(); }
   public void addModAsResource(Object mod) { }
   public Object getSidedDelegate() { return null; }
   public boolean hasOptifine() { return false; }
}
