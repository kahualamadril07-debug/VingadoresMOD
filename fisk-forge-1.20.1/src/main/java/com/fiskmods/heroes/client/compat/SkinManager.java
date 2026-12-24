package com.fiskmods.heroes.client.compat;

/** Stub fiel da API 1.7.10 de SkinManager (removida no 1.20.1). Corpos no-op; render real na fase 6. */
public class SkinManager {
   public SkinManager() {}

   public interface SkinAvailableCallback {
      void onSkinAvailable(com.mojang.authlib.GameProfile profile, Object skinType);
   }
}
