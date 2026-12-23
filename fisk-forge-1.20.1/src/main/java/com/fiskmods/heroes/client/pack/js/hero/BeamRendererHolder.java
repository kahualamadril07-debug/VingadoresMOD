package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

@Accessor("JS Renderer Resources")
public class BeamRendererHolder extends ResourceHolder<JsonBeam> {
   public BeamRendererHolder(String key) {
      super(key);
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      this.value = this.key == null ? null : JsonBeam.READER.read(manager, new ResourceLocation(this.key));
   }
}
