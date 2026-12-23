package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockUnstableQM;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;

public class BlockUnstableQM extends BlockSH {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockUnstableQM() {
      super(Material.rock);
   }

   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      return renderPass == 0 ? 15728880 : super.getMixedBrightnessForBlock(world, x, y, z);
   }

   public int getRenderType() {
      return RenderBlockUnstableQM.RENDER_ID;
   }

   public int damageDropped(int metadata) {
      return metadata;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return renderPass == 1 ? this.blockIcon : this.icons[Mth.clamp_int(metadata, 0, this.icons.length - 1)];
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List subItems) {
      subItems.add(new ItemStack(item, 1, 0));
      subItems.add(new ItemStack(item, 1, 1));
      subItems.add(new ItemStack(item, 1, 2));
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.icons = new IIcon[3];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getTextureName() + "_" + i);
      }
   }
}
