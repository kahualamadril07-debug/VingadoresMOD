package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.item.ItemSuitUpgrade;
import com.fiskmods.heroes.common.item.ModItems;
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
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.Level;

public class ContainerSuitAugmentor extends ContainerBasic {
   public static final int SUIT = 0;
   public static final int UPGRADE = 1;
   public Container input = new SimpleContainer("Augment", true, 2);
   private int posX;
   private int posY;
   private int posZ;
   public int upgradesHash;
   public int suitHash;

   public ContainerSuitAugmentor(Inventory inventory, Level world, int x, int y, int z) {
      super(world);
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      ((SimpleContainer)this.input).func_110134_a(new ContainerSuitAugmentor.Listener());
      this.addSlotToContainer(new SlotSuitCore(this.input, 0, 148, 72));
      this.addSlotToContainer(new Slot(this.input, 1, 148, 98) {
         public boolean isItemValid(ItemStack stack) {
            return stack.getItem() == ModItems.suitUpgrade;
         }

         @SideOnly(Side.CLIENT)
         public IIcon getBackgroundIconIndex() {
            return ItemSuitUpgrade.outlineIcon;
         }
      });
      this.addPlayerInventory(inventory, 49);
   }

   public void onCraftMatrixChanged(Container inventory) {
      if (inventory == this.input) {
         ItemStack suit = this.input.getStackInSlot(0);
         Hero hero = suit != null ? HeroTracker.getHeroFromArmor(suit) : null;
         this.upgradesHash = suit != null ? ItemHeroArmor.getUpgrades(suit).hashCode() : 0;
         this.suitHash = hero != null ? hero.getName().hashCode() : 0;

         for (Object crafter : this.crafters) {
            CraftingContainerListener icrafting = (CraftingContainerListener)crafter;
            icrafting.sendProgressBarUpdate(this, 0, this.upgradesHash & 65535);
            icrafting.sendProgressBarUpdate(this, 1, this.upgradesHash >> 16 & 65535);
            icrafting.sendProgressBarUpdate(this, 2, this.suitHash & 65535);
            icrafting.sendProgressBarUpdate(this, 3, this.suitHash >> 16 & 65535);
         }
      }
   }

   public void onCraftGuiOpened(CraftingContainerListener icrafting) {
      super.onCraftGuiOpened(icrafting);
      icrafting.sendProgressBarUpdate(this, 0, this.upgradesHash & 65535);
      icrafting.sendProgressBarUpdate(this, 1, this.upgradesHash >> 16 & 65535);
      icrafting.sendProgressBarUpdate(this, 2, this.suitHash & 65535);
      icrafting.sendProgressBarUpdate(this, 3, this.suitHash >> 16 & 65535);
   }

   @SideOnly(Side.CLIENT)
   public void updateProgressBar(int id, int value) {
      if (id == 0) {
         this.upgradesHash = this.upgradesHash & -65536 | value;
      } else if (id == 1) {
         this.upgradesHash = this.upgradesHash & 65535 | value << 16;
      } else if (id == 2) {
         this.suitHash = this.suitHash & -65536 | value;
      } else if (id == 3) {
         this.suitHash = this.suitHash & 65535 | value << 16;
      }
   }

   public void onContainerClosed(Player player) {
      super.onContainerClosed(player);
      if (!this.level.isClientSide) {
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
      return this.level.getBlockState(this.getX(), this.getY(), this.getZ()) == ModBlocks.suitAugmentor
         && player.distanceToSqr(this.getX() + 0.5, this.getY() + 0.5, this.getZ() + 0.5) <= 64.0;
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      int MAX = 1;
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (slotId == 0) {
            if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.onSlotChange(stack1, stack);
         } else if (slotId > MAX) {
            if (HeroTracker.isHeroCore(stack1)) {
               if (!this.mergeItemStack(stack1, 0, 1, false)) {
                  return null;
               }
            } else if (stack1.getItem() == ModItems.suitUpgrade) {
               if (!this.mergeItemStack(stack1, 1, 2, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 28 && slotId < MAX + 37) {
               if (!this.mergeItemStack(stack1, MAX + 1, MAX + 28, false)) {
                  return null;
               }
            } else if (!this.mergeItemStack(stack1, MAX + 28, MAX + 37, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, false)) {
            return null;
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

   public void upgradeSuit(int index) {
      ItemStack suit = this.input.getStackInSlot(0);
      ItemStack upgrade = this.input.getStackInSlot(1);
      Hero hero;
      if (suit != null && upgrade != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null && index < Math.min(6, hero.getAugmentSet().size())) {
         AugmentContainer upgrades = ItemHeroArmor.getUpgrades(suit);
         int i = upgrades.get(index);
         if (i == upgrade.getDamageValue() - hero.getAugmentSet().get(index).min) {
            ItemHeroArmor.setUpgrades(suit, upgrades.set(index, i + 1));
            this.upgradesHash = upgrades.hashCode();
            this.input.decrStackSize(1, 1);
            this.detectAndSendChanges();
         }
      }
   }

   private class Listener implements IInvBasic {
      private Listener() {
      }

      public void onInventoryChanged(SimpleContainer inventory) {
         ContainerSuitAugmentor.this.onCraftMatrixChanged(inventory);
      }
   }
}
