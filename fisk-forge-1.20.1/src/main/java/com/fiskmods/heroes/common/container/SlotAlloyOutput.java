package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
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

   public void onPickupFromSlot(Player player, ItemStack stack) {
      this.onCrafting(stack);
      super.onPickupFromSlot(player, stack);
   }

   protected void onCrafting(ItemStack stack, int amount) {
      this.removeCount += amount;
      this.onCrafting(stack);
   }

   protected void onCrafting(ItemStack stack) {
      stack.onCrafting(this.player.level, this.player, this.removeCount);
      if (!this.player.level.isClientSide) {
         int i = this.removeCount;
         float f = AlloyRecipes.INSTANCE.getSmeltingExperience(stack);
         if (f == 0.0F) {
            i = 0;
         } else if (f < 1.0F) {
            int j = Mth.floor(i * f);
            if (j < Mth.ceil(i * f) && Math.random() < i * f - j) {
               j++;
            }

            i = j;
         }

         while (i > 0) {
            int k = ExperienceOrb.getXPSplit(i);
            i -= k;
            this.player
               .level
               .addFreshEntity(
                  new ExperienceOrb(this.player.level, this.player.getX(), this.player.getY() + 0.5, this.player.getZ() + 0.5, k)
               );
         }
      }

      this.removeCount = 0;
      FMLCommonHandler.instance().firePlayerSmeltedEvent(this.player, stack);
   }
}
