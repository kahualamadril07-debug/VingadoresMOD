package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public class BlockPizza extends Block implements EntityBlock {
   public BlockPizza() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.cake));
      float f = 0.0625F;
      this.setBlockBounds(f * 1.5F, 0.0F, f * 1.5F, f * 14.5F, f, f * 14.5F);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean canOcclude() {
      return false;
   }

   public int getRenderShape() {
      return -1;
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      if (tile instanceof TileEntityPizza) {
         ((TileEntityPizza)tile).pizza = ItemPizza.get(stack);
      }

      world.setBlockMetadataWithNotify(x, y, z, stack.getDamageValue(), 2);
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      this.tryEat(world, x, y, z, player);
      return true;
   }

   protected void tryEat(Level world, int x, int y, int z, Player player) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata <= 7 && player.canEat(true)) {
         BlockEntity tile = world.getBlockEntity(x, y, z);
         if (tile instanceof TileEntityPizza) {
            Pizza pizza = ((TileEntityPizza)tile).pizza;
            if (pizza == null) {
               pizza = new Pizza();
            }

            pizza.applyEffects(player);
         }

         world.playSound(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 1.5F);
         if (metadata >= 7 && this == ModBlocks.pizza) {
            world.removeBlock(x, y, z);
         } else {
            world.setBlockMetadataWithNotify(x, y, z, metadata + 1, 2);
         }
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
      if (!this.canBlockStay(world, x, y, z)) {
         world.removeBlock(x, y, z);
      }
   }

   public boolean canBlockStay(Level world, int x, int y, int z) {
      return world.getBlockState(x, y - 1, z).defaultBlockState().isSolid();
   }

   public int quantityDropped(Random random) {
      return 0;
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return null;
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityPizza();
   }
}
