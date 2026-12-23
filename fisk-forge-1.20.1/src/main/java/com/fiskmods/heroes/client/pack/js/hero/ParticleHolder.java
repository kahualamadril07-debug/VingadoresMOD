package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

@Accessor("JS Renderer Resources")
public class ParticleHolder extends ResourceHolder<JsonParticles> {
   public ParticleHolder(String key) {
      super(key);
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      this.value = JsonParticles.READER.read(manager, new ResourceLocation(this.key));
   }
}
