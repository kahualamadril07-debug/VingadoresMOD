package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.Level;

public class BlockSuitAugmentor extends Block {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;

   public BlockSuitAugmentor() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.iron));
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isClientSide && player.mayBuild(x, y, z, side, player.getMainHandItem())) {
         player.openGui("fiskheroes", 8, world, x, y, z);
      }

      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : this.blockIcon);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon(this.getTextureName() + "_side");
      this.iconTop = iconRegister.registerIcon(this.getTextureName() + "_top");
      this.iconBottom = iconRegister.registerIcon(this.getTextureName() + "_bottom");
   }
}
