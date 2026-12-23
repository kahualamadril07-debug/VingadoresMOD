package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockPizzaBox extends BlockPizza {
   public BlockPizzaBox() {
      float f = 0.0625F;
      this.func_149676_a(f, 0.0F, f, 1.0F - f, f * 2.0F, 1.0F - f);
   }

   @Override
   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      super.func_149689_a(world, x, y, z, entity, stack);
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityPizzaBox) {
         int rot = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
         ((TileEntityPizzaBox)tile).rotation = rot == 1 ? 3 : (rot == 3 ? 1 : rot);
      }

      world.func_72921_c(x, y, z, stack.func_77960_j(), 2);
   }

   @Override
   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      TileEntityPizzaBox tile = (TileEntityPizzaBox)world.func_147438_o(x, y, z);
      if (tile != null) {
         int metadata = world.func_72805_g(x, y, z);
         if (tile.isOpen()) {
            if (metadata > 7) {
               ItemStack stack = player.func_70694_bm();
               if (stack != null && stack.func_77973_b() == Item.func_150898_a(ModBlocks.pizza)) {
                  tile.pizza = ItemPizza.get(stack);
                  world.func_72921_c(x, y, z, stack.func_77960_j(), 2);
                  world.func_72908_a(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_PIZZA_STEP.toString(), 1.0F, 0.5F);
                  if (!player.field_71075_bZ.field_75098_d && --stack.field_77994_a <= 0) {
                     player.func_70062_b(0, null);
                  }

                  return true;
               }
            } else if (!player.func_70093_af()) {
               return super.func_149727_a(world, x, y, z, player, side, hitX, hitY, hitZ);
            }
         }

         if (!world.field_72995_K) {
            tile.setOpen(!tile.isOpen());
         }

         return true;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public boolean func_149696_a(World world, int x, int y, int z, int key, int value) {
      TileEntity tile = world.func_147438_o(x, y, z);
      return tile != null ? tile.func_145842_c(key, value) : false;
   }

   public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
      if (!world.field_72995_K && (player == null || !player.field_71075_bZ.field_75098_d)) {
         ItemStack stack = new ItemStack(this, 1, world.func_72805_g(x, y, z));
         TileEntityPizza tile = (TileEntityPizza)world.func_147438_o(x, y, z);
         if (tile != null && tile.pizza != null && stack.func_77960_j() < 8) {
            ItemPizza.set(stack, tile.pizza);
         }

         float f = 0.7F;
         double d0 = world.field_73012_v.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = world.field_73012_v.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = world.field_73012_v.nextFloat() * f + (1.0F - f) * 0.5;
         EntityItem entityitem = new EntityItem(world, x + d0, y + d1, z + d2, stack);
         entityitem.field_145804_b = 10;
         world.func_72838_d(entityitem);
      }

      return super.removedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int func_149643_k(World world, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      return metadata < 8 ? 0 : 8;
   }

   @SideOnly(Side.CLIENT)
   public void func_149666_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 8));
   }

   @Override
   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityPizzaBox();
   }
}
