package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraft.world.entity.item.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;

public class SlotAlloyOutput extends Slot {
   private final Player player;
   private int removeCount;

   public SlotAlloyOutput(Player player, Container inventory, int slotIndex, int xPosition, int yPosition) {
      super(inventory, slotIndex, xPosition, yPosition);
      this.player = player;
   }

   public boolean isItemValid(ItemStack stack) {
      return false;
   }

   public ItemStack decrStackSize(int amount) {
      if (this.getHasStack()) {
         this.removeCount = this.removeCount + Math.min(amount, this.getStack().stackSize);
      }

      return super.decrStackSize(amount);
   }

   public void onPickupFromSlot(Player thePlayer, ItemStack stack) {
      this.onCrafting(stack);
      super.onPickupFromSlot(thePlayer, stack);
   }

   protected void onCrafting(ItemStack stack, int amount) {
      this.removeCount += amount;
      this.onCrafting(stack);
   }

   protected void onCrafting(ItemStack stack) {
      stack.onCrafting(this.player.worldObj, this.player, this.removeCount);
      if (!this.player.worldObj.isRemote) {
         int i = this.removeCount;
         float f = AlloyRecipes.INSTANCE.getSmeltingExperience(stack);
         if (f == 0.0F) {
            i = 0;
         } else if (f < 1.0F) {
            int j = Mth.floor_float(i * f);
            if (j < Mth.ceiling_float_int(i * f) && Math.random() < i * f - j) {
               j++;
            }

            i = j;
         }

         while (i > 0) {
            int k = ExperienceOrb.getXPSplit(i);
            i -= k;
            this.player
               .worldObj
               .spawnEntityInWorld(
                  new ExperienceOrb(this.player.worldObj, this.player.posX, this.player.posY + 0.5, this.player.posZ + 0.5, k)
               );
         }
      }

      this.removeCount = 0;
      FMLCommonHandler.instance().firePlayerSmeltedEvent(this.player, stack);
   }
}
