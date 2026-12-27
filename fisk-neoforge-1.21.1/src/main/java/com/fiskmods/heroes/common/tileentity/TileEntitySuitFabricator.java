package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

// fiel: TileEntitySuitFabricator original (1.7.10) integral — 16 slots (0-9 materiais, 10 drive, 11 core, 12-15 saída); imprime o traje do drive em 1200 ticks consumindo a receita; sided inventory por face
// NOTA (1.21.1): metadata virou 0 (sem properties no bloco ainda — ver BlockSuitFabricator), logo a estrutura multi-bloco usa offsets zero e o bloco de impressão usa DIRECTIONS[0]; receive (MessageTileTrigger) e o som de impressão no cliente (PositionedSoundFabricator ausente) adiados (rede F7 / lote cliente); getRenderBoundingBox sem equivalente (omitido).
public class TileEntitySuitFabricator extends TileEntityContainer implements IMultiTile, WorldlyContainer {
   public static final int SLOT_DRIVE = 10;
   public static final int SLOT_CORE = 11;
   public static final int SLOTS_OUTPUT = 12;
   private static final int[] SLOTS_TOP = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
   private static final int[] SLOTS_SIDES = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
   private static final int[] SLOTS_BOTTOM = {12, 13, 14, 15};
   public static final int MAX_PRINT_TIME = 1200;
   public boolean isPrinting;
   public boolean prevIsPrinting;
   public int printTime;
   public float warmup;
   public float prevWarmup;
   public int redstonePower;
   public boolean hasPlayedSound;

   public TileEntitySuitFabricator(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntitySuitFabricator"), pos, state);
   }

   @Override
   public int getSizeInventory() {
      return 16;
   }

