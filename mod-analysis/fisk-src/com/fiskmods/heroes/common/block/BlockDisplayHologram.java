package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.FiskServerUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDisplayHologram extends BlockContainer {
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;
   @SideOnly(Side.CLIENT)
   private IIcon iconPowered;

   public BlockDisplayHologram() {
      super(Material.field_151573_f);
      this.setHarvestLevel("pickaxe", 2);
      this.func_149711_c(3.0F);
      this.func_149752_b(5.0F);
      this.func_149672_a(Block.field_149777_j);
      this.func_149683_g();
   }

   public void func_149683_g() {
      float f = 0.125F;
      this.func_149676_a(f, 0.0F, f, 1.0F - f, 0.0625F, 1.0F - f);
   }

   public boolean func_149686_d() {
      return false;
   }

   public boolean func_149662_c() {
      return false;
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!player.func_82247_a(x, y, z, side, player.func_70694_bm())) {
         return false;
      }

      TileEntity tileentity;
      if ((tileentity = world.func_147438_o(x, y, z)) instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram tile = (TileEntityDisplayHologram)tileentity;
         if (!player.func_70093_af()) {
            player.openGui("fiskheroes", 12, world, x, y, z);
         } else {
            tile.swapArmor(player);
         }
      }

      return true;
   }

   public void func_149699_a(World world, int x, int y, int z, EntityPlayer player) {
      super.func_149699_a(world, x, y, z, player);
      TileEntity tileentity;
      if (!world.field_72995_K && player.func_70093_af() && (tileentity = world.func_147438_o(x, y, z)) instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram tile = (TileEntityDisplayHologram)tileentity;
         if (player.func_82247_a(x, y, z, 0, player.func_70694_bm())) {
            if (!tile.isOwner(player)) {
               player.func_145747_a(
                  new ChatComponentTranslation("message.displayStand.notOwner", new Object[0])
                     .func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.RED))
               );
               return;
            }

            tile.swapItem(player, 5, 4);
         }
      }
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      FiskServerUtils.dropItems(world, x, y, z);
      world.func_147453_f(x, y, z, block);
      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      this.onReceiveUpdate(world, x, y, z);
   }

   public void func_149726_b(World world, int x, int y, int z) {
      super.func_149726_b(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(World world, int x, int y, int z) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         hologram.updateMarkers |= 1;
         hologram.updateRedstonePower();
      }
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         hologram.setOwner(entity);
         if (entity.func_70093_af()) {
            hologram.setRotation(180.0F + entity.field_70177_z);
         } else {
            int rot = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
            hologram.setRotation(180 + rot * 90);
         }
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d && player.func_70093_af() ? null : super.getPickBlock(target, world, x, y, z, player);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityDisplayHologram();
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149673_e(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityDisplayHologram) {
         TileEntityDisplayHologram hologram = (TileEntityDisplayHologram)tile;
         return side == 0 ? this.iconBottom : (hologram.isRedstonePowered() ? this.iconPowered : this.field_149761_L);
      } else {
         return super.func_149673_e(world, x, y, z, side);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side == 0 ? this.iconBottom : this.field_149761_L;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      super.func_149651_a(iconRegister);
      this.iconBottom = iconRegister.func_94245_a(this.func_149641_N() + "_bottom");
      this.iconPowered = iconRegister.func_94245_a(this.func_149641_N() + "_powered");
   }
}
