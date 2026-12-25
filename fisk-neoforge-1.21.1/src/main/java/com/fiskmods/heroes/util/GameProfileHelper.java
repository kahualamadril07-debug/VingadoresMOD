package com.fiskmods.heroes.util;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.GameProfileCache;

/**
 * Port fiel de GameProfileHelper (1.7.10): lookup assíncrono de perfil/skin — Entry original
 * (thread daemon + lock). 1.21.1: SkinManager novo (PlayerSkin) no cliente.
 */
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

   // fiel: getSkinTexture — skin do jogador (cliente, fase 4 render)
   public static ResourceLocation getSkinTexture(String username) {
      return getEntry(username).getSkin();
   }

   // fiel: getCapeTexture — capa do jogador (cliente, fase 4 render)
   public static ResourceLocation getCapeTexture(String username) {
      return getEntry(username).getCape();
   }

   private static class Entry {
      private GameProfile profile;
      private boolean profileLookupComplete;
      private ResourceLocation skin;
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
         MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
         if (this.profile.getId() == null && server != null) {
            GameProfileCache cache = server.getProfileCache();
            Optional<GameProfile> found = cache.get(this.profile.getName());
            if (found.isPresent()) {
               this.profile = found.get();
            }
         }

         this.profileLookupComplete = true;
      }

      public ResourceLocation getSkin() {
         if (this.skin != null) {
            return this.skin;
         }

         if (this.profile != null && this.profileLookupComplete) {
            try {
               PlayerSkin skin = Minecraft.getInstance().getSkinManager().getOrLoad(this.profile).join();
               this.skin = skin.texture();
            } catch (Exception e) {
               // fiel: skin default enquanto o lookup não completa (fase 4 render)
            }
         }

         return this.skin;
      }

      public ResourceLocation getCape() {
         if (this.cape != null) {
            return this.cape;
         }

         if (this.profile != null && this.profileLookupComplete && !this.hasLookedUpCape) {
            try {
               PlayerSkin skin = Minecraft.getInstance().getSkinManager().getOrLoad(this.profile).join();
               this.cape = skin.cape();
            } catch (Exception e) {
               // fiel: capa ausente enquanto o lookup não completa (fase 4 render)
            }
            this.hasLookedUpCape = true;
         }

         return this.cape;
      }
   }
}
