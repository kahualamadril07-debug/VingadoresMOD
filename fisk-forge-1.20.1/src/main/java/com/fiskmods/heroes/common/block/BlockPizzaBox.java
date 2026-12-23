package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class BlockPizzaBox extends BlockPizza {
   public BlockPizzaBox() {
      float f = 0.0625F;
      this.setBlockBounds(f, 0.0F, f, 1.0F - f, f * 2.0F, 1.0F - f);
   }

   @Override
   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      super.onBlockPlacedBy(world, x, y, z, entity, stack);
      BlockEntity tile = world.getBlockEntity(x, y, z);
      if (tile instanceof TileEntityPizzaBox) {
         int rot = Mth.floor(entity.yRot * 4.0F / 360.0F + 0.5) & 3;
         ((TileEntityPizzaBox)tile).rotation = rot == 1 ? 3 : (rot == 3 ? 1 : rot);
      }

      world.setBlockMetadataWithNotify(x, y, z, stack.getDamageValue(), 2);
   }

   @Override
   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      TileEntityPizzaBox tile = (TileEntityPizzaBox)world.getBlockEntity(x, y, z);
      if (tile != null) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (tile.isOpen()) {
            if (metadata > 7) {
               ItemStack stack = player.getMainHandItem();
               if (stack != null && stack.getItem() == Item.getItemFromBlock(ModBlocks.pizza)) {
                  tile.pizza = ItemPizza.get(stack);
                  world.setBlockMetadataWithNotify(x, y, z, stack.getDamageValue(), 2);
                  world.playSound(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 0.5F);
                  if (!player.getAbilities.instabuild && --stack.stackSize <= 0) {
                     player.setItemSlot(0, null);
                  }

                  return true;
               }
            } else if (!player.isShiftKeyDown()) {
               return super.use(world, x, y, z, player, side, hitX, hitY, hitZ);
            }
         }

         if (!world.isClientSide) {
            tile.setOpen(!tile.isOpen());
         }

         return true;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public boolean onBlockEventReceived(Level world, int x, int y, int z, int key, int value) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      return tile != null ? tile.receiveClientEvent(key, value) : false;
   }

   public boolean onDestroyedByPlayer(Level world, Player player, int x, int y, int z, boolean willHarvest) {
      if (!world.isClientSide && (player == null || !player.getAbilities.instabuild)) {
         ItemStack stack = new ItemStack(this, 1, world.getBlockMetadata(x, y, z));
         TileEntityPizza tile = (TileEntityPizza)world.getBlockEntity(x, y, z);
         if (tile != null && tile.pizza != null && stack.getDamageValue() < 8) {
            ItemPizza.set(stack, tile.pizza);
         }

         float f = 0.7F;
         double d0 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(world, x + d0, y + d1, z + d2, stack);
         entityitem.delayBeforeCanPickup = 10;
         world.addFreshEntity(entityitem);
      }

      return super.onDestroyedByPlayer(world, player, x, y, z, willHarvest);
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
