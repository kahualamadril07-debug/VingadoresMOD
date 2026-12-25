package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.common.Pair;
import com.mojang.blaze3d.platform.GlStateManager;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de StitchedTexture (1.7.10): textura gerada por operações (hue/mescla) sobre
 * uma base. SimpleTexture/TextureUtil viram AbstractTexture + NativeImage no 1.21.1.
 * NOTA (lote pack): os caminhos das operações passam por TexturePath/ResourceVarTx e a
 * operação STITCH pelo JsonTextureStitcher — aqui os valores são tratados como caminhos
 * diretos e STITCH é identidade, até o lote pack entrar.
 */
public class StitchedTexture extends AbstractTexture {
   private final List<Pair<TextureOperation, Object>> transforms;
   private final ResourceLocation texture;
   private final Object[] args;

   public StitchedTexture(ResourceLocation texture, List<Pair<TextureOperation, Object>> transforms, Object[] args) {
      this.texture = texture;
      this.args = args;
      this.transforms = transforms;
   }

   @Override
   public void loadTexture(ResourceManager manager) throws IOException {
      BufferedImage image = TextureHelper.readImage(manager, this.texture);

      for (Pair<TextureOperation, Object> p : this.transforms) {
         if (p.getKey() == TextureOperation.HUE) {
            float f;
            if (p.getValue() instanceof Number) {
               f = ((Number) p.getValue()).floatValue();
            } else {
               f = Float.parseFloat(String.valueOf(p.getValue()));
            }

            image = TextureHelper.hueShiftTexture(image, f);
         } else if (p.getKey() == TextureOperation.STITCH) {
            // NOTA (lote pack): JsonTextureStitcher.restitch — identidade por ora
         } else {
            ResourceLocation other = ResourceLocation.tryParse(String.valueOf(p.getValue()));
            if (other != null) {
               image = TextureHelper.modifyTexture(image, TextureHelper.readImage(manager, other), p.getKey());
            }
         }
      }

      GlStateManager._bindTexture(super.getId());
      TextureHelper.toNativeImage(image).upload(0, 0, 0, false);
   }
}
