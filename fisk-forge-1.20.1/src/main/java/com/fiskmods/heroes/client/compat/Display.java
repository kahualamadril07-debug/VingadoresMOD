package com.fiskmods.heroes.client.compat;

/** Stub fiel da Display (org.lwjgl.opengl, 1.7.10) — dimensoes reais na janela moderna. */
public class Display {
   public static int getWidth() {
      return net.minecraft.client.Minecraft.getInstance().getWindow().getWidth();
   }

   public static int getHeight() {
      return net.minecraft.client.Minecraft.getInstance().getWindow().getHeight();
   }
}
