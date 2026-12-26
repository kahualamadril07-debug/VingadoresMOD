package com.fiskmods.heroes.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de TexturePair (1.7.10): par base+lights de textura de um traje.
 * NOTA (1.21.1/lote pack/hero): o render(Runnable) com bind de textura e o
 * from(ResourceMap/MultiTexture) viram buffers por RenderType (passe base
 * com a luz dada, passe lights fullbright 15728880 como o renderLights
 * original); a resolução por herói (HeroRendererJson/livery) entra no lote
 * render/hero — NULL aqui cai no orElse(TEXTURE) fiel dos chamadores.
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
