package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class IconTextureMap extends TextureMap {
   private static final Map<String, IIcon> ICONS = new HashMap<>();
   private static final Set<String> ENTRIES = new HashSet<>();
   public static final ResourceLocation LOCATION = new ResourceLocation("textures/atlas/fiskheroes-icons.png");
   public static final int ID = "fiskheroes".hashCode() + 1;
   private static IconTextureMap instance;

   private IconTextureMap() {
      super(ID, "textures/icons", true);
      instance = this;
   }

   public static IconTextureMap getInstance() {
      return instance;
   }

   public static void listenFor(String path) {
      ENTRIES.add(path);
   }

   public static IIcon get(String path) {
      return ICONS.get(path);
   }

   public static void registerIcons(TextureMap map) {
      ICONS.clear();
      ENTRIES.forEach(t -> {
         IIcon var10000 = ICONS.put(t, map.registerIcon(t));
      });
   }

   public static void register() {
      HeroPackEngine.LOGGER.info("Loading Hero Effect Icons Texture");
      Minecraft.getMinecraft().getTextureManager().loadTextureMap(LOCATION, new IconTextureMap());
   }
}
