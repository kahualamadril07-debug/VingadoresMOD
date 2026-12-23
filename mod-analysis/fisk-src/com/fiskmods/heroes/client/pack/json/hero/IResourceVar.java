package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public interface IResourceVar {
   void load(TextureManager var1);

   ResourceLocation get(Entity var1, ItemStack var2);

   ImmutableSet<ResourceLocation> getResources();
}
