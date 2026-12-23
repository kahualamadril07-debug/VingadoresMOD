package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class BlockCreetleJar extends Block implements EntityBlock {
   public BlockCreetleJar() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.glass));
      this.setBlockBoundsForItemRender();
   }

   public void setBlockBoundsForItemRender() {
      float f = 0.0625F;
      this.setBlockBounds(f * 2.0F, 0.0F, f * 2.0F, 1.0F - f * 2.0F, 1.0F - f * 2.0F, 1.0F - f * 2.0F);
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean canOcclude() {
      return false;
   }

   public int getRenderShape() {
      return -1;
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         TileEntityCreetleJar jar = (TileEntityCreetleJar)tile;
         ItemStack stack = player.getMainHandItem();
         if (stack != null && stack.getItem() == ModItems.creetleChip) {
            if (!world.isClientSide) {
               jar.feed();
               if (!player.getAbilities.instabuild) {
                  stack.animationsToGo = 5;
                  if (--stack.stackSize == 0) {
                     player.setItemSlot(0, null);
                  }
               }
            }

            EntityCreetle creetle = jar.getCreetle();
            if (creetle != null) {
               String s = "iconcrack_" + Item.getIdFromItem(stack.getItem());
               int num = 10;
               if (stack.getHasSubtypes()) {
                  s = s + "_" + stack.getDamageValue();
               }

               for (int i = 0; i < num; i++) {
                  Vec3 mot = Vec3.create((world.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                  mot.xRot(player.xRot * (float) Math.PI / 180.0F);
                  mot.yRot(-(player.yRot + 180.0F) * (float) Math.PI / 180.0F);
                  Vec3 pos = Vec3.create((world.random.nextFloat() - 0.5) * 0.3, -world.random.nextFloat() * 0.6 - 0.3, 0.6);
                  pos.xRot(player.xRot * (float) Math.PI / 180.0F);
                  pos.yRot(-(player.yRot + 180.0F) * (float) Math.PI / 180.0F);
                  pos = pos.addVector(creetle.getX(), creetle.getY() + creetle.getEyeHeight(), creetle.getZ());
                  world.spawnParticle(s, pos.x, pos.y, pos.z, mot.x, mot.y + 0.05, mot.z);
               }
            }

            if (world.random.nextFloat() < 0.3F) {
               world.playSound(player, "random.burp", 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
            }

            world.playSound(player, "random.eat", 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
            return true;
         }
      }

      return false;
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         TileEntityCreetleJar jar = (TileEntityCreetleJar)tile;
         jar.setFoodLevel(stack.getDamageValue());
         if (stack.hasCustomHoverName()) {
            jar.setCustomName(stack.getHoverName());
         }
      }
   }

   public void writeToItemStack(TileEntityCreetleJar tile, ItemStack stack) {
      stack.setMetadata(tile.getFoodLevel());
      if (tile.getCustomName() != null) {
         stack.setStackDisplayName(tile.getCustomName());
      }
   }

   public ItemStack getPickBlock(MovingObjectPosition target, Level world, int x, int y, int z, Player player) {
      if (player.getAbilities.instabuild && player.isShiftKeyDown()) {
         return null;
      }

      ItemStack stack = super.getPickBlock(target, world, x, y, z, player);
      BlockEntity tile = world.getBlockEntity(x, y, z);
      if (tile instanceof TileEntityCreetleJar) {
         this.writeToItemStack((TileEntityCreetleJar)tile, stack);
      }

      return stack;
   }

   public boolean onDestroyedByPlayer(Level world, Player player, int x, int y, int z, boolean willHarvest) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (!world.isClientSide && (player == null || !player.getAbilities.instabuild)) {
         ItemStack stack = new ItemStack(this, 1, this.damageDropped(metadata));
         BlockEntity tile = world.getBlockEntity(x, y, z);
         if (tile instanceof TileEntityCreetleJar) {
            this.writeToItemStack((TileEntityCreetleJar)tile, stack);
         }

         float f = 0.7F;
         double d0 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = world.random.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(world, x + d0, y + d1, z + d2, stack);
         entityitem.delayBeforeCanPickup = 10;
         world.addFreshEntity(entityitem);
      }

      return super.onDestroyedByPlayer(world, player, x, y, z, willHarvest);
   }

   public int quantityDropped(Random random) {
      return 0;
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(Level world, int x, int y, int z, int side) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      return tile instanceof TileEntityCreetleJar ? ((TileEntityCreetleJar)tile).getPower() : 0;
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityCreetleJar();
   }

   @SideOnly(Side.CLIENT)
   public String getItemIconName() {
      return "fiskheroes:creetle_jar";
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return Blocks.glass.getIcon(side, metadata);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
   }
}
