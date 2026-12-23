package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.block.RenderBlockDisplayStand;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockDisplayStand extends BlockContainer {
   private final boolean topHalf;
   public static BlockStack renderingBlock;
   private static boolean migrating;

   public BlockDisplayStand(Material material, boolean top) {
      super(material);
      this.topHalf = top;
   }

   public abstract Block getBaseHalf();

   public abstract Block getTopHalf();

   public abstract boolean isDyable();

   public int getLightValue(IBlockAccess world, int x, int y, int z) {
      if (renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)) {
         return renderingBlock.block.func_149750_m();
      }

      Map<List<AxisAlignedBB>, BlockStack> map = getExtraBounds(world, x, y, z);
      int light = 0;

      for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            light = Math.max(light, e.getValue().block.func_149750_m());
         }
      }

      return light;
   }

   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.func_149677_c(world, x, y, z)
         : super.func_149677_c(world, x, y, z);
   }

   public int func_149635_D() {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand) ? renderingBlock.block.func_149635_D() : super.func_149635_D();
   }

   public int func_149741_i(int metadata) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.func_149741_i(renderingBlock.metadata)
         : super.func_149741_i(metadata);
   }

   public int func_149720_d(IBlockAccess world, int x, int y, int z) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.func_149720_d(world, x, y, z)
         : super.func_149720_d(world, x, y, z);
   }

   public boolean func_149686_d() {
      return false;
   }

   public int func_149645_b() {
      return RenderBlockDisplayStand.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public int func_149701_w() {
      return this.topHalf ? 1 : 0;
   }

   public boolean func_149662_c() {
      return false;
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
      float f = 0.0625F;
      if (metadata < 8) {
         this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
      } else {
         this.func_149676_a(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void func_149683_g() {
      this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public void func_149743_a(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      int metadata = world.func_72805_g(x, y, z);
      float f = 0.0625F;
      float f1 = 0.0F;
      if (tile != null && !tile.getCasing().hasBaseplate()) {
         f1 = f;
      }

      if (metadata == 0 || metadata == 4) {
         this.addBox(f * 4.0F, 0.0, f * 6.0F, 1.0F - f * 4.0F, f * 12.0F - f1, 1.0F - f * 6.0F, x, y, z, aabb, list);
         this.addBox(f * 0.5F, f * 12.0F - f1, f * 6.0F, 1.0F - f * 0.5F, f * 23.625F - f1, 1.0F - f * 6.0F, x, y, z, aabb, list);
         this.addBox(f * 4.0F, f * 23.625F - f1, f * 4.0F, 1.0F - f * 4.0F, f * 31.125F - f1, 1.0F - f * 4.0F, x, y, z, aabb, list);
      } else if (metadata == 2 || metadata == 6) {
         this.addBox(f * 6.0F, 0.0, f * 4.0F, 1.0F - f * 6.0F, f * 12.0F - f1, 1.0F - f * 4.0F, x, y, z, aabb, list);
         this.addBox(f * 6.0F, f * 12.0F - f1, f * 0.5F, 1.0F - f * 6.0F, f * 23.625F - f1, 1.0F - f * 0.5F, x, y, z, aabb, list);
         this.addBox(f * 4.0F, f * 23.625F - f1, f * 4.0F, 1.0F - f * 4.0F, f * 31.125F - f1, 1.0F - f * 4.0F, x, y, z, aabb, list);
      } else if (metadata < 8) {
         this.addBox(f * 4.0F, f, f * 4.0F - f1, 1.0F - f * 4.0F, f * 31.125F - f1, 1.0F - f * 4.0F, x, y, z, aabb, list);
      }

      Map<List<AxisAlignedBB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
         BlockStack stack = e.getValue();
         if (stack != null && stack.block.func_149688_o() != Material.field_151579_a && stack.block.func_149668_a(world, x, y, z) != null) {
            for (AxisAlignedBB aabb1 : e.getKey()) {
               float f2 = 0.001F;
               aabb1 = aabb1.func_72331_e(f2, f2, f2);
               this.addBox(
                  aabb1.field_72340_a,
                  aabb1.field_72338_b,
                  aabb1.field_72339_c,
                  aabb1.field_72336_d,
                  aabb1.field_72337_e,
                  aabb1.field_72334_f,
                  x,
                  y,
                  z,
                  aabb,
                  list
               );
            }
         }
      }
   }

   public void addBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int x, int y, int z, AxisAlignedBB aabb, List list) {
      AxisAlignedBB aabb1 = AxisAlignedBB.func_72330_a(minX, minY, minZ, maxX, maxY, maxZ).func_72317_d(x, y, z);
      if (aabb1.func_72326_a(aabb)) {
         list.add(aabb1);
      }
   }

   public static TileEntityDisplayStand getTile(IBlockAccess world, int x, int y, int z) {
      int metadata = world.func_72805_g(x, y, z);
      TileEntity tile = world.func_147438_o(x, y - (metadata < 8 ? 0 : 1), z);
      return tile instanceof TileEntityDisplayStand ? (TileEntityDisplayStand)tile : null;
   }

   public static Map<List<AxisAlignedBB>, BlockStack> getExtraBounds(IBlockAccess world, int x, int y, int z) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      return tile != null ? tile.getCasing().getBounds(world.func_72805_g(x, y, z)) : new HashMap<>();
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (SHTileHelper.getTileBase(world.func_147438_o(x, y, z)) instanceof TileEntityDisplayStand) {
         TileEntityDisplayStand tile = SHTileHelper.getTileBase(world.func_147438_o(x, y, z));
         ItemStack heldItem = player.func_70694_bm();
         x = tile.field_145851_c;
         y = tile.field_145848_d;
         z = tile.field_145849_e;
         if (!player.func_82247_a(x, y, z, side, heldItem)) {
            return false;
         }

         if (heldItem != null && heldItem.func_77973_b() == ModItems.displayCase) {
            if (!world.field_72995_K) {
               ItemStack displayCase = tile.func_70301_a(5);
               if (ItemStack.func_77970_a(heldItem, displayCase)) {
                  tile.func_70299_a(5, null);
                  if (!player.field_71075_bZ.field_75098_d && !player.field_71071_by.func_70441_a(displayCase)) {
                     player.func_71019_a(displayCase, false);
                  }
               } else {
                  ItemStack stack = heldItem.func_77946_l();
                  stack.field_77994_a = 1;
                  tile.func_70299_a(5, stack);
                  if (!player.field_71075_bZ.field_75098_d) {
                     if (--heldItem.field_77994_a <= 0) {
                        player.func_70062_b(0, displayCase);
                     } else if (!player.field_71071_by.func_70441_a(displayCase)) {
                        player.func_71019_a(displayCase, false);
                     }
                  }
               }

               this.func_149695_a(world, x, y, z, this);
               tile.func_70296_d();
            }
         } else if (this.isDyable() && heldItem != null && heldItem.func_77973_b() == Items.field_151100_aR) {
            if (!world.field_72995_K && (tile.setColor(15 - heldItem.func_77960_j()) || tile.getUsername() != null)) {
               tile.setUsername((GameProfile)null);
               tile.func_70296_d();
               if (!player.field_71075_bZ.field_75098_d && --heldItem.field_77994_a <= 0) {
                  player.func_70062_b(0, null);
               }
            }
         } else if (heldItem != null && heldItem.func_77973_b() == Items.field_151057_cb && heldItem.func_82837_s()) {
            if (!world.field_72995_K && tile.setUsername(heldItem.func_82833_r()) && !player.field_71075_bZ.field_75098_d && --heldItem.field_77994_a <= 0) {
               player.func_70062_b(0, null);
            }
         } else if (!player.func_70093_af()) {
            player.openGui("fiskheroes", 2, world, x, y, z);
         } else {
            tile.swapArmor(player);
         }
      }

      return true;
   }

   public void func_149699_a(World world, int x, int y, int z, EntityPlayer player) {
      super.func_149699_a(world, x, y, z, player);
      if (!world.field_72995_K && player.func_70093_af() && SHTileHelper.getTileBase(world.func_147438_o(x, y, z)) instanceof TileEntityDisplayStand) {
         TileEntityDisplayStand tile = SHTileHelper.getTileBase(world.func_147438_o(x, y, z));
         x = tile.field_145851_c;
         y = tile.field_145848_d;
         z = tile.field_145849_e;
         if (player.func_82247_a(x, y, z, 0, player.func_70694_bm())) {
            if (!tile.isOwner(player)) {
               player.func_145747_a(
                  new ChatComponentTranslation("message.displayStand.notOwner", new Object[0])
                     .func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.RED))
               );
               return;
            }

            tile.swapItem(player, 4, 6);
         }
      }
   }

   public void func_149749_a(World world, int x, int y, int z, Block block, int metadata) {
      if (!migrating) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.func_147453_f(x, y, z, block);
      }

      super.func_149749_a(world, x, y, z, block, metadata);
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      if (!migrating) {
         int metadata = world.func_72805_g(x, y, z);
         if ((metadata & 8) == 8) {
            if (world.func_147439_a(x, y - 1, z) != this.getBaseHalf()) {
               world.func_147468_f(x, y, z);
               this.func_149749_a(world, x, y, z, this, metadata);
            }
         } else if (!(world.func_147439_a(x, y + 1, z) instanceof BlockDisplayStand)) {
            world.func_147468_f(x, y, z);
            this.func_149749_a(world, x, y, z, this, metadata);
         }

         this.onReceiveUpdate(world, x, y, z);
      }
   }

   public void func_149726_b(World world, int x, int y, int z) {
      super.func_149726_b(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(World world, int x, int y, int z) {
      TileEntity tile = world.func_147438_o(x, y, z);
      if (tile instanceof TileEntityDisplayStand && SHTileHelper.getTileBase(tile) == tile) {
         ((TileEntityDisplayStand)tile).updateRedstonePower();
      }
   }

   public static void migrate(World world, int x, int y, int z, Block newBlock) {
      int metadata = world.func_72805_g(x, y, z);
      TileEntity tile = world.func_147438_o(x, y, z);
      migrating = true;
      FiskHeroes.LOGGER.info("Migrating pre-1.1 Display Stand at {}", new Object[]{new DimensionalCoords(tile)});
      world.func_147449_b(x, y, z, newBlock);
      migrating = false;
      world.func_72921_c(x, y, z, metadata, 2);
      if (tile != null) {
         tile.func_145829_t();
         world.func_147455_a(x, y, z, tile);
         tile.func_145836_u();
      }
   }

   public boolean func_149742_c(World world, int x, int y, int z) {
      return y < world.func_72800_K() - 1 && super.func_149742_c(world, x, y, z) && super.func_149742_c(world, x, y + 1, z);
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      int rotation = MathHelper.func_76128_c(entity.field_70177_z * 8.0F / 360.0F + 4.5) & 7;
      migrating = true;
      this.placeAt(world, x, y, z, this.getBaseHalf(), entity, stack, rotation);
      this.placeAt(world, x, y + 1, z, this.getTopHalf(), entity, stack, rotation | 8);
      migrating = false;
   }

   private void placeAt(World world, int x, int y, int z, Block block, EntityLivingBase entity, ItemStack stack, int metadata) {
      if (world.func_147465_d(x, y, z, block, metadata, 2)) {
         TileEntityDisplayStand tile = getTile(world, x, y, z);
         if (tile != null) {
            tile.setColor(stack.func_77960_j());
            GameProfile profile = null;
            if (stack.func_77942_o()) {
               NBTTagCompound nbt = stack.func_77978_p();
               if (nbt.func_150297_b("Username", 10)) {
                  profile = NBTUtil.func_152459_a(nbt.func_74775_l("Username"));
               } else if (nbt.func_150297_b("Username", 8) && nbt.func_74779_i("Username").length() > 0) {
                  profile = new GameProfile(null, nbt.func_74779_i("Username"));
               }
            }

            tile.setUsername(profile);
            tile.setOwner(entity);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(this.getBaseHalf());
   }

   public int func_149643_k(World world, int x, int y, int z) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      return tile != null ? tile.getColor() : 0;
   }

   public void writeToItemStack(TileEntityDisplayStand tile, ItemStack stack) {
      stack.func_77964_b(tile.getColor());
      if (tile.hasUsername()) {
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         NBTTagCompound compound = new NBTTagCompound();
         NBTUtil.func_152460_a(compound, tile.getUsername());
         stack.func_77978_p().func_74782_a("Username", compound);
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      if (player.field_71075_bZ.field_75098_d && player.func_70093_af()) {
         return null;
      }

      ItemStack stack = super.getPickBlock(target, world, x, y, z, player);
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      if (tile != null) {
         this.writeToItemStack(tile, stack);
      }

      return stack;
   }

   public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
      int metadata = world.func_72805_g(x, y, z);
      if (!world.field_72995_K && (player == null || !player.field_71075_bZ.field_75098_d)) {
         ItemStack stack = new ItemStack(this.getBaseHalf(), 1, this.func_149692_a(metadata));
         TileEntityDisplayStand tile = getTile(world, x, y, z);
         if (tile != null) {
            this.writeToItemStack(tile, stack);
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

   public void func_149670_a(World world, int x, int y, int z, Entity entity) {
      Map<List<AxisAlignedBB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            BlockStack stack = e.getValue();
            AxisAlignedBB aabb1 = entity.field_70121_D.func_72321_a(-x, -y, -z);

            for (AxisAlignedBB aabb : e.getKey()) {
               if (aabb.func_72326_a(aabb1) && !(stack.block instanceof BlockDisplayStand)) {
                  stack.block.func_149670_a(world, x, y, z, entity);
                  break;
               }
            }
         }
      }

      super.func_149670_a(world, x, y, z, entity);
   }

   public void func_149724_b(World world, int x, int y, int z, Entity entity) {
      Map<List<AxisAlignedBB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            BlockStack stack = e.getValue();
            AxisAlignedBB aabb1 = entity.field_70121_D.func_72321_a(-x, -y, -z);
            aabb1.field_72337_e = aabb1.field_72338_b;
            aabb1 = aabb1.func_72314_b(0.0, 0.001F, 0.0);

            for (AxisAlignedBB aabb : e.getKey()) {
               if (aabb.func_72326_a(aabb1) && !(stack.block instanceof BlockDisplayStand)) {
                  stack.block.func_149724_b(world, x, y, z, entity);
                  break;
               }
            }
         }
      }

      super.func_149724_b(world, x, y, z, entity);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149673_e(IBlockAccess world, int x, int y, int z, int side) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      if (tile != null) {
         ItemDisplayCase.DisplayCase casing = tile.getCasing();
         if (side != 0 && side != 1) {
            if (tile.func_70301_a(5) != null) {
               int metadata = world.func_72805_g(x, y, z);
               int rotation = metadata % 8;
               int[] sides = new int[]{3, 4, 2, 5};
               boolean front = side == sides[(rotation / 2 + 0) % 4] || rotation % 2 == 1 && side == sides[(rotation / 2 + 1) % 4];
               BlockStack stack = front ? casing.front : casing.walls;
               stack = stack == null ? casing.walls : stack;
               if (stack != null) {
                  return stack.block.func_149691_a(side, stack.metadata);
               }
            }
         } else {
            BlockStack stack = side == 0 ? casing.bottom : casing.top;
            if (stack != null) {
               return stack.block.func_149691_a(side, stack.metadata);
            }
         }
      }

      return side == 0 ? Blocks.field_150333_U.func_149691_a(side, 0) : Blocks.field_150325_L.func_149691_a(side, 0);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return Blocks.field_150333_U.func_149691_a(side, 0);
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityDisplayStand();
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
   }

   public static boolean isTop(int metadata) {
      return (metadata & 8) == 8;
   }

   public static int getRotation(int metadata) {
      return metadata & 7;
   }
}
