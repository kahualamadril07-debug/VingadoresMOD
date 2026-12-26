// Port fiel do original 1.7.10 (Fase 6d) - recurso de textura variavel por entidade/stack.
package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface IResourceVar {
   void load(TextureManager var1);

   ResourceLocation get(Entity var1, ItemStack var2);

   ImmutableSet<ResourceLocation> getResources();
}
