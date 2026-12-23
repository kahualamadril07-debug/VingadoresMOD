package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;

public class BlockLunarBricks extends Block {
   public static final String[] NAMES = new String[]{"default", "polished", "chiseled"};
   public static final String[] TEXTURE_NAMES = new String[]{null, "polished", "chiseled"};
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockLunarBricks() {
      super(Material.rock);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      if (metadata < 0 || metadata >= TEXTURE_NAMES.length) {
         metadata = 0;
      }

      return this.icons[metadata];
   }

   public int damageDropped(int metadata) {
      return metadata;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      for (int i = 0; i < TEXTURE_NAMES.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[TEXTURE_NAMES.length];

      for (int i = 0; i < this.icons.length; i++) {
         String s = this.getTextureName();
         if (TEXTURE_NAMES[i] != null) {
            s = s + "_" + TEXTURE_NAMES[i];
         }

         this.icons[i] = iconRegister.registerIcon(s);
      }
   }
}
