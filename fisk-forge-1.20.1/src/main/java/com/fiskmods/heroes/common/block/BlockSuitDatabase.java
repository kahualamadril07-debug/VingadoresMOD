package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.Level;

public class BlockSuitDatabase extends Block implements EntityBlock {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;

   public BlockSuitDatabase() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.iron));
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      ItemStack stack;
      if (world.isClientSide && player.mayBuild(x, y, z, side, stack = player.getMainHandItem())) {
         player.openGui("fiskheroes", stack != null && stack.getItem() == ModItems.suitDrive ? 10 : 9, world, x, y, z);
         BlockEntity tile = world.getBlockEntity(x, y, z);
         if (tile instanceof TileEntitySuitDatabase) {
            ((TileEntitySuitDatabase)tile).sendToServer(buf -> buf.writeBoolean(true));
         }
      }

      return true;
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntitySuitDatabase();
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
