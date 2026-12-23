package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;

public class SlotBulletPress extends Slot {
   private final TileEntityBulletPress tileentity;
   private final Player thePlayer;
   private final Container craftMatrix;
   private int amountCrafted;

   public SlotBulletPress(TileEntityBulletPress tile, Player player, Container matrix, Container result, int id, int x, int y) {
      super(result, id, x, y);
      this.tileentity = tile;
      this.thePlayer = player;
      this.craftMatrix = matrix;
   }

   public boolean isItemValid(ItemStack stack) {
      return false;
   }

   public ItemStack decrStackSize(int amount) {
      if (this.getHasStack()) {
         this.amountCrafted = this.amountCrafted + Math.min(amount, this.getStack().stackSize);
      }

      return super.decrStackSize(amount);
   }

   protected void onCrafting(ItemStack stack, int amount) {
      this.amountCrafted += amount;
      this.onCrafting(stack);
   }

   protected void onCrafting(ItemStack stack) {
      stack.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.amountCrafted);
      this.amountCrafted = 0;
   }

   public void onPickupFromSlot(Player player, ItemStack stack) {
      FMLCommonHandler.instance().firePlayerCraftingEvent(player, stack, this.craftMatrix);
      this.onCrafting(stack);
      if (!this.thePlayer.worldObj.isRemote) {
         this.tileentity.press();
      }

      for (int i = 0; i < this.craftMatrix.getSizeInventory(); i++) {
         ItemStack stack1 = this.craftMatrix.getStackInSlot(i);
         if (stack1 != null) {
            this.craftMatrix.decrStackSize(i, 1);
            if (stack1.getItem().hasContainerItem(stack1)) {
               ItemStack stack2 = stack1.getItem().getContainerItem(stack1);
               if (stack2 != null && stack2.isItemStackDamageable() && stack2.getMetadata() > stack2.getMaxDurability()) {
                  MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(this.thePlayer, stack2));
               } else if (!stack1.getItem().doesContainerItemLeaveCraftingGrid(stack1) || !this.thePlayer.inventory.addItemStackToInventory(stack2)) {
                  if (this.craftMatrix.getStackInSlot(i) == null) {
                     this.craftMatrix.setInventorySlotContents(i, stack2);
                  } else {
                     this.thePlayer.dropPlayerItemWithRandomChoice(stack2, false);
                  }
               }
            }
         }
      }
   }
}
