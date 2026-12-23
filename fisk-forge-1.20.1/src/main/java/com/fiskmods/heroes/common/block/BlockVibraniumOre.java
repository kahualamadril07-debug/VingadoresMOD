package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockVibraniumOre;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.BlockGetter;

public class BlockVibraniumOre extends BlockOreBase {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon overlay;

   public BlockVibraniumOre() {
      super(true, true);
      this.setItemDrop(t -> ModItems.rawVibranium);
      this.setHarvestLvl("pickaxe", 2);
      this.setLightLevel(0.625F);
      this.setHardness(3.0F);
      this.setResistance(2000.0F);
      this.setXpDrop(2, 5);
   }

   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      if (renderPass == 0) {
         int i = super.getMixedBrightnessForBlock(world, x, y, z);
         int i1 = i >> 20 & 65535;
         int j1 = i >> 4 & 65535;
         return i1 << 20 | Math.max(12, j1) << 4;
      } else {
         return super.getMixedBrightnessForBlock(world, x, y, z);
      }
   }

   public int getRenderShape() {
      return RenderBlockVibraniumOre.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return renderPass == 1 ? this.blockIcon : this.overlay;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.overlay = iconRegister.registerIcon(this.getTextureName() + "_overlay");
   }
}
