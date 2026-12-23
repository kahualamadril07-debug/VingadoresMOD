package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockBulletPress extends BlockDirectional implements ITileEntityProvider {
   public BlockBulletPress() {
      super(Material.field_151573_f);
      this.setHarvestLevel("pickaxe", 2);
      this.func_149711_c(10.0F);
      this.func_149752_b(100.0F);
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

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB func_149633_g(World world, int x, int y, int z) {
      this.setBounds(world.func_72805_g(x, y, z));
      return super.func_149633_g(world, x, y, z);
   }

   public void func_149719_a(IBlockAccess world, int x, int y, int z) {
      this.setBounds(world.func_72805_g(x, y, z));
   }

   public void setBounds(int metadata) {
      if (isBottom(metadata)) {
         this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
      } else {
         this.func_149676_a(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void func_149743_a(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      int metadata = world.func_72805_g(x, y, z);
      int dir = func_149895_l(metadata);
      TileEntityBulletPress tile = null;
      boolean bottom = isBottom(metadata);
      float f = 0.0625F;
      float f1 = 0.0F;
      if (isBottom(metadata)) {
         tile = (TileEntityBulletPress)world.func_147438_o(x, y, z);
      } else if (world.func_147438_o(x, y - 1, z) instanceof TileEntityBulletPress) {
         tile = (TileEntityBulletPress)world.func_147438_o(x, y - 1, z);
      }

      if (tile != null) {
         f1 = tile.pressAmount * 4.5F;
      }

      this.addBox(0.0, 0.0, 0.0, 1.0, f * 12.0F, 1.0, x, y, z, dir, bottom, aabb, list);
      this.addBox(f / 2.0F, f * 12.0F, f * 2.0F, 1.0F - f / 2.0F, f * 13.0F, 1.0F - f * 6.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.25F, f * 13.0F, f * 2.5F, f * 4.25F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 4.25F, f * 13.0F, f * 2.5F, 1.0F - f * 2.25F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 5.5F, f * 13.0F, f * 2.5F, 1.0F - f * 5.5F, f * 17.0F, f * 9.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.0F, f * 17.0F, f * 2.0F, 1.0F - f * 2.0F, f * 18.0F, f * 10.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 5.0F, f * 18.0F, f * 5.0F, 1.0F - f * 5.0F, f * 19.0F, f * 7.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 6.5F, f * 18.0F, f * 3.5F, 1.0F - f * 6.5F, f * 20.0F, f * 8.5F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, f * 12.0F, 1.0F - f * 4.5F, f * 5.5F, f * 19.0F, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.5F, f * 12.0F, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 19.0F, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 2.0F, f * 19.0F - f1, 1.0F - f * 4.0F, f * 5.0F, f * 25.0F - f1, 1.0F - f, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.0F, f * 19.0F - f1, 1.0F - f * 4.0F, 1.0F - f * 2.0F, f * 25.0F - f1, 1.0F - f, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, f * 25.0F - f1, 1.0F - f * 4.5F, f * 5.5F, f * 27.0F - f1, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(1.0F - f * 5.5F, f * 25.0F - f1, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 27.0F - f1, 1.0F - f / 2.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f, 2.0F - f * 5.0F - f1, f, 1.0F - f, 2.0, 1.0, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 1.5F, 2.0F - f * 6.0F - f1, f * 2.0F, 1.0F - f * 1.5F, 2.0F - f * 5.0F - f1, f * 10.0F, x, y, z, dir, bottom, aabb, list);
      this.addBox(f * 3.0F, 2.0F - f * 8.0F - f1, f * 2.5F, 1.0F - f * 3.0F, 2.0F - f * 6.0F - f1, f * 9.5F, x, y, z, dir, bottom, aabb, list);
   }

   public void addBox(
      double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int x, int y, int z, int dir, boolean bottom, AxisAlignedBB aabb, List list
   ) {
      if (!bottom) {
         minY--;
         if (--maxY <= 0.0) {
            return;
         }

         if (minY < 0.0) {
            minY = 0.0;
         }
      } else {
         if (minY >= 1.0) {
            return;
         }

         if (maxY > 1.0) {
            maxY = 1.0;
         }
      }

      AxisAlignedBB aabb1;
      switch (dir) {
         case 1:
            aabb1 = AxisAlignedBB.func_72330_a(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX);
            break;
         case 2:
            aabb1 = AxisAlignedBB.func_72330_a(1.0 - maxX, minY, 1.0 - maxZ, 1.0 - minX, maxY, 1.0 - minZ);
            break;
         case 3:
            aabb1 = AxisAlignedBB.func_72330_a(minZ, minY, 1.0 - maxX, maxZ, maxY, 1.0 - minX);
            break;
         default:
            aabb1 = AxisAlignedBB.func_72330_a(minX, minY, minZ, maxX, maxY, maxZ);
      }

      aabb1.func_72317_d(x, y, z);
      if (aabb1.func_72326_a(aabb)) {
         list.add(aabb1);
      }
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K && player.func_82247_a(x, y, z, side, player.func_70694_bm())) {
         if (!isBottom(world.func_72805_g(x, y, z))) {
            y--;
         }

         if (world.func_147438_o(x, y, z) instanceof TileEntityBulletPress) {
            player.openGui("fiskheroes", 11, world, x, y, z);
         }
      }

      return true;
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      int metadata = world.func_72805_g(x, y, z);
      if (!isBottom(metadata)) {
         if (world.func_147439_a(x, y - 1, z) != this) {
            world.func_147468_f(x, y, z);
         }
      } else if (world.func_147439_a(x, y + 1, z) != this) {
         world.func_147468_f(x, y, z);
      }
   }

   public boolean func_149742_c(World world, int x, int y, int z) {
      return y < world.func_72800_K() - 1 && super.func_149742_c(world, x, y, z) && super.func_149742_c(world, x, y + 1, z);
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      int rotation = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
      world.func_147465_d(x, y, z, this, rotation, 2);
      world.func_147465_d(x, y + 1, z, this, rotation | 4, 2);
   }

   public int func_149656_h() {
      return 1;
   }

   public void func_149681_a(World world, int x, int y, int z, int metadata, EntityPlayer player) {
      if (player.field_71075_bZ.field_75098_d && !isBottom(metadata) && world.func_147439_a(x, y - 1, z) == this) {
         world.func_147468_f(x, y, z);
      }
   }

   @SubscribeEvent
   public boolean func_149696_a(World world, int x, int y, int z, int key, int value) {
      TileEntity tile = world.func_147438_o(x, y, z);
      return tile != null && tile.func_145842_c(key, value);
   }

   public static boolean isBottom(int metadata) {
      return (metadata & 4) == 0;
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return isBottom(metadata) ? new TileEntityBulletPress() : null;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return ModBlocks.titaniumBlock.func_149691_a(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
   }
}
