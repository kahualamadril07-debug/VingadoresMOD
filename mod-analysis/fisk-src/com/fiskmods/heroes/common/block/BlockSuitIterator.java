package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockSuitIterator extends Block {
   private IIcon iconTop;
   private IIcon iconBottom;
   private IIcon iconPowered;

   public BlockSuitIterator() {
      super(Material.field_151573_f);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K && player.func_82247_a(x, y, z, side, player.func_70694_bm())) {
         player.openGui("fiskheroes", 6, world, x, y, z);
      }

      return true;
   }

   public int func_149738_a(World world) {
      return 1;
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      boolean powered = world.func_72864_z(x, y, z) || world.func_72864_z(x, y + 1, z);
      boolean prevPowered = world.func_72805_g(x, y, z) > 0;
      if (powered && !prevPowered) {
         world.func_72921_c(x, y, z, 1, 2);
         if (!world.field_72995_K) {
            TileEntity tileentity = world.func_147438_o(x, y + 1, z);
            if (tileentity instanceof TileEntityDisplayStandBase) {
               TileEntityDisplayStandBase tile = (TileEntityDisplayStandBase)tileentity;
               if (HeroTracker.getPartialHero(tile) != null) {
                  HeroIteration iter = HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(SHHelper.getEquipment(tile, 0)));
                  if (iter != null) {
                     do {
                        while ((iter = iter.hero.getIteration(iter.getId() + 1)) == null) {
                        }
                     } while (iter.isVanity());

                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = tile.func_70301_a(i);
                        if (stack != null) {
                           stack = ItemHeroArmor.set(stack, iter, false).func_77946_l();
                           tile.func_70299_a(i, stack);
                        }
                     }

                     world.func_72926_e(1000, x, y, z, 0);
                     tile.func_70296_d();
                  }
               }
            }
         }
      } else if (!powered && prevPowered) {
         world.func_72921_c(x, y, z, 0, 2);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : (metadata == 0 ? this.field_149761_L : this.iconPowered));
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a(this.func_149641_N() + "_side");
      this.iconPowered = iconRegister.func_94245_a(this.func_149641_N() + "_side_powered");
      this.iconBottom = iconRegister.func_94245_a(this.func_149641_N() + "_bottom");
      this.iconTop = iconRegister.func_94245_a(this.func_149641_N() + "_top");
   }
}
