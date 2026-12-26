// Port fiel do original 1.7.10 (Fase 6c) - holder de nuvem de particulas.
// NOTA (1.21.1): JsonCloud.READER (lote json/cloud) ainda nao portado —
// o valor fica null ate la.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class CloudHolder extends ResourceHolder<JsonCloud> {
   public CloudHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      // NOTA: JsonCloud.READER.read(manager, new ResourceLocation(this.key)) — lote json/cloud
      this.value = null;
   }
}
