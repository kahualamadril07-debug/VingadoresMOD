package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx;
import com.fiskmods.heroes.client.pack.json.hero.TexturePath;
import com.fiskmods.heroes.client.pack.json.stitcher.JsonTextureStitcher;
import com.fiskmods.heroes.common.Pair;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

public class StitchedTexture extends SimpleTexture {
   private final List<Pair<TextureOperation, Object>> transforms;
   private final ResourceVarTx tx;
   private final Object[] args;

   public StitchedTexture(ResourceLocation texture, ResourceVarTx tx, List<Pair<TextureOperation, Object>> transforms, Object[] args) {
      super(texture);
      this.tx = tx;
      this.args = args;
      this.transforms = transforms;
   }

   public void func_110551_a(IResourceManager manager) throws IOException {
      this.func_147631_c();
      BufferedImage image = TextureHelper.readImage(manager, this.field_110568_b);

      for (Pair<TextureOperation, Object> p : this.transforms) {
         if (p.getKey() == TextureOperation.HUE) {
            float f = 0.0F;
            if (p.getValue() instanceof Number) {
               f = ((Number)p.getValue()).floatValue();
            } else {
               f = Float.parseFloat(TexturePath.of(this.tx, String.valueOf(p.getValue())).formatRaw(this.args));
            }

            image = TextureHelper.hueShiftTexture(image, f);
         } else if (p.getKey() == TextureOperation.STITCH) {
            String s = TexturePath.of(this.tx, String.valueOf(p.getValue())).formatRaw(this.args);
            JsonTextureStitcher stitcher = JsonTextureStitcher.READER.read(manager, new ResourceLocation(s));
            image = stitcher.restitch(image);
         } else {
            ResourceLocation other = new ResourceLocation(TexturePath.of(this.tx, String.valueOf(p.getValue())).formatPath(this.args));
            image = TextureHelper.modifyTexture(image, TextureHelper.readImage(manager, other), p.getKey());
            this.tx.resources.add(other);
         }
      }

      TextureUtil.func_110989_a(this.func_110552_b(), image, false, false);
   }
}
