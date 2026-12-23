package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class SlotAlloyOutput extends Slot {
   private final EntityPlayer player;
   private int removeCount;

   public SlotAlloyOutput(EntityPlayer player, IInventory inventory, int slotIndex, int xPosition, int yPosition) {
      super(inventory, slotIndex, xPosition, yPosition);
      this.player = player;
   }

   public boolean func_75214_a(ItemStack stack) {
      return false;
   }

   public ItemStack func_75209_a(int amount) {
      if (this.func_75216_d()) {
         this.removeCount = this.removeCount + Math.min(amount, this.func_75211_c().field_77994_a);
      }

      return super.func_75209_a(amount);
   }

   public void func_82870_a(EntityPlayer thePlayer, ItemStack stack) {
      this.func_75208_c(stack);
      super.func_82870_a(thePlayer, stack);
   }

   protected void func_75210_a(ItemStack stack, int amount) {
      this.removeCount += amount;
      this.func_75208_c(stack);
   }

   protected void func_75208_c(ItemStack stack) {
      stack.func_77980_a(this.player.field_70170_p, this.player, this.removeCount);
      if (!this.player.field_70170_p.field_72995_K) {
         int i = this.removeCount;
         float f = AlloyRecipes.INSTANCE.getSmeltingExperience(stack);
         if (f == 0.0F) {
            i = 0;
         } else if (f < 1.0F) {
            int j = MathHelper.func_76141_d(i * f);
            if (j < MathHelper.func_76123_f(i * f) && Math.random() < i * f - j) {
               j++;
            }

            i = j;
         }

         while (i > 0) {
            int k = EntityXPOrb.func_70527_a(i);
            i -= k;
            this.player
               .field_70170_p
               .func_72838_d(
                  new EntityXPOrb(this.player.field_70170_p, this.player.field_70165_t, this.player.field_70163_u + 0.5, this.player.field_70161_v + 0.5, k)
               );
         }
      }

      this.removeCount = 0;
      FMLCommonHandler.instance().firePlayerSmeltedEvent(this.player, stack);
   }
}
