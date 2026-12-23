package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.PositionedSoundFabricator;
import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.IntStream;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

public class TileEntitySuitFabricator extends TileEntityContainer implements IMultiTile, WorldlyContainer, MessageTileTrigger.ITileDataCallback {
   public static final int SLOT_DRIVE = 10;
   public static final int SLOT_CORE = 11;
   public static final int SLOTS_OUTPUT = 12;
   private static final int[] SLOTS_TOP = IntStream.range(0, 10).toArray();
   private static final int[] SLOTS_SIDES = IntStream.rangeClosed(0, 11).toArray();
   private static final int[] SLOTS_BOTTOM = new int[]{12, 13, 14, 15};
   public boolean isPrinting;
   public boolean prevIsPrinting;
   public int printTime;
   public float warmup;
   public float prevWarmup;
   public int redstonePower;
   public static final int MAX_PRINT_TIME = 1200;
   @SideOnly(Side.CLIENT)
   public boolean hasPlayedSound;

   public TileEntitySuitFabricator() {
   }

   public int getSizeInventory() {
      return 16;
   }

   public String getInventoryName() {
      return this.isCosmic() ? "gui.cosmic_suit_fabricator" : "gui.suit_fabricator";
   }

   public void updateEntity() {
      this.prevWarmup = this.warmup;
      this.warmup = this.warmup + ((this.isPrinting ? 1 : 0) - this.warmup) / 3.0F;
      if (this.isPrinting) {
         this.printTime++;
      } else {
         this.printTime = 0;
      }

      if (this.worldObj.isRemote) {
         this.doClientUpdate();
      } else {
         if ((this.isPrinting = this.isPrinting & this.canPrint()) && this.printTime > 1200) {
            HeroIteration iter = this.getResult();

            for (int i = 0; i < 4; i++) {
               ItemStack stack = iter.createArmor(i);
               if (stack != null) {
                  ItemHeroArmor.setSurvival(stack, true);
               }

               this.setInventorySlotContents(12 + i, stack);
            }

            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 9; i >= 0 && !map.isEmpty(); i--) {
               ItemStack stack = this.getStackInSlot(i);
               if (stack != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if (num - stack.stackSize > 0) {
                           e.setValue(num - stack.stackSize);
                        } else {
                           iterator.remove();
                        }

                        if ((stack.stackSize -= num) <= 0) {
                           this.setInventorySlotContents(i, null);
                        }
                     }
                  }
               }
            }

            ItemStack stack = this.getStackInSlot(11);
            if (stack != null && --stack.stackSize <= 0) {
               this.setInventorySlotContents(11, null);
            }

