package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.pack.HeroPackEngine;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de HeroTextureMap (1.7.10): atlas das texturas de itens dos packs.
 * NOTA (lote pack/atlas): no 1.21.1 o atlas é registrado via SpriteSourceListRegisterEvent
 * e alimentado na recarga dos packs; aqui ficam LOCATION/ID/instance fiéis.
 */
public class HeroTextureMap {
   public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/atlas/fiskheroes.png");
   public static final int ID = "fiskheroes".hashCode();
   private static HeroTextureMap instance;

   private HeroTextureMap() {
      instance = this;
   }

   public static HeroTextureMap getInstance() {
      return instance;
   }

   public static void register() {
      HeroPackEngine.LOGGER.info("Loading Hero Items Texture");
      instance = new HeroTextureMap();
   }
}
