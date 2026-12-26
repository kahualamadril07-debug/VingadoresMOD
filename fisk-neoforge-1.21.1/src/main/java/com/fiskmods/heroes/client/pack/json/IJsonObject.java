package com.fiskmods.heroes.client.pack.json;

import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de IJsonObject (1.7.10): objeto JSON de pack (heróis/trails/sons) — assinaturas originais. */
public interface IJsonObject<T extends IJsonObject<T>> {
   String getParent();

   default void init(ResourceManager manager) throws IOException {
   }

   default void postInit(ResourceManager manager) throws IOException {
   }

   // fiel: heranca de pack (pai copiado na leitura — fase 6a)
   default void inherit(T other) throws IOException {
   }
}
