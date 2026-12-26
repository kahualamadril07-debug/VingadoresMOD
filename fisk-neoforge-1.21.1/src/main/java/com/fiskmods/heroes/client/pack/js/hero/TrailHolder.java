// Port fiel do original 1.7.10 (Fase 6c) - holder de trail de velocista.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class TrailHolder extends ResourceHolder<JsonTrail> {
   public TrailHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = JsonTrail.read(manager, this.key);
   }
}
