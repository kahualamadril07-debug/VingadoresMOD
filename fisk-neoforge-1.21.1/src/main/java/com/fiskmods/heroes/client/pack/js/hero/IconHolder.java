// Port fiel do original 1.7.10 (Fase 6c) - holder de icones (sprites do atlas de icones do mod).
// NOTA (1.21.1): IIcon nao existe mais — o valor vira TextureAtlasSprite[]
// (IconTextureMap do port); o fallback de icones papercraft vanilla do
// bind() nao tem equivalente direto e devolve o valor (possivelmente null)
// ate o lote de render de beams/icones.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class IconHolder extends ResourceHolder<TextureAtlasSprite[]> {
   public IconHolder(String key) {
      super(key);
      IconTextureMap.listenFor(String.format(key, 0));
      IconTextureMap.listenFor(String.format(key, 1));
   }

   protected TextureAtlasSprite[] bind() {
      // NOTA: fallback papercraft (Blocks.field_150480_ab.getIcon) sem
      // equivalente IIcon no 1.21.1 — lote beam-icon
      return this.value;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = new TextureAtlasSprite[2];
      this.value[0] = IconTextureMap.get(String.format(this.key, 0));
      this.value[1] = IconTextureMap.get(String.format(this.key, 1));
      if (this.value[0] == null || this.value[1] == null) {
         this.value = null;
      }
   }
}
