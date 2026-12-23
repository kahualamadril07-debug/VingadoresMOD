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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import javax.vecmath.Point3i;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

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
      super(Material.field_151576_e);
      this.func_149672_a(Block.field_149769_e);
      this.setHarvestLevel("pickaxe", 0);
      this.func_149711_c(3.5F);
      this.func_149752_b(10.0F);
      this.isBurning = burning;
   }

   public boolean func_149662_c() {
      return false;
   }

   public boolean func_149686_d() {
      return false;
   }

   public void func_149743_a(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      int metadata = world.func_72805_g(x, y, z);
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

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      ItemStack stack;
      if (player.func_82247_a(x, y, z, side, stack = player.func_70694_bm())) {
         TileEntityPizzaOven tile = (TileEntityPizzaOven)world.func_147438_o(x, y, z);
         if (tile != null) {
            ItemStack result = null;
            int slot = 0;

            for (int i = TileEntityPizzaOven.INGREDIENTS.length - 1; i >= 0; i--) {
               ItemStack stack1 = tile.func_70301_a(TileEntityPizzaOven.INGREDIENTS[i]);
               if (stack1 != null) {
                  result = stack1;
                  slot = TileEntityPizzaOven.INGREDIENTS[i];
                  break;
               }
            }

            if (result == null || tile.hasResult()) {
               slot = 0;
               result = tile.func_70301_a(0);
            }

            if (result != null && (stack == null || stack != null && stack.func_77973_b() == Items.field_151038_n)) {
               result = result.func_77946_l();
               if (!player.field_71071_by.func_70441_a(result)) {
                  player.func_71019_a(result, false);
               }

               if (!world.field_72995_K) {
                  if (result.func_77973_b() == Item.func_150898_a(ModBlocks.pizza)) {
                     Pizza pizza = ItemPizza.get(result);
                     if (pizza != null && (pizza.flavor & 198104) > 0) {
                        player.func_71029_a(SHAchievements.BAD_PIZZA);
                     }
                  }

                  if (stack != null) {
                     stack.func_77972_a(1, player);
                  } else if (tile.isBurning()) {
                     player.func_70097_a(ModDamageSources.HOT_OVEN, 2.0F);
                  }

                  tile.func_70299_a(slot, null);
                  tile.func_70296_d();
               }

               return true;
            }

            if (stack != null) {
               boolean hasResult = false;
               if (stack.func_77973_b() == Items.field_151044_h) {
                  hasResult = tile.addFuel(stack);
               } else if (stack.func_77973_b() == ModItems.pizzaBottom) {
                  hasResult = tile.addBottom(stack);
               } else if (PizzaRecipes.INSTANCE.get(stack) != null) {
                  hasResult = tile.addIngredient(stack);
               }

               if (hasResult) {
                  if (!world.field_72995_K && !player.field_71075_bZ.field_75098_d && --stack.field_77994_a <= 0) {
                     player.func_70062_b(0, null);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   public void func_149726_b(World world, int x, int y, int z) {
      super.func_149726_b(world, x, y, z);
      this.setDefaultFacing(world, x, y, z);
   }

   private void setDefaultFacing(World world, int x, int y, int z) {
      if (!world.field_72995_K) {
         Block block = world.func_147439_a(x, y, z - 1);
         Block block1 = world.func_147439_a(x, y, z + 1);
         Block block2 = world.func_147439_a(x - 1, y, z);
         Block block3 = world.func_147439_a(x + 1, y, z);
         byte b = 0;
         if (block.func_149730_j() && !block1.func_149730_j()) {
            b = 2;
         }

         if (block1.func_149730_j() && !block.func_149730_j()) {
            b = 0;
         }

         if (block2.func_149730_j() && !block3.func_149730_j()) {
            b = 1;
         }

         if (block3.func_149730_j() && !block2.func_149730_j()) {
            b = 3;
         }

         world.func_72921_c(x, y, z, b, 2);
      }
   }

   public static void setState(boolean state, World world, int x, int y, int z) {
      int i = world.func_72805_g(x, y, z);
      TileEntity tile = world.func_147438_o(x, y, z);
      updatingState = true;
      if (state) {
         world.func_147449_b(x, y, z, ModBlocks.pizzaOvenLit);
      } else {
         world.func_147449_b(x, y, z, ModBlocks.pizzaOven);
      }

      updatingState = false;
      world.func_72921_c(x, y, z, i, 2);
      if (tile != null) {
         tile.func_145829_t();
         world.func_147455_a(x, y, z, tile);
         tile.func_145836_u();
      }
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      int rot = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
      world.func_72921_c(x, y, z, rot, 2);
   }

   public int func_149645_b() {
      return RenderBlockPizzaOven.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public void func_149734_b(World world, int x, int y, int z, Random rand) {
      if (this.isBurning) {
         int l = world.func_72805_g(x, y, z);
         float f = x + 0.5F;
         float f1 = y + (5.0F + rand.nextFloat() * 2.0F) / 16.0F;
         float f2 = z + 0.5F;
         float f3 = rand.nextFloat() * 0.6F - 0.3F;
         float f4 = rand.nextFloat() * 0.6F - 0.3F;
         world.func_72869_a("smoke", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         world.func_72869_a("flame", f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);

         Block block;
         while ((block = world.func_147439_a(x, y + 1, z)) == Blocks.field_150336_V || block instanceof BlockWall) {
            y++;
         }

         if (!world.func_147439_a(x, y + 1, z).func_149662_c() && world.func_147439_a(x, y, z) != Blocks.field_150336_V) {
            f3 = (rand.nextFloat() - 0.5F) * 0.4F;
            f4 = (rand.nextFloat() - 0.5F) * 0.4F;
            world.func_72869_a("largesmoke", f + f3, y + 1, f2 + f4, 0.0, 0.0, 0.0);
         }
      }
   }

   private Point3i getSmokeOutput(World world, int x, int y, int z) {
      if (world.func_147439_a(x, y + 1, z) instanceof BlockWall) {
      }

      if (!world.func_147439_a(x, y + 1, z).func_149662_c()) {
      }

      return null;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Item.func_150898_a(ModBlocks.pizzaOven);
   }

   @SideOnly(Side.CLIENT)
   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(ModBlocks.pizzaOven);
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      if (!updatingState) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.func_147453_f(x, y, z, block);
      }

      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityPizzaOven();
   }

   public boolean func_149740_M() {
      return true;
   }

   public int func_149736_g(World world, int x, int y, int z, int metadata) {
      return Container.func_94526_b((IInventory)world.func_147438_o(x, y, z));
   }

   @SideOnly(Side.CLIENT)
   public boolean func_149646_a(IBlockAccess world, int x, int y, int z, int side) {
      return side != renderingPart ? renderingPart == -1 : renderingInside == (side != 0 && side != 1 && side != ROTATION_MATRIX[renderingMetadata & 3]);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      if (side == renderingPart) {
         return side == 1 ? this.plateIcon : (side == ROTATION_MATRIX[metadata & 3] ? this.backIcon : this.insideIcon);
      } else {
         return side == 1
            ? this.topIcon
            : (side == 0 ? Blocks.field_150336_V.func_149691_a(side, metadata) : (side != ROTATION_MATRIX[metadata & 3] ? this.field_149761_L : this.frontIcon));
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      String s = this.isBurning ? "_lit" : "";
      this.field_149761_L = iconRegister.func_94245_a("fiskheroes:masonry_oven_side");
      this.frontIcon = iconRegister.func_94245_a("fiskheroes:masonry_oven_front" + s);
      this.plateIcon = iconRegister.func_94245_a("fiskheroes:masonry_oven_plate" + s);
      this.insideIcon = iconRegister.func_94245_a("fiskheroes:masonry_oven_inside" + s);
      this.backIcon = iconRegister.func_94245_a("fiskheroes:masonry_oven_back" + s);
      this.topIcon = iconRegister.func_94245_a("fiskheroes:masonry_oven_top");
   }
}
