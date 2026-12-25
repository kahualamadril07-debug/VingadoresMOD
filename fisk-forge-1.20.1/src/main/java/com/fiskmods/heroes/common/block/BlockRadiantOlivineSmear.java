package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockRadiantOlivineSmear;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class BlockRadiantOlivineSmear extends Block {
   private int dropAmount = 1;

   public BlockRadiantOlivineSmear() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.circuits));
      this.setLightLevel(0.75F);
   }

   public MovingObjectPosition clip(Level world, int x, int y, int z, Vec3 src, Vec3 dst) {
      int metadata = world.getBlockMetadata(x, y, z);
      float f = 0.0625F;

      for (int i = 0; i < 4; i++) {
         if ((metadata & 1 << i) != 0) {
            if (i == 0) {
               this.setBlockBounds(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
            } else if (i == 1) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
            } else if (i == 2) {
               this.setBlockBounds(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else if (i == 3) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
            }

            MovingObjectPosition mop = super.clip(world, x, y, z, src, dst);
            if (mop != null) {
               mop.subHit = i;
               return mop;
            }
         }
      }

      if (this == ModBlocks.radiantOlivineDust2) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
         return super.clip(world, x, y, z, src, dst);
      } else {
         return null;
      }
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      return null;
   }

   public boolean canOcclude() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderShape() {
      return RenderBlockRadiantOlivineSmear.RENDER_ID;
   }

   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      return 15728880;
   }

   public boolean canPlaceBlockOnSide(Level world, int x, int y, int z, int side) {
      if (side > 1) {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         return world.isSideSolid(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir, true);
      } else {
         return side == 1 && this == ModBlocks.radiantOlivineDust2 && world.isSideSolid(x, y - 1, z, ForgeDirection.UP, true);
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return world.isSideSolid(x - 1, y, z, ForgeDirection.EAST, true)
         || world.isSideSolid(x + 1, y, z, ForgeDirection.WEST, true)
         || world.isSideSolid(x, y, z - 1, ForgeDirection.SOUTH, true)
         || world.isSideSolid(x, y, z + 1, ForgeDirection.NORTH, true)
         || this == ModBlocks.radiantOlivineDust2 && world.isSideSolid(x, y - 1, z, ForgeDirection.UP, true);
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
      this.checkCanStayOrDropBlock(world, x, y, z, block);
   }

   protected void checkCanStayOrDropBlock(Level world, int x, int y, int z, Block block) {
      if (this.dropBlockIfCantStay(world, x, y, z)) {
         int metadata = world.getBlockMetadata(x, y, z);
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
            this.destroy(world, x, y, z, prevMeta, 0);
            if (flag) {
               if (metadata > 0) {
                  world.setBlock(x, y, z, ModBlocks.radiantOlivineDust, metadata, 3);
               } else {
                  world.removeBlock(x, y, z);
               }
            } else if (metadata <= 0 && this != ModBlocks.radiantOlivineDust2) {
               world.removeBlock(x, y, z);
            } else {
               world.setBlockMetadataWithNotify(x, y, z, metadata, 3);
            }

            this.dropAmount = 1;
         }
      }
   }

   protected boolean dropBlockIfCantStay(Level world, int x, int y, int z) {
      if (!this.canPlaceBlockAt(world, x, y, z)) {
         if (world.getBlockState(x, y, z) == this) {
            int metadata = world.getBlockMetadata(x, y, z);
            this.dropAmount = this.countSides(metadata);
            this.destroy(world, x, y, z, metadata, 0);
            world.removeBlock(x, y, z);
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

   public boolean onDestroyedByPlayer(Level world, Player player, int x, int y, int z, boolean willHarvest) {
      if (player instanceof ServerPlayer) {
         double d = ((ServerPlayer)player).theItemInWorldManager.getBlockReachDistance();
         Vec3 src = Vectors.getPosition(player, 1.0F).addVector(0.0, Vectors.getOffset(player), 0.0);
         Vec3 dst = Vectors.add(src, Vectors.multiply(player.getViewVector(1.0F), d));
         MovingObjectPosition mop = player.level.rayTraceBlocks(src, dst, false, false, true);
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.blockX == x && mop.blockY == y && mop.blockZ == z) {
            int metadata = world.getBlockMetadata(x, y, z);
            if (mop.subHit == -1 && this == ModBlocks.radiantOlivineDust2) {
               return metadata > 0
                  ? world.setBlock(x, y, z, ModBlocks.radiantOlivineDust, metadata, 3)
                  : super.onDestroyedByPlayer(world, player, x, y, z, willHarvest);
            }

            metadata &= 15 ^ 1 << mop.subHit;
            if (metadata > 0 || this == ModBlocks.radiantOlivineDust2) {
               return world.setBlockMetadataWithNotify(x, y, z, metadata, 3);
            }
         }
      }

      return super.onDestroyedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return this.dropAmount;
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return ModItems.radiantOlivineDust;
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return ModItems.radiantOlivineDust;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("fiskheroes:radiant_olivine_smear");
   }
}
