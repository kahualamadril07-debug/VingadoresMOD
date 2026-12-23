package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockPizza extends Block implements ITileEntityProvider {
   public BlockPizza() {
      super(Material.field_151568_F);
      float f = 0.0625F;
      this.func_149676_a(f * 1.5F, 0.0F, f * 1.5F, f * 14.5F, f, f * 14.5F);
   }

   public boolean func_149686_d() {
      return false;
   }

   public boolean func_149662_c() {
      return false;
   }

   public int func_149645_b() {
      return -1;
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityPizza) {
         ((TileEntityPizza)tile).pizza = ItemPizza.get(stack);
      }

      world.func_72921_c(x, y, z, stack.func_77960_j(), 2);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      this.tryEat(world, x, y, z, player);
      return true;
   }

   protected void tryEat(World world, int x, int y, int z, EntityPlayer player) {
      int metadata = world.func_72805_g(x, y, z);
      if (metadata <= 7 && player.func_71043_e(true)) {
         TileEntity tile = world.func_147438_o(x, y, z);
         if (tile instanceof TileEntityPizza) {
            Pizza pizza = ((TileEntityPizza)tile).pizza;
            if (pizza == null) {
               pizza = new Pizza();
            }

            pizza.applyEffects(player);
         }

         world.func_72908_a(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 1.5F);
         if (metadata >= 7 && this == ModBlocks.pizza) {
            world.func_147468_f(x, y, z);
         } else {
            world.func_72921_c(x, y, z, metadata + 1, 2);
         }
      }
   }

   public boolean func_149742_c(World world, int x, int y, int z) {
      return super.func_149742_c(world, x, y, z) && this.func_149718_j(world, x, y, z);
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      if (!this.func_149718_j(world, x, y, z)) {
         world.func_147468_f(x, y, z);
      }
   }

   public boolean func_149718_j(World world, int x, int y, int z) {
      return world.func_147439_a(x, y - 1, z).func_149688_o().func_76220_a();
   }

   public int func_149745_a(Random rand) {
      return 0;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return null;
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityPizza();
   }
}
