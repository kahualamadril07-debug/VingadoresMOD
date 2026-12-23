package com.fiskmods.heroes.util;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.resources.SkinManager.SkinAvailableCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

public class GameProfileHelper {
   private static final Map<String, GameProfileHelper.Entry> ENTRIES = new HashMap<>();

   public GameProfileHelper() {
   }

   private static GameProfileHelper.Entry getEntry(String username) {
      return ENTRIES.computeIfAbsent(username, x$0 -> new GameProfileHelper.Entry(x$0));
   }

   public static GameProfile getProfile(String username) {
      return getEntry(username).profile;
   }

   @SideOnly(Side.CLIENT)
   public static ResourceLocation getSkinTexture(String username) {
      return getEntry(username).getSkin();
   }

   @SideOnly(Side.CLIENT)
   public static ResourceLocation getCapeTexture(String username) {
      return getEntry(username).getCape();
   }

   private static class Entry {
      private GameProfile profile;
      private boolean profileLookupComplete;
      @SideOnly(Side.CLIENT)
      private ResourceLocation skin;
      @SideOnly(Side.CLIENT)
      private ResourceLocation cape;
      private boolean hasLookedUpCape;
      private final Object lock = new Object();

      private Entry(String username) {
         this.profile = new GameProfile(null, username);
         Thread t = new Thread(this::lookup, "GameProfile Lookup");
         t.setDaemon(true);
         t.start();
      }

      private void lookup() {
         if ((this.profile == null || !StringUtils.func_151246_b(this.profile.getName()))
            && (!this.profile.isComplete() || !this.profile.getProperties().containsKey("textures"))) {
            GameProfile newProfile = MinecraftServer.func_71276_C().func_152358_ax().func_152655_a(this.profile.getName());
            if (newProfile != null) {
               Property property = (Property)Iterables.getFirst(newProfile.getProperties().get("textures"), null);
               if (property == null) {
                  newProfile = MinecraftServer.func_71276_C().func_147130_as().fillProfileProperties(newProfile, true);
               }

               this.profile = newProfile;
            }
         }

         this.profileLookupComplete = true;
      }

      @SideOnly(Side.CLIENT)
      public ResourceLocation getSkin() {
         if (this.skin != null) {
            return this.skin;
         }

         if (this.profile != null && this.profileLookupComplete) {
            this.lookupTexture(Type.SKIN, (type, location) -> this.skin = location);
         }

         return AbstractClientPlayer.field_110314_b;
      }

      @SideOnly(Side.CLIENT)
      public ResourceLocation getCape() {
         if (this.cape != null) {
            return this.cape;
         }

         if (this.profile != null && this.profileLookupComplete && !this.hasLookedUpCape) {
            this.lookupTexture(Type.CAPE, (type, location) -> {
               this.cape = location;
               this.hasLookedUpCape = true;
            });
         }

         return this.cape;
      }

      @SideOnly(Side.CLIENT)
      private void lookupTexture(Type type, SkinAvailableCallback callback) {
         Minecraft mc = Minecraft.func_71410_x();
         Map map = mc.func_152342_ad().func_152788_a(this.profile);
         if (map.containsKey(type)) {
            mc.func_152342_ad().func_152789_a((MinecraftProfileTexture)map.get(type), type, callback);
         }
      }
   }
}
