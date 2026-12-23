package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public interface TexturePair {
   TexturePair NULL = new TexturePair() {
      @Override
      public ResourceLocation getBase() {
         return null;
      }

      @Override
      public void render(Runnable render) {
      }

      @Override
      public void render(Runnable render, boolean enchanted) {
      }

      @Override
      public TexturePair orElse(TexturePair texture) {
         return texture;
      }
   };

   ResourceLocation getBase();

   default ResourceLocation getLights() {
      return null;
   }

   default void renderLights(Runnable render) {
      if (this.getLights() != null) {
         GL11.glDisable(2896);
         SHRenderHelper.setLighting(15728880);
         Minecraft.getMinecraft().getTextureManager().bindTexture(this.getLights());
         render.run();
         SHRenderHelper.resetLighting();
         GL11.glEnable(2896);
      }
   }

   default void render(Runnable render) {
      GL11.glEnable(3042);
      GL11.glEnable(3008);
      GL11.glBlendFunc(770, 771);
      if (this.getBase() != null) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(this.getBase());
         render.run();
      }

      this.renderLights(render);
      GL11.glDisable(3042);
   }

   default void render(Runnable render, boolean enchanted) {
      this.render(render);
      if (enchanted) {
         SHRenderHooks.renderEnchanted(render);
      }
   }

   default TexturePair orElse(TexturePair texture) {
      return this;
   }

   static TexturePair of(ResourceLocation base) {
      return () -> base;
   }

   static TexturePair of(ResourceLocation base, ResourceLocation lights) {
      return new TexturePair.Impl(base, lights);
   }

   default TexturePair coloredLights(final Vec3 color) {
      return new TexturePair() {
         @Override
         public ResourceLocation getBase() {
            return TexturePair.this.getBase();
         }

         @Override
         public ResourceLocation getLights() {
            return TexturePair.this.getLights();
         }

         @Override
         public void renderLights(Runnable render) {
            SHRenderHelper.setGlColor(color);
            TexturePair.super.renderLights(render);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      };
   }

   static TexturePair from(ResourceMap.Provider provider, Entity entity, ItemStack stack, MultiTexture tex) {
      if (!tex.isModified()) {
         return NULL;
      }

      ResourceLocation base = null;
      if (tex.hasTexture(0)) {
         base = provider.getResource(entity, stack, tex.get(0));
         if (!tex.hasTexture(1)) {
            return of(base);
         }
      } else if (!tex.hasTexture(1)) {
         return NULL;
      }

      return new TexturePair.Impl(base, provider.getResource(entity, stack, tex.get(1)));
   }

   static TexturePair from(ResourceMap.Provider provider, Entity entity, MultiTexture tex) {
      return from(provider, entity, null, tex);
   }

   class Impl implements TexturePair {
      private ResourceLocation base;
      private ResourceLocation lights;

      public Impl(ResourceLocation base, ResourceLocation lights) {
         this.base = base;
         this.lights = lights;
      }

      public Impl(ResourceLocation base) {
         this(base, null);
      }

      @Override
      public ResourceLocation getBase() {
         return this.base;
      }

      @Override
      public ResourceLocation getLights() {
         return this.lights;
      }
   }
}
