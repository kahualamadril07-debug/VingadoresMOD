package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ITileEntityProvider;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.level.Level;

public class BlockPizza extends Block implements ITileEntityProvider {
   public BlockPizza() {
      super(Material.cake);
      float f = 0.0625F;
      this.setBlockBounds(f * 1.5F, 0.0F, f * 1.5F, f * 14.5F, f, f * 14.5F);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityPizza) {
         ((TileEntityPizza)tile).pizza = ItemPizza.get(stack);
      }

      world.setBlockMetadataWithNotify(x, y, z, stack.getMetadata(), 2);
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      this.tryEat(world, x, y, z, player);
      return true;
   }

   protected void tryEat(Level world, int x, int y, int z, Player player) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata <= 7 && player.canEat(true)) {
         BlockEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof TileEntityPizza) {
            Pizza pizza = ((TileEntityPizza)tile).pizza;
            if (pizza == null) {
               pizza = new Pizza();
            }

            pizza.applyEffects(player);
         }

         world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 1.5F);
         if (metadata >= 7 && this == ModBlocks.pizza) {
            world.setBlockToAir(x, y, z);
         } else {
            world.setBlockMetadataWithNotify(x, y, z, metadata + 1, 2);
         }
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      if (!this.canBlockStay(world, x, y, z)) {
         world.setBlockToAir(x, y, z);
      }
   }

   public boolean canBlockStay(Level world, int x, int y, int z) {
      return world.getBlock(x, y - 1, z).getMaterial().isSolid();
   }

   public int quantityDropped(Random rand) {
      return 0;
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return null;
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityPizza();
   }
}
