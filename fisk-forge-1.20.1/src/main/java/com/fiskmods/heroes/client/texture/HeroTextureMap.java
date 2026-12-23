package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.resources.ResourceLocation;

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
      Minecraft.getMinecraft().getTextureManager().loadTextureMap(LOCATION, new HeroTextureMap());
   }
}
