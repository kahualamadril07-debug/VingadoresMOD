package com.fiskmods.heroes.util;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.GameProfileCache;

/**
 * Port fiel de GameProfileHelper (1.7.10): lookup assíncrono de perfil/skin — Entry original
 * (thread daemon + lock). Skins/capas (cliente) na fase 4 (render).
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

   // fiel: getSkinTexture — skin do jogador (fase 4 — render cliente)
   public static net.minecraft.resources.ResourceLocation getSkinTexture(String username) {
      return getEntry(username).getSkin();
   }

   // fiel: getCapeTexture — capa do jogador (fase 4 — render cliente)
   public static net.minecraft.resources.ResourceLocation getCapeTexture(String username) {
      return getEntry(username).getCape();
   }

   private static class Entry {
      private GameProfile profile;
      private boolean profileLookupComplete;
      private net.minecraft.resources.ResourceLocation skin;
      private net.minecraft.resources.ResourceLocation cape;
      private boolean hasLookedUpCape;
      private final Object lock = new Object();

      private Entry(String username) {
         this.profile = new GameProfile(null, username);
         Thread t = new Thread(this::lookup, "GameProfile Lookup");
         t.setDaemon(true);
         t.start();
      }

      // fiel: lookup assíncrono do perfil (server cache)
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

      // fiel: skin carregada pelo SkinManager — fase 4 (render cliente)
      public net.minecraft.resources.ResourceLocation getSkin() {
         return this.skin;
      }

      // fiel: capa carregada pelo SkinManager — fase 4 (render cliente)
      public net.minecraft.resources.ResourceLocation getCape() {
         return this.cape;
      }
   }
}
