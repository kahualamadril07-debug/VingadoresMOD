// Port fiel do original 1.7.10 (Fase 6c) - recurso JS carregavel (load via ResourceManager).
package com.fiskmods.heroes.client.pack.js.hero;

import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

public abstract class LoadableResource {
   public LoadableResource() {
   }

   protected abstract void load(ResourceManager var1) throws IOException;
}