            this.markDirty();
         }

         if (this.isPrinting != this.prevIsPrinting
            || this.isPrinting && calcRedstoneFromProgress(this.printTime) != calcRedstoneFromProgress(this.printTime - 1)) {
            if (this.isPrinting != this.prevIsPrinting) {
               if (!(this.prevIsPrinting = this.isPrinting)) {
                  this.printTime = 0;
               }

               this.markBlockForUpdate();
            }

            int x = this.xCoord;
            int y = this.yCoord;
            int z = this.zCoord;
            if (BlockSuitFabricator.isVertical(this.getBlockMetadata())) {
               y++;
            } else {
               int dir = HorizontalDirectionalBlock.getDirection(this.getBlockMetadata());
               x += BlockSuitFabricator.DIRECTIONS[dir][0];
               z += BlockSuitFabricator.DIRECTIONS[dir][1];
            }

            this.worldObj.notifyBlocksOfNeighborChange(x, y, z, this.worldObj.getBlock(x, y, z));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doClientUpdate() {
      if (this.isPrinting && !this.hasPlayedSound) {
         this.hasPlayedSound = true;
         Minecraft.getMinecraft().getSoundHandler().playSound(new PositionedSoundFabricator(this));
      }
   }

   public static int calcRedstoneFromProgress(int printTime) {
      return Mth.ceiling_float_int(15.0F * printTime / 1200.0F);
   }

   public boolean isCosmic() {
      return this.getBlockType() == ModBlocks.cosmicFabricator;
   }

   public void startPrint() {
      if (!this.isPrinting && this.canPrint()) {
         this.isPrinting = true;
      }
   }

   public void cycleIndex() {
      if (!this.isPrinting) {
         ItemStack stack = this.getStackInSlot(10);
         if (stack != null && stack.getItem() == ModItems.suitDrive) {
            Hero[] array = ItemSuitDrive.getHeroes(stack).toArray(Hero[]::new);
            if (array.length > 0) {
               ItemSuitDrive.setIndex(stack, (Math.abs(ItemSuitDrive.getIndex(stack)) + 1) % array.length);
               this.markBlockForUpdate();
            }
         }
      }
   }

   public boolean hasFinishedOutput() {
      for (int i = 0; i < 4; i++) {
         if (this.getStackInSlot(12 + i) != null) {
            return true;
         }
      }

      return false;
   }

   public boolean canPrint() {
      HeroIteration iter;
      if (!this.hasFinishedOutput() && (iter = this.getResult()) != null && iter.hero.getRecipe() != null && (this.isCosmic() || !iter.hero.isCosmic())) {
         ItemStack stack = this.getStackInSlot(11);
         if (stack != null && stack.getItem() == ModItems.suitCore) {
            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 0; i < 10 && !map.isEmpty(); i++) {
               if ((stack = this.getStackInSlot(i)) != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if ((num = num - stack.stackSize) > 0) {
                           e.setValue(num);
                        } else {
                           iterator.remove();
                        }
                     }
                  }
               }
            }

            return map.isEmpty();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public HeroIteration getResult() {
      ItemStack stack = this.getStackInSlot(10);
      if (stack != null && stack.getItem() == ModItems.suitDrive) {
         Hero[] array = ItemSuitDrive.getHeroes(stack).toArray(Hero[]::new);
         return array.length > 0 ? array[Math.abs(ItemSuitDrive.getIndex(stack)) % array.length].getDefault() : null;
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public float getPrintProgress(float partialTicks) {
      return this.isPrinting ? (this.printTime - 1 + partialTicks) / 1200.0F : 0.0F;
   }

   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
         this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2
      );
   }

   @Override
   public void writeCustomNBT(CompoundTag compound) {
      super.writeCustomNBT(compound);
      compound.setShort("PrintTime", (short)this.printTime);
      compound.setByte("Powered", (byte)this.redstonePower);
   }

   @Override
   public void readCustomNBT(CompoundTag compound) {
      super.readCustomNBT(compound);
      this.printTime = compound.getShort("PrintTime");
      this.redstonePower = compound.getByte("Powered");
      this.isPrinting = this.printTime > 0;
   }

   public int[] getSlotsForFace(int side) {
      return side == 0 ? SLOTS_BOTTOM : (side == 1 ? SLOTS_TOP : SLOTS_SIDES);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (!this.isPrinting && slot < 12) {
         switch (slot) {
            case 10:
               return stack.getItem() == ModItems.suitDrive;
            case 11:
               return stack.getItem() == ModItems.suitCore;
            default:
               return stack.getItem() != ModItems.suitDrive && stack.getItem() != ModItems.suitCore;
         }
      } else {
         return false;
      }
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      return this.isItemValidForSlot(slot, stack);
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return !this.isPrinting;
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockSuitFabricator.isFront(metadata)) {
         if (BlockSuitFabricator.isVertical(metadata)) {
            return new int[]{0, -1, 0};
         }

         int[] offsets = BlockSuitFabricator.DIRECTIONS[HorizontalDirectionalBlock.getDirection(metadata)];
         return new int[]{-offsets[0], 0, -offsets[1]};
      } else {
         return new int[3];
      }
   }

   @Override
   public void receive(Player sender, ByteBuf buf) {
      int i = buf.readByte();
      if (i == 0) {
         this.startPrint();
      } else if (i == 1 && !this.worldObj.isRemote) {
         this.cycleIndex();
      }
   }
}
