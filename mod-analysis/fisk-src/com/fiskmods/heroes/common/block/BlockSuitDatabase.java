package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockSuitDatabase extends Block implements ITileEntityProvider {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;

   public BlockSuitDatabase() {
      super(Material.field_151573_f);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      ItemStack stack;
      if (world.field_72995_K && player.func_82247_a(x, y, z, side, stack = player.func_70694_bm())) {
         player.openGui("fiskheroes", stack != null && stack.func_77973_b() == ModItems.suitDrive ? 10 : 9, world, x, y, z);
         TileEntity tile = world.func_147438_o(x, y, z);
         if (tile instanceof TileEntitySuitDatabase) {
            ((TileEntitySuitDatabase)tile).sendToServer(buf -> buf.writeBoolean(true));
         }
      }

      return true;
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntitySuitDatabase();
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : this.field_149761_L);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a(this.func_149641_N() + "_side");
      this.iconTop = iconRegister.func_94245_a(this.func_149641_N() + "_top");
      this.iconBottom = iconRegister.func_94245_a(this.func_149641_N() + "_bottom");
   }
}
