// Port fiel do original 1.7.10 (Fase 6c) - holder de renderer de beam.
// NOTA (1.21.1): JsonBeam.READER (lote json/beam) ainda nao portado —
// o valor fica null ate la.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class BeamRendererHolder extends ResourceHolder<JsonBeam> {
   public BeamRendererHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      // NOTA: JsonBeam.READER.read(manager, new ResourceLocation(this.key)) — lote json/beam
      this.value = null;
   }
}
