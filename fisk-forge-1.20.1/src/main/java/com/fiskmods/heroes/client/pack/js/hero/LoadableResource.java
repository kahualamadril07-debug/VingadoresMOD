package com.fiskmods.heroes.client.pack.js.hero;

import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;

public abstract class LoadableResource {
   public LoadableResource() {
   }

   protected abstract void load(IResourceManager var1) throws IOException;
}
