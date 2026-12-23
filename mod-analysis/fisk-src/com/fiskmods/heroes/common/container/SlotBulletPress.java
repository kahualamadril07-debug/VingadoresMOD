package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;

public class SlotBulletPress extends Slot {
   private final TileEntityBulletPress tileentity;
   private final EntityPlayer thePlayer;
   private final IInventory craftMatrix;
   private int amountCrafted;

   public SlotBulletPress(TileEntityBulletPress tile, EntityPlayer player, IInventory matrix, IInventory result, int id, int x, int y) {
      super(result, id, x, y);
      this.tileentity = tile;
      this.thePlayer = player;
      this.craftMatrix = matrix;
   }

   public boolean func_75214_a(ItemStack stack) {
      return false;
   }

   public ItemStack func_75209_a(int amount) {
      if (this.func_75216_d()) {
         this.amountCrafted = this.amountCrafted + Math.min(amount, this.func_75211_c().field_77994_a);
      }

      return super.func_75209_a(amount);
   }

   protected void func_75210_a(ItemStack stack, int amount) {
      this.amountCrafted += amount;
      this.func_75208_c(stack);
   }

   protected void func_75208_c(ItemStack stack) {
      stack.func_77980_a(this.thePlayer.field_70170_p, this.thePlayer, this.amountCrafted);
      this.amountCrafted = 0;
   }

   public void func_82870_a(EntityPlayer player, ItemStack stack) {
      FMLCommonHandler.instance().firePlayerCraftingEvent(player, stack, this.craftMatrix);
      this.func_75208_c(stack);
      if (!this.thePlayer.field_70170_p.field_72995_K) {
         this.tileentity.press();
      }

      for (int i = 0; i < this.craftMatrix.func_70302_i_(); i++) {
         ItemStack stack1 = this.craftMatrix.func_70301_a(i);
         if (stack1 != null) {
            this.craftMatrix.func_70298_a(i, 1);
            if (stack1.func_77973_b().hasContainerItem(stack1)) {
               ItemStack stack2 = stack1.func_77973_b().getContainerItem(stack1);
               if (stack2 != null && stack2.func_77984_f() && stack2.func_77960_j() > stack2.func_77958_k()) {
                  MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(this.thePlayer, stack2));
               } else if (!stack1.func_77973_b().func_77630_h(stack1) || !this.thePlayer.field_71071_by.func_70441_a(stack2)) {
                  if (this.craftMatrix.func_70301_a(i) == null) {
                     this.craftMatrix.func_70299_a(i, stack2);
                  } else {
                     this.thePlayer.func_71019_a(stack2, false);
                  }
               }
            }
         }
      }
   }
}
