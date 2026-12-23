package com.fiskmods.heroes.client.texture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.player.EntityPlayer;

@SideOnly(Side.CLIENT)
public class TextureNexusBricks extends TextureAtlasSprite {
   public TextureNexusBricks(String texture) {
      super(texture);
   }

   public void func_94219_l() {
      if (!this.field_110976_a.isEmpty()) {
         Minecraft mc = Minecraft.func_71410_x();
         EntityPlayer p = mc.field_71439_g;
         if (p != null) {
            int i = (int)(Math.abs(p.field_70165_t + p.field_70163_u + p.field_70161_v) * this.field_110976_a.size() / 4.0 % this.field_110976_a.size());
            if (i != this.field_110973_g && i >= 0 && i < this.field_110976_a.size()) {
               this.field_110973_g = i;
               TextureUtil.func_147955_a(
                  (int[][])this.field_110976_a.get(i), this.field_130223_c, this.field_130224_d, this.field_110975_c, this.field_110974_d, false, false
               );
            }
         }
      }
   }
}
