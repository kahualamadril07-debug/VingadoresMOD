// Port fiel do original 1.7.10 (Fase 6d) - recurso de textura estatico (caminho fixo).
// NOTA (1.21.1): o bind imediato (func_110577_a) nao existe — getTexture
// carrega/registra sem bindar (o passe real e do lote hero-render).
package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class ResourceVar implements IResourceVar {
   public final String path;
   public final ResourceLocation resource;

   public ResourceVar(String texture, String textureDir) {
      this.path = texture;
      this.resource = ResourceLocation.parse(TexturePath.format(texture, textureDir));
   }

   @Override
   public void load(TextureManager manager) {
      manager.getTexture(this.resource);
   }

   @Override
   public ResourceLocation get(Entity entity, ItemStack stack) {
      return this.resource;
   }

   @Override
   public ImmutableSet<ResourceLocation> getResources() {
      return ImmutableSet.of(this.resource);
   }

   public static ResourceVar read(JsonReader in, String textureDir) throws IOException {
      return in.peek() == JsonToken.STRING ? new ResourceVar(in.nextString(), textureDir) : null;
   }
}
