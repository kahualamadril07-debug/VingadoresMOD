// Port fiel do original 1.7.10 (Fase 6c) - holder de emissor de particulas.
// NOTA (1.21.1): JsonParticles.READER (lote json/particles) ainda nao
// portado — o valor fica null ate la.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class ParticleHolder extends ResourceHolder<JsonParticles> {
   public ParticleHolder(String key) {
      super(key);
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      // NOTA: JsonParticles.READER.read(manager, new ResourceLocation(this.key)) — lote json/particles
      this.value = null;
   }
}
