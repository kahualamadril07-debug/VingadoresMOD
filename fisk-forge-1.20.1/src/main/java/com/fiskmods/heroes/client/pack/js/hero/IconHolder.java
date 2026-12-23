package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.IIcon;

@Accessor("JS Renderer Resources")
public class IconHolder extends ResourceHolder<IIcon[]> {
   public IconHolder(String key) {
      super(key);
      IconTextureMap.listenFor(String.format(key, 0));
      IconTextureMap.listenFor(String.format(key, 1));
   }

   protected IIcon[] bind() {
      if (this.value == null) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         return new IIcon[]{Blocks.fire.getFireIcon(0), Blocks.fire.getFireIcon(1)};
      } else {
         Minecraft.getMinecraft().getTextureManager().bindTexture(IconTextureMap.LOCATION);
         return this.value;
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      this.value = new IIcon[2];
      this.value[0] = IconTextureMap.get(String.format(this.key, 0));
      this.value[1] = IconTextureMap.get(String.format(this.key, 1));
      if (this.value[0] == null || this.value[1] == null) {
         this.value = null;
      }
   }
}
