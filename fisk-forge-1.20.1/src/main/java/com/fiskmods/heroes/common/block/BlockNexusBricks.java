package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.client.texture.TextureNexusBricks;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;

public class BlockNexusBricks extends BlockSH {
   public BlockNexusBricks() {
      super(Material.rock);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = TextureHelper.registerIcon(iconRegister, this.getTextureName(), new TextureNexusBricks(this.getTextureName()));
   }
}
