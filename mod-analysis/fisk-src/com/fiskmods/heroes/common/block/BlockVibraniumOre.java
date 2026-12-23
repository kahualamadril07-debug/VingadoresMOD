package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockVibraniumOre;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockVibraniumOre extends BlockOreBase {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon overlay;

   public BlockVibraniumOre() {
      super(true, true);
      this.setItemDrop(t -> ModItems.rawVibranium);
      this.setHarvestLvl("pickaxe", 2);
      this.func_149715_a(0.625F);
      this.func_149711_c(3.0F);
      this.func_149752_b(2000.0F);
      this.setXpDrop(2, 5);
   }

   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      if (renderPass == 0) {
         int i = super.func_149677_c(world, x, y, z);
         int i1 = i >> 20 & 65535;
         int j1 = i >> 4 & 65535;
         return i1 << 20 | Math.max(12, j1) << 4;
      } else {
         return super.func_149677_c(world, x, y, z);
      }
   }

   public int func_149645_b() {
      return RenderBlockVibraniumOre.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return renderPass == 1 ? this.field_149761_L : this.overlay;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      super.func_149651_a(iconRegister);
      this.overlay = iconRegister.func_94245_a(this.func_149641_N() + "_overlay");
   }
}
