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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockContainer;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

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

   public int getLightValue(BlockGetter world, int x, int y, int z) {
      if (renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)) {
         return renderingBlock.block.getLightValue();
      }

      Map<List<AABB>, BlockStack> map = getExtraBounds(world, x, y, z);
      int light = 0;

      for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            light = Math.max(light, e.getValue().block.getLightValue());
         }
      }

      return light;
   }

   public int getMixedBrightnessForBlock(BlockGetter world, int x, int y, int z) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.getMixedBrightnessForBlock(world, x, y, z)
         : super.getMixedBrightnessForBlock(world, x, y, z);
   }

   public int getBlockColor() {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand) ? renderingBlock.block.getBlockColor() : super.getBlockColor();
   }

   public int getRenderColor(int metadata) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.getRenderColor(renderingBlock.metadata)
         : super.getRenderColor(metadata);
   }

   public int colorMultiplier(BlockGetter world, int x, int y, int z) {
      return renderingBlock != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.colorMultiplier(world, x, y, z)
         : super.colorMultiplier(world, x, y, z);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return RenderBlockDisplayStand.RENDER_ID;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderBlockPass() {
      return this.topHalf ? 1 : 0;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public AABB getSelectedBoundingBoxFromPool(Level world, int x, int y, int z) {
      this.setBounds(world.getBlockMetadata(x, y, z));
      return super.getSelectedBoundingBoxFromPool(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      this.setBounds(world.getBlockMetadata(x, y, z));
   }

   public void setBounds(int metadata) {
      float f = 0.0625F;
      if (metadata < 8) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public void addCollisionBoxesToList(Level world, int x, int y, int z, AABB aabb, List list, Entity entity) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      int metadata = world.getBlockMetadata(x, y, z);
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

      Map<List<AABB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
         BlockStack stack = e.getValue();
         if (stack != null && stack.block.getMaterial() != Material.air && stack.block.getCollisionBoundingBoxFromPool(world, x, y, z) != null) {
            for (AABB aabb1 : e.getKey()) {
               float f2 = 0.001F;
               aabb1 = aabb1.contract(f2, f2, f2);
               this.addBox(
                  aabb1.minX,
                  aabb1.minY,
                  aabb1.minZ,
                  aabb1.maxX,
                  aabb1.maxY,
                  aabb1.maxZ,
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

   public void addBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int x, int y, int z, AABB aabb, List list) {
      AABB aabb1 = AABB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ).offset(x, y, z);
      if (aabb1.intersectsWith(aabb)) {
         list.add(aabb1);
      }
   }

   public static TileEntityDisplayStand getTile(BlockGetter world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      BlockEntity tile = world.getTileEntity(x, y - (metadata < 8 ? 0 : 1), z);
      return tile instanceof TileEntityDisplayStand ? (TileEntityDisplayStand)tile : null;
   }

   public static Map<List<AABB>, BlockStack> getExtraBounds(BlockGetter world, int x, int y, int z) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      return tile != null ? tile.getCasing().getBounds(world.getBlockMetadata(x, y, z)) : new HashMap<>();
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (SHTileHelper.getTileBase(world.getTileEntity(x, y, z)) instanceof TileEntityDisplayStand) {
         TileEntityDisplayStand tile = SHTileHelper.getTileBase(world.getTileEntity(x, y, z));
         ItemStack heldItem = player.getHeldItem();
         x = tile.xCoord;
         y = tile.yCoord;
         z = tile.zCoord;
         if (!player.canPlayerEdit(x, y, z, side, heldItem)) {
            return false;
         }

         if (heldItem != null && heldItem.getItem() == ModItems.displayCase) {
            if (!world.isRemote) {
               ItemStack displayCase = tile.getStackInSlot(5);
               if (ItemStack.areItemStackTagsEqual(heldItem, displayCase)) {
                  tile.setInventorySlotContents(5, null);
                  if (!player.capabilities.isCreativeMode && !player.inventory.addItemStackToInventory(displayCase)) {
                     player.dropPlayerItemWithRandomChoice(displayCase, false);
                  }
               } else {
                  ItemStack stack = heldItem.copy();
                  stack.stackSize = 1;
                  tile.setInventorySlotContents(5, stack);
                  if (!player.capabilities.isCreativeMode) {
                     if (--heldItem.stackSize <= 0) {
                        player.setCurrentItemOrArmor(0, displayCase);
                     } else if (!player.inventory.addItemStackToInventory(displayCase)) {
                        player.dropPlayerItemWithRandomChoice(displayCase, false);
                     }
                  }
               }

               this.onNeighborBlockChange(world, x, y, z, this);
               tile.markDirty();
            }
         } else if (this.isDyable() && heldItem != null && heldItem.getItem() == Items.dye) {
            if (!world.isRemote && (tile.setColor(15 - heldItem.getMetadata()) || tile.getUsername() != null)) {
               tile.setUsername((GameProfile)null);
               tile.markDirty();
               if (!player.capabilities.isCreativeMode && --heldItem.stackSize <= 0) {
                  player.setCurrentItemOrArmor(0, null);
               }
            }
         } else if (heldItem != null && heldItem.getItem() == Items.name_tag && heldItem.hasDisplayName()) {
            if (!world.isRemote && tile.setUsername(heldItem.getDisplayName()) && !player.capabilities.isCreativeMode && --heldItem.stackSize <= 0) {
               player.setCurrentItemOrArmor(0, null);
            }
         } else if (!player.isSneaking()) {
            player.openGui("fiskheroes", 2, world, x, y, z);
         } else {
            tile.swapArmor(player);
         }
      }

      return true;
   }

   public void onBlockClicked(Level world, int x, int y, int z, Player player) {
      super.onBlockClicked(world, x, y, z, player);
      if (!world.isRemote && player.isSneaking() && SHTileHelper.getTileBase(world.getTileEntity(x, y, z)) instanceof TileEntityDisplayStand) {
         TileEntityDisplayStand tile = SHTileHelper.getTileBase(world.getTileEntity(x, y, z));
         x = tile.xCoord;
         y = tile.yCoord;
         z = tile.zCoord;
         if (player.canPlayerEdit(x, y, z, 0, player.getHeldItem())) {
            if (!tile.isOwner(player)) {
               player.addChatMessage(
                  new ChatComponentTranslation("message.displayStand.notOwner", new Object[0])
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
               );
               return;
            }

            tile.swapItem(player, 4, 6);
         }
      }
   }

   public void breakBlock(Level world, int x, int y, int z, Block block, int metadata) {
      if (!migrating) {
         FiskServerUtils.dropItems(world, x, y, z);
         world.updateNeighborsAboutBlockChange(x, y, z, block);
      }

      super.breakBlock(world, x, y, z, block, metadata);
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      if (!migrating) {
         int metadata = world.getBlockMetadata(x, y, z);
         if ((metadata & 8) == 8) {
            if (world.getBlock(x, y - 1, z) != this.getBaseHalf()) {
               world.setBlockToAir(x, y, z);
               this.breakBlock(world, x, y, z, this, metadata);
            }
         } else if (!(world.getBlock(x, y + 1, z) instanceof BlockDisplayStand)) {
            world.setBlockToAir(x, y, z);
            this.breakBlock(world, x, y, z, this, metadata);
         }

         this.onReceiveUpdate(world, x, y, z);
      }
   }

   public void onBlockAdded(Level world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      this.onReceiveUpdate(world, x, y, z);
   }

   public void onReceiveUpdate(Level world, int x, int y, int z) {
      BlockEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityDisplayStand && SHTileHelper.getTileBase(tile) == tile) {
         ((TileEntityDisplayStand)tile).updateRedstonePower();
      }
   }

   public static void migrate(Level world, int x, int y, int z, Block newBlock) {
      int metadata = world.getBlockMetadata(x, y, z);
      BlockEntity tile = world.getTileEntity(x, y, z);
      migrating = true;
      FiskHeroes.LOGGER.info("Migrating pre-1.1 Display Stand at {}", new Object[]{new DimensionalCoords(tile)});
      world.setBlock(x, y, z, newBlock);
      migrating = false;
      world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
      if (tile != null) {
         tile.validate();
         world.setTileEntity(x, y, z, tile);
         tile.updateContainingBlockInfo();
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return y < world.getHeight() - 1 && super.canPlaceBlockAt(world, x, y, z) && super.canPlaceBlockAt(world, x, y + 1, z);
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int rotation = Mth.floor_double(entity.rotationYaw * 8.0F / 360.0F + 4.5) & 7;
      migrating = true;
      this.placeAt(world, x, y, z, this.getBaseHalf(), entity, stack, rotation);
      this.placeAt(world, x, y + 1, z, this.getTopHalf(), entity, stack, rotation | 8);
      migrating = false;
   }

   private void placeAt(Level world, int x, int y, int z, Block block, LivingEntity entity, ItemStack stack, int metadata) {
      if (world.setBlock(x, y, z, block, metadata, 2)) {
         TileEntityDisplayStand tile = getTile(world, x, y, z);
         if (tile != null) {
            tile.setColor(stack.getMetadata());
            GameProfile profile = null;
            if (stack.hasTagCompound()) {
               CompoundTag nbt = stack.getTagCompound();
               if (nbt.hasKey("Username", 10)) {
                  profile = NBTUtil.readGameProfileFromNBT(nbt.getCompoundTag("Username"));
               } else if (nbt.hasKey("Username", 8) && nbt.getString("Username").length() > 0) {
                  profile = new GameProfile(null, nbt.getString("Username"));
               }
            }

            tile.setUsername(profile);
            tile.setOwner(entity);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(this.getBaseHalf());
   }

   public int getDamageValue(Level world, int x, int y, int z) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      return tile != null ? tile.getColor() : 0;
   }

   public void writeToItemStack(TileEntityDisplayStand tile, ItemStack stack) {
      stack.setMetadata(tile.getColor());
      if (tile.hasUsername()) {
         if (!stack.hasTagCompound()) {
            stack.setTagCompound(new CompoundTag());
         }

         CompoundTag compound = new CompoundTag();
         NBTUtil.writeGameProfileToNBT(compound, tile.getUsername());
         stack.getTagCompound().setTag("Username", compound);
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, Level world, int x, int y, int z, Player player) {
      if (player.capabilities.isCreativeMode && player.isSneaking()) {
         return null;
      }

      ItemStack stack = super.getPickBlock(target, world, x, y, z, player);
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      if (tile != null) {
         this.writeToItemStack(tile, stack);
      }

      return stack;
   }

   public boolean removedByPlayer(Level world, Player player, int x, int y, int z, boolean willHarvest) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (!world.isRemote && (player == null || !player.capabilities.isCreativeMode)) {
         ItemStack stack = new ItemStack(this.getBaseHalf(), 1, this.damageDropped(metadata));
         TileEntityDisplayStand tile = getTile(world, x, y, z);
         if (tile != null) {
            this.writeToItemStack(tile, stack);
         }

         float f = 0.7F;
         double d0 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = world.rand.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(world, x + d0, y + d1, z + d2, stack);
         entityitem.delayBeforeCanPickup = 10;
         world.spawnEntityInWorld(entityitem);
      }

      return super.removedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int quantityDropped(Random random) {
      return 0;
   }

   public void onEntityCollidedWithBlock(Level world, int x, int y, int z, Entity entity) {
      Map<List<AABB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            BlockStack stack = e.getValue();
            AABB aabb1 = entity.boundingBox.addCoord(-x, -y, -z);

            for (AABB aabb : e.getKey()) {
               if (aabb.intersectsWith(aabb1) && !(stack.block instanceof BlockDisplayStand)) {
                  stack.block.onEntityCollidedWithBlock(world, x, y, z, entity);
                  break;
               }
            }
         }
      }

      super.onEntityCollidedWithBlock(world, x, y, z, entity);
   }

   public void onEntityWalking(Level world, int x, int y, int z, Entity entity) {
      Map<List<AABB>, BlockStack> map = getExtraBounds(world, x, y, z);

      for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
         if (e.getValue() != null) {
            BlockStack stack = e.getValue();
            AABB aabb1 = entity.boundingBox.addCoord(-x, -y, -z);
            aabb1.maxY = aabb1.minY;
            aabb1 = aabb1.expand(0.0, 0.001F, 0.0);

            for (AABB aabb : e.getKey()) {
               if (aabb.intersectsWith(aabb1) && !(stack.block instanceof BlockDisplayStand)) {
                  stack.block.onEntityWalking(world, x, y, z, entity);
                  break;
               }
            }
         }
      }

      super.onEntityWalking(world, x, y, z, entity);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(BlockGetter world, int x, int y, int z, int side) {
      TileEntityDisplayStand tile = getTile(world, x, y, z);
      if (tile != null) {
         ItemDisplayCase.DisplayCase casing = tile.getCasing();
         if (side != 0 && side != 1) {
            if (tile.getStackInSlot(5) != null) {
               int metadata = world.getBlockMetadata(x, y, z);
               int rotation = metadata % 8;
               int[] sides = new int[]{3, 4, 2, 5};
               boolean front = side == sides[(rotation / 2 + 0) % 4] || rotation % 2 == 1 && side == sides[(rotation / 2 + 1) % 4];
               BlockStack stack = front ? casing.front : casing.walls;
               stack = stack == null ? casing.walls : stack;
               if (stack != null) {
                  return stack.block.getIcon(side, stack.metadata);
               }
            }
         } else {
            BlockStack stack = side == 0 ? casing.bottom : casing.top;
            if (stack != null) {
               return stack.block.getIcon(side, stack.metadata);
            }
         }
      }

      return side == 0 ? Blocks.stone_slab.getIcon(side, 0) : Blocks.wool.getIcon(side, 0);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return Blocks.stone_slab.getIcon(side, 0);
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityDisplayStand();
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }

   public static boolean isTop(int metadata) {
      return (metadata & 8) == 8;
   }

   public static int getRotation(int metadata) {
      return metadata & 7;
   }
}
