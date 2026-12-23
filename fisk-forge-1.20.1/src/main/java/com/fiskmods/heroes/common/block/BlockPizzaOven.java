package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.client.render.block.RenderBlockPizzaOven;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import java.util.Random;
import javax.vecmath.Point3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockContainer;
import net.minecraft.world.level.block.BlockWall;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockPizzaOven extends BlockContainer {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};
   private static boolean updatingState;
   public static int renderingPart;
   public static int renderingMetadata;
   public static boolean renderingInside;
   private final Random rand = new Random();
   private final boolean isBurning;
   private IIcon topIcon;
   private IIcon frontIcon;
   private IIcon plateIcon;
   private IIcon insideIcon;
   private IIcon backIcon;

   protected BlockPizzaOven(boolean burning) {
      super(Material.rock);
      this.setStepSound(Block.soundTypeStone);
      this.setHarvestLevel("pickaxe", 0);
      this.setHardness(3.5F);
      this.setResistance(10.0F);
      this.isBurning = burning;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void addCollisionBoxesToList(Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      int metadata = world.getBlockMetadata(x, y, z);
      int rotation = metadata & 3;
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      ASMHooks.addCollisionBoxToList(0.0F, 0.0F, 0.0F, 1.0F, f0, 1.0F, aabb, list, x, y, z);
      ASMHooks.addCollisionBoxToList(0.0F, f1, 0.0F, 1.0F, 1.0F, 1.0F, aabb, list, x, y, z);
      if (rotation != 0 && rotation != 2) {
         ASMHooks.addCollisionBoxToList(0.0F, f0, 0.0F, 1.0F, f1, f * 2.0F, aabb, list, x, y, z);
         ASMHooks.addCollisionBoxToList(0.0F, f0, 1.0F - f * 2.0F, 1.0F, f1, 1.0F, aabb, list, x, y, z);
         if (rotation == 3) {
            ASMHooks.addCollisionBoxToList(1.0F - f * 2.0F, f0, f * 2.0F, 1.0F, f1, 1.0F - f * 2.0F, aabb, list, x, y, z);
         } else {
            ASMHooks.addCollisionBoxToList(0.0F, f0, f * 2.0F, f * 2.0F, f1, 1.0F - f * 2.0F, aabb, list, x, y, z);
         }
      } else {
         ASMHooks.addCollisionBoxToList(0.0F, f0, 0.0F, f * 2.0F, f1, 1.0F, aabb, list, x, y, z);
         ASMHooks.addCollisionBoxToList(1.0F - f * 2.0F, f0, 0.0F, 1.0F, f1, 1.0F, aabb, list, x, y, z);
         if (rotation == 0) {
            ASMHooks.addCollisionBoxToList(f * 2.0F, f0, 1.0F - f * 2.0F, 1.0F - f * 2.0F, f1, 1.0F, aabb, list, x, y, z);
         } else {
            ASMHooks.addCollisionBoxToList(f * 2.0F, f0, 0.0F, 1.0F - f * 2.0F, f1, f * 2.0F, aabb, list, x, y, z);
         }
      }

      if ((metadata & 12) > 0) {
         ASMHooks.addCollisionBoxToList(f * 3.0F, f0, f * 3.0F, 1.0F - f * 3.0F, f0 + f * 1.0F, 1.0F - f * 3.0F, aabb, list, x, y, z);
      }
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      ItemStack stack;
      if (player.canPlayerEdit(x, y, z, side, stack = player.getHeldItem())) {
         TileEntityPizzaOven tile = (TileEntityPizzaOven)world.getTileEntity(x, y, z);
         if (tile != null) {
            ItemStack result = null;
            int slot = 0;

            for (int i = TileEntityPizzaOven.INGREDIENTS.length - 1; i >= 0; i--) {
               ItemStack stack1 = tile.getStackInSlot(TileEntityPizzaOven.INGREDIENTS[i]);
               if (stack1 != null) {
                  result = stack1;
                  slot = TileEntityPizzaOven.INGREDIENTS[i];
                  break;
               }
            }

            if (result == null || tile.hasResult()) {
               slot = 0;
               result = tile.getStackInSlot(0);
            }

            if (result != null && (stack == null || stack != null && stack.getItem() == Items.wooden_shovel)) {
               result = result.copy();
               if (!player.inventory.addItemStackToInventory(result)) {
                  player.dropPlayerItemWithRandomChoice(result, false);
               }

               if (!world.isRemote) {
                  if (result.getItem() == Item.getItemFromBlock(ModBlocks.pizza)) {
                     Pizza pizza = ItemPizza.get(result);
                     if (pizza != null && (pizza.flavor & 198104) > 0) {
                        player.triggerAchievement(SHAchievements.BAD_PIZZA);
                     }
                  }

                  if (stack != null) {
                     stack.damageItem(1, player);
                  } else if (tile.isBurning()) {
                     player.attackEntityFrom(ModDamageSources.HOT_OVEN, 2.0F);
                  }

                  tile.setInventorySlotContents(slot, null);
                  tile.markDirty();
               }

               return true;
            }

            if (stack != null) {
               boolean hasResult = false;
               if (stack.getItem() == Items.coal) {
                  hasResult = tile.addFuel(stack);
               } else if (stack.getItem() == ModItems.pizzaBottom) {
                  hasResult = tile.addBottom(stack);
               } else if (PizzaRecipes.INSTANCE.get(stack) != null) {
                  hasResult = tile.addIngredient(stack);
               }

               if (hasResult) {
                  if (!world.isRemote && !player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
                     player.setCurrentItemOrArmor(0, null);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   public void onBlockAdded(Level world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      this.setDefaultFacing(world, x, y, z);
   }

   private void setDefaultFacing(Level world, int x, int y, int z) {
      if (!world.isRemote) {
         Block block = world.getBlock(x, y, z - 1);
         Block block1 = world.getBlock(x, y, z + 1);
         Block block2 = world.getBlock(x - 1, y, z);
         Block block3 = world.getBlock(x + 1, y, z);
         byte b = 0;
         if (block.isFullBlock() && !block1.isFullBlock()) {
            b = 2;
         }

         if (block1.isFullBlock() && !block.isFullBlock()) {
            b = 0;
         }

         if (block2.isFullBlock() && !block3.isFullBlock()) {
            b = 1;
         }

         if (block3.isFullBlock() && !block2.isFullBlock()) {
            b = 3;
         }

         world.setBlockMetadataWithNotify(x, y, z, b, 2);
      }
   }

   public static void setState(boolean state, Level world, int x, int y, int z) {
      int i = world.getBlockMetadata(x, y, z);
      BlockEntity tile = world.getTileEntity(x, y, z);
      updatingState = true;
      if (state) {
         world.setBlock(x, y, z, ModBlocks.pizzaOvenLit);
      } else {
         world.setBlock(x, y, z, ModBlocks.pizzaOven);
      }

      updatingState = false;
      world.setBlockMetadataWithNotify(x, y, z, i, 2);
      if (tile != null) {
         tile.validate();
         world.setTileEntity(x, y, z, tile);
         tile.updateContainingBlockInfo();
      }
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int rot = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      world.setBlockMetadataWithNotify(x, y, z, rot, 2);
   }

   public int getRenderType() {
      return RenderBlockPizzaOven.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
      if (this.isBurning) {
         int l = world.getBlockMetadata(x, y, z);
         float f = x + 0.5F;
         float f1 = y + (5.0F + rand.nextFloat() * 2.0F) / 16.0F;
         float f2 = z + 0.5F;
         float f3 = rand.nextFloat() * 0.6F - 0.3F;
         float f4 = rand.nextFloat() * 0.6F - 0.3F;
         world.spawnParticle("smoke", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         world.spawnParticle("flame", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);

         Block block;
         while ((block = world.getBlock(x, y + 1, z)) == Blocks.brick_block || block instanceof BlockWall) {
            y++;
         }

         if (!world.getBlock(x, y + 1, z).isOpaqueCube() && world.getBlock(x, y, z) != Blocks.brick_block) {
            f3 = (rand.nextFloat() - 0.5F) * 0.4F;
            f4 = (rand.nextFloat() - 0.5F) * 0.4F;
            world.spawnParticle("largesmoke", f + f3, y + 1, f2 + f4, 0.0, 0.0, 0.0);
         }
      }
   }

   private Point3i getSmokeOutput(Level world, int x, int y, int z) {
      if (world.getBlock(x, y + 1, z) instanceof BlockWall) {
      }

      if (!world.getBlock(x, y + 1, z).isOpaqueCube()) {
      }

      return null;
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return Item.getItemFromBlock(ModBlocks.pizzaOven);
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(ModBlocks.pizzaOven);
   }

   public void breakBlock(Level world, int x, int y, int z, Block block, int metadata) {
      if (!updatingState) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.updateNeighborsAboutBlockChange(x, y, z, block);
      }

      super.breakBlock(world, x, y, z, block, metadata);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityPizzaOven();
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(Level world, int x, int y, int z, int metadata) {
      return AbstractContainerMenu.calcRedstoneFromInventory((Container)world.getTileEntity(x, y, z));
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(BlockGetter world, int x, int y, int z, int side) {
      return side != renderingPart ? renderingPart == -1 : renderingInside == (side != 0 && side != 1 && side != ROTATION_MATRIX[renderingMetadata & 3]);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      if (side == renderingPart) {
         return side == 1 ? this.plateIcon : (side == ROTATION_MATRIX[metadata & 3] ? this.backIcon : this.insideIcon);
      } else {
         return side == 1
            ? this.topIcon
            : (side == 0 ? Blocks.brick_block.getIcon(side, metadata) : (side != ROTATION_MATRIX[metadata & 3] ? this.blockIcon : this.frontIcon));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      String s = this.isBurning ? "_lit" : "";
      this.blockIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_side");
      this.frontIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_front" + s);
      this.plateIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_plate" + s);
      this.insideIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_inside" + s);
      this.backIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_back" + s);
      this.topIcon = iconRegister.registerIcon("fiskheroes:masonry_oven_top");
   }
}
