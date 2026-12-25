package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.pack.HeroPackEngine;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de IconTextureMap (1.7.10): atlas dos ícones de efeitos dos packs.
 * IIcon 1.7.10 vira TextureAtlasSprite no 1.21.1; o registro no atlas dinâmico
 * entra com o lote pack/atlas (ver HeroTextureMap).
 */
public class IconTextureMap {
   private static final Map<String, TextureAtlasSprite> ICONS = new HashMap<>();
   private static final Set<String> ENTRIES = new HashSet<>();
   public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/atlas/fiskheroes-icons.png");
   public static final int ID = "fiskheroes".hashCode() + 1;
   private static IconTextureMap instance;

   private IconTextureMap() {
      instance = this;
   }

   public static IconTextureMap getInstance() {
      return instance;
   }

   public static void listenFor(String path) {
      ENTRIES.add(path);
   }

   public static TextureAtlasSprite get(String path) {
      return ICONS.get(path);
   }

   public static void registerIcons(TextureAtlas map) {
      ICONS.clear();
      ENTRIES.forEach(t -> {
         ResourceLocation rl = ResourceLocation.tryParse(t);
         if (rl != null) {
            ICONS.put(t, map.getSprite(rl));
         }
      });
   }

   public static void register() {
      HeroPackEngine.LOGGER.info("Loading Hero Effect Icons Texture");
      instance = new IconTextureMap();
   }
}
