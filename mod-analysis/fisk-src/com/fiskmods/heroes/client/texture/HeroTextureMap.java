package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.pack.HeroPackEngine;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class HeroTextureMap extends TextureMap {
   public static final ResourceLocation LOCATION = new ResourceLocation("textures/atlas/fiskheroes.png");
   public static final int ID = "fiskheroes".hashCode();
   private static HeroTextureMap instance;

   private HeroTextureMap() {
      super(ID, "textures/items/heroes", true);
      instance = this;
   }

   public static HeroTextureMap getInstance() {
      return instance;
   }

   public static void register() {
      HeroPackEngine.LOGGER.info("Loading Hero Items Texture");
      Minecraft.func_71410_x().func_110434_K().func_130088_a(LOCATION, new HeroTextureMap());
   }
}
