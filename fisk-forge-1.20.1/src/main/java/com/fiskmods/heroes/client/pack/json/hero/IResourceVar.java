package com.fiskmods.heroes.client.pack.json.hero;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public interface IResourceVar {
   void load(TextureManager var1);

   ResourceLocation get(Entity var1, ItemStack var2);

   ImmutableSet<ResourceLocation> getResources();
}
