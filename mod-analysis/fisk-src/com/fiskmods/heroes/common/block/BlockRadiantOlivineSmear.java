package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockRadiantOlivineSmear;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockRadiantOlivineSmear extends Block {
   private int dropAmount = 1;

   public BlockRadiantOlivineSmear() {
      super(Material.field_151594_q);
      this.func_149715_a(0.75F);
   }

   public MovingObjectPosition func_149731_a(World world, int x, int y, int z, Vec3 src, Vec3 dst) {
      int metadata = world.func_72805_g(x, y, z);
      float f = 0.0625F;

      for (int i = 0; i < 4; i++) {
         if ((metadata & 1 << i) != 0) {
            if (i == 0) {
               this.func_149676_a(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
            } else if (i == 1) {
               this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
            } else if (i == 2) {
               this.func_149676_a(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else if (i == 3) {
               this.func_149676_a(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
            }

            MovingObjectPosition mop = super.func_149731_a(world, x, y, z, src, dst);
            if (mop != null) {
               mop.subHit = i;
               return mop;
            }
         }
      }

      if (this == ModBlocks.radiantOlivineDust2) {
         this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
         return super.func_149731_a(world, x, y, z, src, dst);
      } else {
         return null;
      }
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      return null;
   }

   public boolean func_149662_c() {
      return false;
   }

   public boolean func_149686_d() {
      return false;
   }

   public int func_149645_b() {
      return RenderBlockRadiantOlivineSmear.RENDER_ID;
   }

   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      return 15728880;
   }

   public boolean func_149707_d(World world, int x, int y, int z, int side) {
      if (side > 1) {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         return world.isSideSolid(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir, true);
      } else {
         return side == 1 && this == ModBlocks.radiantOlivineDust2 && world.isSideSolid(x, y - 1, z, ForgeDirection.UP, true);
      }
   }

   public boolean func_149742_c(World world, int x, int y, int z) {
      return world.isSideSolid(x - 1, y, z, ForgeDirection.EAST, true)
         || world.isSideSolid(x + 1, y, z, ForgeDirection.WEST, true)
         || world.isSideSolid(x, y, z - 1, ForgeDirection.SOUTH, true)
         || world.isSideSolid(x, y, z + 1, ForgeDirection.NORTH, true)
         || this == ModBlocks.radiantOlivineDust2 && world.isSideSolid(x, y - 1, z, ForgeDirection.UP, true);
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      this.checkCanStayOrDropBlock(world, x, y, z, block);
   }

   protected void checkCanStayOrDropBlock(World world, int x, int y, int z, Block block) {
      if (this.dropBlockIfCantStay(world, x, y, z)) {
         int metadata = world.func_72805_g(x, y, z);
         int prevMeta = metadata;
         boolean flag = false;

         for (int i = this == ModBlocks.radiantOlivineDust2 ? 1 : 2; i < 6; i++) {
            ForgeDirection dir = ForgeDirection.getOrientation(i);
            if (!world.isSideSolid(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir, true)) {
               if (i == 1) {
                  flag = true;
               } else {
                  metadata &= 15 ^ 1 << i - 2;
               }
            }
         }

         if (flag || metadata != prevMeta) {
            this.dropAmount = this.countSides(prevMeta) - this.countSides(metadata) + (flag ? 1 : 0);
            this.func_149697_b(world, x, y, z, prevMeta, 0);
            if (flag) {
               if (metadata > 0) {
                  world.func_147465_d(x, y, z, ModBlocks.radiantOlivineDust, metadata, 3);
               } else {
                  world.func_147468_f(x, y, z);
               }
            } else if (metadata <= 0 && this != ModBlocks.radiantOlivineDust2) {
               world.func_147468_f(x, y, z);
            } else {
               world.func_72921_c(x, y, z, metadata, 3);
            }

            this.dropAmount = 1;
         }
      }
   }

   protected boolean dropBlockIfCantStay(World world, int x, int y, int z) {
      if (!this.func_149742_c(world, x, y, z)) {
         if (world.func_147439_a(x, y, z) == this) {
            int metadata = world.func_72805_g(x, y, z);
            this.dropAmount = this.countSides(metadata);
            this.func_149697_b(world, x, y, z, metadata, 0);
            world.func_147468_f(x, y, z);
            this.dropAmount = 1;
         }

         return false;
      } else {
         return true;
      }
   }

   protected int countSides(int metadata) {
      int i;
      for (i = 0; metadata > 0; i++) {
         metadata &= metadata - 1;
      }

      return this == ModBlocks.radiantOlivineDust2 ? i + 1 : i;
   }

   public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
      if (player instanceof EntityPlayerMP) {
         double d = ((EntityPlayerMP)player).field_71134_c.getBlockReachDistance();
         Vec3 src = Vectors.getPosition(player, 1.0F).func_72441_c(0.0, Vectors.getOffset(player), 0.0);
         Vec3 dst = Vectors.add(src, Vectors.multiply(player.func_70676_i(1.0F), d));
         MovingObjectPosition mop = player.field_70170_p.func_147447_a(src, dst, false, false, true);
         if (mop != null && mop.field_72313_a == MovingObjectType.BLOCK && mop.field_72311_b == x && mop.field_72312_c == y && mop.field_72309_d == z) {
            int metadata = world.func_72805_g(x, y, z);
            if (mop.subHit == -1 && this == ModBlocks.radiantOlivineDust2) {
               return metadata > 0
                  ? world.func_147465_d(x, y, z, ModBlocks.radiantOlivineDust, metadata, 3)
                  : super.removedByPlayer(world, player, x, y, z, willHarvest);
            }

            metadata &= 15 ^ 1 << mop.subHit;
            if (metadata > 0 || this == ModBlocks.radiantOlivineDust2) {
               return world.func_72921_c(x, y, z, metadata, 3);
            }
         }
      }

      return super.removedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.dropAmount;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return ModItems.radiantOlivineDust;
   }

   @SideOnly(Side.CLIENT)
   public Item func_149694_d(World world, int x, int y, int z) {
      return ModItems.radiantOlivineDust;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a("fiskheroes:radiant_olivine_smear");
   }
}