   // fiel: func_145845_h (updateEntity) original — tick via ticker do bloco
   public void tick() {
      this.prevWarmup = this.warmup;
      this.warmup = this.warmup + ((this.isPrinting ? 1 : 0) - this.warmup) / 3.0F;
      if (this.isPrinting) {
         this.printTime++;
      } else {
         this.printTime = 0;
      }

      if (this.level.isClientSide()) {
         // fiel: doClientUpdate original — som de impressão omitido (PositionedSoundFabricator ausente no port)
      } else {
         if ((this.isPrinting = this.isPrinting & this.canPrint()) && this.printTime > 1200) {
            HeroIteration iter = this.getResult();

            for (int i = 0; i < 4; i++) {
               ItemStack stack = iter.createArmor(i);
               if (stack != null) {
                  ItemHeroArmor.setSurvival(stack, true);
               }

               this.setItem(12 + i, stack == null ? ItemStack.EMPTY : stack);
            }

            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 9; i >= 0 && !map.isEmpty(); i--) {
               ItemStack stack = this.getItemStack(i);
               if (!stack.isEmpty()) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if (num - stack.getCount() > 0) {
                           e.setValue(num - stack.getCount());
                        } else {
                           iterator.remove();
                        }

                        stack.setCount(stack.getCount() - num);
                        if (stack.getCount() <= 0) {
                           this.setItem(i, ItemStack.EMPTY);
                        }
                     }
                  }
               }
            }

            ItemStack stack = this.getItemStack(11);
            if (!stack.isEmpty()) {
               stack.setCount(stack.getCount() - 1);
               if (stack.getCount() <= 0) {
                  this.setItem(11, ItemStack.EMPTY);
               }
            }

            this.setChanged();
         }

         if (this.isPrinting != this.prevIsPrinting
            || this.isPrinting && calcRedstoneFromProgress(this.printTime) != calcRedstoneFromProgress(this.printTime - 1)) {
            if (this.isPrinting != this.prevIsPrinting) {
               if (!(this.prevIsPrinting = this.isPrinting)) {
                  this.printTime = 0;
               }

               this.markBlockForUpdate();
            }

            int x = this.worldPosition.getX();
            int y = this.worldPosition.getY();
            int z = this.worldPosition.getZ();
            int metadata = 0;
            if (BlockSuitFabricator.isVertical(metadata)) {
               y++;
            } else {
               int dir = metadata & 3;
               x += BlockSuitFabricator.DIRECTIONS[dir][0];
               z += BlockSuitFabricator.DIRECTIONS[dir][1];
            }

            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = this.level.getBlockState(pos);
            this.level.sendBlockUpdated(pos, state, state, 3);
         }
      }
   }

   private void markBlockForUpdate() {
      this.setChanged();
      if (this.level != null) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   public static int calcRedstoneFromProgress(int printTime) {
      return Mth.floor(15.0F * printTime / 1200.0F);
   }

   // fiel: bloco == cosmicFabricator
   public boolean isCosmic() {
      return this.getBlockState().getBlock() == ModBlocks.cosmicFabricator;
   }

   public void startPrint() {
      if (!this.isPrinting && this.canPrint()) {
         this.isPrinting = true;
      }
   }

   public void cycleIndex() {
      if (!this.isPrinting) {
         ItemStack stack = this.getItemStack(10);
         if (!stack.isEmpty() && stack.is(ModItems.suitDrive)) {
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
         if (!this.getItemStack(12 + i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public boolean canPrint() {
      HeroIteration iter;
      if (!this.hasFinishedOutput() && (iter = this.getResult()) != null && iter.hero.getRecipe() != null && (this.isCosmic() || !iter.hero.isCosmic())) {
         ItemStack stack = this.getItemStack(11);
         if (!stack.isEmpty() && stack.is(ModItems.suitCore)) {
            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 0; i < 10 && !map.isEmpty(); i++) {
               if (!(stack = this.getItemStack(i)).isEmpty()) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if ((num = num - stack.getCount()) > 0) {
                           e.setValue(num);
                        } else {
                           iterator.remove();
                        }
                     }
                  }
               }
            }

            return map.isEmpty();
         }

         return false;
      }

      return false;
   }

   public HeroIteration getResult() {
      ItemStack stack = this.getItemStack(10);
      if (!stack.isEmpty() && stack.is(ModItems.suitDrive)) {
         Hero[] array = ItemSuitDrive.getHeroes(stack).toArray(Hero[]::new);
         return array.length > 0 ? array[Math.abs(ItemSuitDrive.getIndex(stack)) % array.length].getDefault() : null;
      }

      return null;
   }

   public float getPrintProgress(float partialTicks) {
      return this.isPrinting ? (this.printTime - 1 + partialTicks) / 1200.0F : 0.0F;
   }

   // fiel: writeCustomNBT original (PrintTime/Powered) via saveAdditional
   @Override
   protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putShort("PrintTime", (short)this.printTime);
      compound.putByte("Powered", (byte)this.redstonePower);
   }

   // fiel: readCustomNBT original via loadAdditional
   @Override
   protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      this.printTime = compound.getShort("PrintTime");
      this.redstonePower = compound.getByte("Powered");
      this.isPrinting = this.printTime > 0;
   }

   @Override
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   // fiel: func_94128_d (getAccessibleSlotsSide) original — baixo: saída; cima: materiais; lados: drive+core
   @Override
   public int[] getSlotsForFace(Direction side) {
      return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
   }

   // fiel: func_94041_b (isItemValidForSlot) original
   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      if (!this.isPrinting && slot < 12) {
         switch (slot) {
            case 10:
               return stack.is(ModItems.suitDrive);
            case 11:
               return stack.is(ModItems.suitCore);
            default:
               return !stack.is(ModItems.suitDrive) && !stack.is(ModItems.suitCore);
         }
      }

      return false;
   }

   // fiel: func_102007_a (canInsertItem) original
   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
      return this.canPlaceItem(slot, stack);
   }

   // fiel: func_102008_b (canExtractItem) original
   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return !this.isPrinting;
   }

   // fiel: getBaseOffsets (IMultiTile) original — com metadata 0 retorna zeros (tile é a base)
   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockSuitFabricator.isFront(metadata)) {
         if (BlockSuitFabricator.isVertical(metadata)) {
            return new int[]{0, -1, 0};
         }

         int[] offsets = BlockSuitFabricator.DIRECTIONS[metadata & 3];
         return new int[]{-offsets[0], 0, -offsets[1]};
      }

      return new int[3];
   }
}
