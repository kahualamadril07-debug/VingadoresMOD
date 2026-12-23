package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class BlockPizzaBox extends BlockPizza {
   public BlockPizzaBox() {
      float f = 0.0625F;
      this.setBlockBounds(f, 0.0F, f, 1.0F - f, f * 2.0F, 1.0F - f);
   }

   @Override
   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      super.onBlockPlacedBy(world, x, y, z, entity, stack);
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityPizzaBox) {
         int rot = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
         ((TileEntityPizzaBox)tile).rotation = rot == 1 ? 3 : (rot == 3 ? 1 : rot);
      }

      world.setBlockMetadataWithNotify(x, y, z, stack.getMetadata(), 2);
   }

   @Override
   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      TileEntityPizzaBox tile = (TileEntityPizzaBox)world.getTileEntity(x, y, z);
      if (tile != null) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (tile.isOpen()) {
            if (metadata > 7) {
               ItemStack stack = player.getHeldItem();
               if (stack != null && stack.getItem() == Item.getItemFromBlock(ModBlocks.pizza)) {
                  tile.pizza = ItemPizza.get(stack);
                  world.setBlockMetadataWithNotify(x, y, z, stack.getMetadata(), 2);
                  world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 0.5F);
                  if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
                     player.setCurrentItemOrArmor(0, null);
                  }

                  return true;
               }
            } else if (!player.isSneaking()) {
               return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
            }
         }

         if (!world.isRemote) {
            tile.setOpen(!tile.isOpen());
         }

         return true;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public boolean onBlockEventReceived(Level world, int x, int y, int z, int key, int value) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      return tile != null ? tile.receiveClientEvent(key, value) : false;
   }

   public boolean removedByPlayer(Level world, Player player, int x, int y, int z, boolean willHarvest) {
      if (!world.isRemote && (player == null || !player.capabilities.isCreativeMode)) {
         ItemStack stack = new ItemStack(this, 1, world.getBlockMetadata(x, y, z));
         TileEntityPizza tile = (TileEntityPizza)world.getTileEntity(x, y, z);
         if (tile != null && tile.pizza != null && stack.getMetadata() < 8) {
            ItemPizza.set(stack, tile.pizza);
         }

         float f = 0.7F;
         double d0 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(world, x + d0, y + d1, z + d2, stack);
         entityitem.delayBeforeCanPickup = 10;
         world.spawnEntityInWorld(entityitem);
      }

      return super.removedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int getDamageValue(Level world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      return metadata < 8 ? 0 : 8;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 8));
   }

   @Override
   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityPizzaBox();
   }
}
