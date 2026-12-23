package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockDensityAnomaly;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDensityAnomaly extends BlockContainer {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockDensityAnomaly() {
      super(Material.field_151576_e);
   }

   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      return renderPass == 0 ? 15728880 : super.func_149677_c(world, x, y, z);
   }

   public boolean func_149686_d() {
      return false;
   }

   public boolean func_149662_c() {
      return false;
   }

   public int func_149645_b() {
      return RenderBlockDensityAnomaly.RENDER_ID;
   }

   public int func_149741_i(int metadata) {
      return -1;
   }

   public int func_149720_d(IBlockAccess world, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      if (world.func_147438_o(x, y, z) instanceof TileEntityDensityAnomaly) {
         TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.func_147438_o(x, y, z);
         BlockDensityAnomaly.CoreType type = tile.getType();
         if (type == BlockDensityAnomaly.CoreType.WHITE) {
            if (renderPass == 0) {
               return 0;
            }

            return SHRenderHelper.getHex(SHRenderHelper.fade(-1, 0, tile.gravity / 2.0F));
         }

         if (type == BlockDensityAnomaly.CoreType.BLACK) {
            return 0;
         }

         if (renderPass == 0 && type == BlockDensityAnomaly.CoreType.NEGATIVE) {
            return SHRenderHelper.getHex(SHRenderHelper.fade(0, -1, -tile.gravity * 2.0F));
         }
      }

      return -1;
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      return BlockDensityAnomaly.CoreType.get(world.func_72805_g(x, y, z)).isCollidable ? super.func_149668_a(world, x, y, z) : null;
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(world.func_72805_g(x, y, z));
      if (world.func_147438_o(x, y, z) instanceof TileEntityDensityAnomaly) {
         TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.func_147438_o(x, y, z);
         ItemStack heldItem = player.func_70694_bm();
         if (player.func_82247_a(x, y, z, side, heldItem) && tile.draining == tile.prevDraining && !world.field_72995_K) {
            ItemStack stack = tile.func_70301_a(side);
            if (heldItem == null && stack != null || heldItem != null && tile.func_102007_a(side, heldItem, side)) {
               player.func_70062_b(0, stack);
               tile.func_70299_a(side, heldItem);
               if (heldItem != null) {
                  tile.lastInteraction = player.func_70005_c_();
               }

               tile.markBlockForUpdate();
               if (!world.field_72995_K) {
                  world.func_72956_a(player, (heldItem == null ? SHSounds.ITEM_BATTERY_DETACH : SHSounds.ITEM_BATTERY_ATTACH).toString(), 1.0F, 1.0F);
               }

               return true;
            }
         }
      }

      return false;
   }

   public void func_149670_a(World world, int x, int y, int z, Entity entity) {
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(world.func_72805_g(x, y, z));
      if (type == BlockDensityAnomaly.CoreType.BLACK) {
         if (entity instanceof EntityLivingBase) {
            ((EntityLivingBase)entity).func_70097_a(ModDamageSources.BLACK_HOLE, Float.MAX_VALUE);
         } else {
            entity.func_70106_y();
         }
      } else if (type == BlockDensityAnomaly.CoreType.POSITIVE && entity instanceof EntityPlayerMP) {
         if (entity.field_71093_bK != ModDimensions.QUANTUM_REALM_ID) {
            world.func_147468_f(x, y, z);
         }

         SHHelper.setInQuantumRealm((EntityPlayer)entity);
      }
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.func_147453_f(x, y, z, block);
      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityDensityAnomaly();
   }

   public IIcon func_149691_a(int side, int metadata) {
      return renderPass == 1 ? this.field_149761_L : this.icons[metadata == 0 ? 0 : 1];
   }

   public void func_149651_a(IIconRegister iconRegister) {
      super.func_149651_a(iconRegister);
      this.icons = new IIcon[2];
      this.icons[0] = iconRegister.func_94245_a(this.func_149641_N() + "_positive");
      this.icons[1] = iconRegister.func_94245_a(this.func_149641_N() + "_negative");
   }

   public enum CoreType {
      POSITIVE(false),
      NEGATIVE(true),
      BLACK(false),
      WHITE(true);

      public final boolean isCollidable;

      CoreType(boolean collidable) {
         this.isCollidable = collidable;
      }

      public static BlockDensityAnomaly.CoreType get(int metadata) {
         return metadata >= 0 && metadata < values().length ? values()[metadata] : POSITIVE;
      }
   }
}
