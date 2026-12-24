package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ItemQuiver;
import com.fiskmods.heroes.common.tileentity.TileEntityContainer;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.AbstractContainerMenuListener;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public class ContainerSuitIterator extends ContainerBasic implements TileEntityContainer.ITileContainerListener, IInvBasic {
   public Container input = new SimpleContainer("Iterate", true, 4);
   private int posX;
   private int posY;
   private int posZ;
   public int iterationId = -1;

   public ContainerSuitIterator(Inventory inventory, Level world, int x, int y, int z) {
      super(world);
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      BlockEntity tileentity = world.getBlockEntity(x, y + 1, z);
      if (tileentity instanceof TileEntityDisplayStandBase) {
         TileEntityDisplayStandBase tile = (TileEntityDisplayStandBase)tileentity;
         tile.addListener(this);
         this.input = tile;
         this.updateInput();
      } else {
         ((SimpleContainer)this.input).func_110134_a(this);
      }

      for (int i = 0; i < 4; i++) {
         this.addSlotToContainer(new SlotArmor(this.input, i, i, 15, 18 + i * 18, inventory.player));
      }

      this.addPlayerInventory(inventory, 22);
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
      this.onCraftMatrixChanged(tile);
   }

   public void onInventoryChanged(SimpleContainer inventory) {
      this.onCraftMatrixChanged(inventory);
   }

   public void onCraftMatrixChanged(Container inventory) {
      if (inventory == this.input) {
         this.updateInput();
      }
   }

   private void updateInput() {
      HeroIteration iter = HeroTracker.getPartialHero(this.input) != null
         ? HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(SHHelper.getEquipment(this.input, 0)))
         : null;
      this.iterationId = iter != null ? iter.getId() : -1;

      for (Object crafter : this.crafters) {
         CraftingContainerListener icrafting = (CraftingContainerListener)crafter;
         icrafting.sendProgressBarUpdate(this, 0, this.iterationId);
      }
   }

   public void onCraftGuiOpened(CraftingContainerListener icrafting) {
      super.onCraftGuiOpened(icrafting);
      icrafting.sendProgressBarUpdate(this, 0, this.iterationId);
   }

   @SideOnly(Side.CLIENT)
   public void updateProgressBar(int id, int value) {
      if (id == 0) {
         this.iterationId = value;
      }
   }

   public void onContainerClosed(Player player) {
      super.onContainerClosed(player);
      if (this.input instanceof TileEntityContainer) {
         ((TileEntityContainer)this.input).removeListener(this);
      }

      if (!this.level.isClientSide && this.input instanceof SimpleContainer) {
         for (int i = 0; i < this.input.getSizeInventory(); i++) {
            ItemStack stack = this.input.getStackInSlotOnClosing(i);
            if (stack != null) {
               player.dropPlayerItemWithRandomChoice(stack, false);
            }
         }
      }
   }

   @Override
   public boolean canInteractWith(Player player) {
      return this.level.getBlockState(this.getX(), this.getY(), this.getZ()) == ModBlocks.suitIterator
         && player.distanceToSqr(this.getX() + 0.5, this.getY() + 0.5, this.getZ() + 0.5) <= 64.0;
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (stack != null && stack.getItem() instanceof ItemQuiver) {
            return null;
         }

         if (slotId < this.input.getSizeInventory()) {
            if (!this.mergeItemStack(stack1, this.input.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else {
            boolean flag = true;

            for (int i = 0; i < this.input.getSizeInventory(); i++) {
               Slot slot1 = (Slot)this.inventorySlots.get(i);
               if (slot1 != null && slot1.isItemValid(stack1) && this.mergeItemStack(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               return null;
            }
         }

         if (stack1.stackSize == 0) {
            slot.putStack(null);
         } else {
            slot.onSlotChanged();
         }

         if (stack1.stackSize == stack.stackSize) {
            return null;
         }

         slot.onPickupFromSlot(player, stack1);
      }

      return stack;
   }

   public void updateIteration(int id) {
      Hero hero = HeroTracker.getPartialHero(this.input);
      if (hero != null) {
         HeroIteration iter = hero.getIteration(this.iterationId = id);

         for (int i = 0; i < 4; i++) {
            ItemStack stack = this.input.getStackInSlot(i);
            if (stack != null) {
               ItemHeroArmor.set(stack, iter, false);
            }
         }
      }

      if (this.input instanceof TileEntityContainer) {
         this.input.markDirty();
      }

      this.detectAndSendChanges();
   }
}
