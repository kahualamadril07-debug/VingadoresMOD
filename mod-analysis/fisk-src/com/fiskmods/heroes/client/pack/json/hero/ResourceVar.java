package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class ResourceVar implements IResourceVar {
   public final String path;
   public final ResourceLocation resource;

   public ResourceVar(String texture, String textureDir) {
      this.path = texture;
      this.resource = new ResourceLocation(TexturePath.format(texture, textureDir));
   }

   @Override
   public void load(TextureManager manager) {
      manager.func_110577_a(this.resource);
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
