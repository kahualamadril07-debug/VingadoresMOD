package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de TexturePair (1.7.10): par base+lights de textura de um traje.
 * NOTA (1.21.1/lote pack/hero): o render(Runnable) com bind de textura vira
 * buffers por RenderType (passe base com a luz dada, passe lights fullbright
 * 15728880 como o renderLights original); a resolução por herói entra no
 * lote render/hero — NULL aqui cai no orElse(TEXTURE) fiel dos chamadores.
 * (from(ResourceMap/MultiTexture) fiel entrou na Fase 6p.)
 */
public interface TexturePair {
   TexturePair NULL = new TexturePair() {
      @Override
      public ResourceLocation getBase() {
         return null;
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

   default TexturePair orElse(TexturePair texture) {
      return this;
   }

   static TexturePair of(ResourceLocation base) {
      return () -> base;
   }

   static TexturePair of(ResourceLocation base, ResourceLocation lights) {
      return new TexturePair.Impl(base, lights);
   }

   // fiel: render() = passe base + renderLights() (fullbright) se houver lights
   default void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, BiConsumer<VertexConsumer, Integer> draw) {
      if (this.getBase() != null) {
         VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.getBase()));
         draw.accept(consumer, packedLight);
      }

      if (this.getLights() != null) {
         VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.getLights()));
         draw.accept(consumer, 15728880);
      }
   }

   // fiel (Fase 6p): resolucao base+lights via ResourceMap.Provider (HeroRenderer)
   public static TexturePair from(ResourceMap.Provider provider, Entity entity, ItemStack stack, MultiTexture tex) {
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

   public static TexturePair from(ResourceMap.Provider provider, Entity entity, MultiTexture tex) {
      return from(provider, entity, null, tex);
   }

   class Impl implements TexturePair {
      private final ResourceLocation base;
      private final ResourceLocation lights;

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
