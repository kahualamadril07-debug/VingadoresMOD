package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BlockCreetleJar extends Block implements ITileEntityProvider {
   public BlockCreetleJar() {
      super(Material.field_151592_s);
      this.func_149683_g();
   }

   public void func_149683_g() {
      float f = 0.0625F;
      this.func_149676_a(f * 2.0F, 0.0F, f * 2.0F, 1.0F - f * 2.0F, 1.0F - f * 2.0F, 1.0F - f * 2.0F);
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

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         TileEntityCreetleJar jar = (TileEntityCreetleJar)tile;
         ItemStack stack = player.func_70694_bm();
         if (stack != null && stack.func_77973_b() == ModItems.creetleChip) {
            if (!world.field_72995_K) {
               jar.feed();
               if (!player.field_71075_bZ.field_75098_d) {
                  stack.field_77992_b = 5;
                  if (--stack.field_77994_a == 0) {
                     player.func_70062_b(0, null);
                  }
               }
            }

            EntityCreetle creetle = jar.getCreetle();
            if (creetle != null) {
               String s = "iconcrack_" + Item.func_150891_b(stack.func_77973_b());
               int num = 10;
               if (stack.func_77981_g()) {
                  s = s + "_" + stack.func_77960_j();
               }

               for (int i = 0; i < num; i++) {
                  Vec3 mot = Vec3.func_72443_a((world.field_73012_v.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                  mot.func_72440_a(player.field_70125_A * (float) Math.PI / 180.0F);
                  mot.func_72442_b(-(player.field_70177_z + 180.0F) * (float) Math.PI / 180.0F);
                  Vec3 pos = Vec3.func_72443_a((world.field_73012_v.nextFloat() - 0.5) * 0.3, -world.field_73012_v.nextFloat() * 0.6 - 0.3, 0.6);
                  pos.func_72440_a(player.field_70125_A * (float) Math.PI / 180.0F);
                  pos.func_72442_b(-(player.field_70177_z + 180.0F) * (float) Math.PI / 180.0F);
                  pos = pos.func_72441_c(creetle.field_70165_t, creetle.field_70163_u + creetle.func_70047_e(), creetle.field_70161_v);
                  world.func_72869_a(s, pos.field_72450_a, pos.field_72448_b, pos.field_72449_c, mot.field_72450_a, mot.field_72448_b + 0.05, mot.field_72449_c);
               }
            }

            if (world.field_73012_v.nextFloat() < 0.3F) {
               world.func_72956_a(player, "random.burp", 0.5F, world.field_73012_v.nextFloat() * 0.1F + 0.9F);
            }

            world.func_72956_a(player, "random.eat", 0.5F, world.field_73012_v.nextFloat() * 0.1F + 0.9F);
            return true;
         }
      }

      return false;
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         TileEntityCreetleJar jar = (TileEntityCreetleJar)tile;
         jar.setFoodLevel(stack.func_77960_j());
         if (stack.func_82837_s()) {
            jar.setCustomName(stack.func_82833_r());
         }
      }
   }

   public void writeToItemStack(TileEntityCreetleJar tile, ItemStack stack) {
      stack.func_77964_b(tile.getFoodLevel());
      if (tile.getCustomName() != null) {
         stack.func_151001_c(tile.getCustomName());
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      if (player.field_71075_bZ.field_75098_d && player.func_70093_af()) {
         return null;
      }

      ItemStack stack = super.getPickBlock(target, world, x, y, z, player);
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         this.writeToItemStack((TileEntityCreetleJar)tile, stack);
      }

      return stack;
   }

   public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
      int metadata = world.func_72805_g(x, y, z);
      if (!world.field_72995_K && (player == null || !player.field_71075_bZ.field_75098_d)) {
         ItemStack stack = new ItemStack(this, 1, this.func_149692_a(metadata));
         TileEntity tile = world.func_147438_o(x, y, z);
         if (tile instanceof TileEntityCreetleJar) {
            this.writeToItemStack((TileEntityCreetleJar)tile, stack);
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

   public int func_149745_a(Random random) {
      return 0;
   }

   public boolean func_149740_M() {
      return true;
   }

   public int func_149736_g(World world, int x, int y, int z, int side) {
      TileEntity tile = world.func_147438_o(x, y, z);
      return tile instanceof TileEntityCreetleJar ? ((TileEntityCreetleJar)tile).getPower() : 0;
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityCreetleJar();
   }

   @SideOnly(Side.CLIENT)
   public String func_149702_O() {
      return "fiskheroes:creetle_jar";
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return Blocks.field_150359_w.func_149691_a(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
   }
}
