package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.fiskmods.heroes.client.compat.TextureUtil;
import net.minecraft.world.entity.player.Player;

@SideOnly(Side.CLIENT)
public class TextureNexusBricks extends TextureAtlasSprite {
   public TextureNexusBricks(String texture) {
      super(texture);
   }

   public void updateAnimation() {
      if (!this.framesTextureData.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Player p = mc.player;
         if (p != null) {
            int i = (int)(Math.abs(p.getX() + p.getY() + p.getZ()) * this.framesTextureData.size() / 4.0 % this.framesTextureData.size());
            if (i != this.frameCounter && i >= 0 && i < this.framesTextureData.size()) {
               this.frameCounter = i;
               TextureUtil.uploadTextureMipmap(
                  (int[][])this.framesTextureData.get(i), this.width, this.height, this.originX, this.originY, false, false
               );
            }
         }
      }
   }
}
