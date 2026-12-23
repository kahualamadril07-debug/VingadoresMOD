package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerSuitFabricator extends ContainerBasic<TileEntitySuitFabricator> {
   private int lastPrintTime;

   public ContainerSuitFabricator(InventoryPlayer inventory, TileEntitySuitFabricator tile) {
      super(tile);

      for (int i = 0; i < 10; i++) {
         this.func_75146_a(new Slot(tile, i, 53 + i % 5 * 18, 18 + i / 5 * 18));
      }

      this.func_75146_a(new Slot(tile, 10, 13, 66) {
         public int func_75219_a() {
            return 1;
         }

         public boolean func_75214_a(ItemStack stack) {
            return stack.func_77973_b() == ModItems.suitDrive;
         }
      });
      this.func_75146_a(new Slot(tile, 11, 147, 18) {
         public int func_75219_a() {
            return 64;
         }

         public boolean func_75214_a(ItemStack stack) {
            return stack.func_77973_b() == ModItems.suitCore;
         }
      });
      this.addPlayerInventory(inventory, 16);
   }

   public void func_75132_a(ICrafting icrafting) {
      super.func_75132_a(icrafting);
      icrafting.func_71112_a(this, 0, this.tileentity.printTime);
   }

   public void func_75142_b() {
      super.func_75142_b();

      for (Object crafter : this.field_75149_d) {
         ICrafting icrafting = (ICrafting)crafter;
         if (this.lastPrintTime != this.tileentity.printTime) {
            icrafting.func_71112_a(this, 0, this.tileentity.printTime);
         }
      }

      this.lastPrintTime = this.tileentity.printTime;
   }

   @SideOnly(Side.CLIENT)
   public void func_75137_b(int key, int value) {
      if (key == 0) {
         this.tileentity.printTime = value;
      }
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      int INPUT_MIN = 0;
      int INPUT_MAX = 9;
      int MAX = 11;
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (slotId > MAX) {
            if (stack1.func_77973_b() == ModItems.suitDrive) {
               if (!this.func_75135_a(stack1, 10, 11, false)) {
                  return null;
               }
            } else if (stack1.func_77973_b() == ModItems.suitCore) {
               if (!this.func_75135_a(stack1, 11, 12, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 1 && slotId < MAX + 37) {
               if (!this.func_75135_a(stack1, INPUT_MIN, INPUT_MAX + 1, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 28 && slotId < MAX + 37 && !this.func_75135_a(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, false)) {
            return null;
         }

         if (stack1.field_77994_a == 0) {
            slot.func_75215_d(null);
         } else {
            slot.func_75218_e();
         }

         if (stack1.field_77994_a == stack.field_77994_a) {
            return null;
         }

         slot.func_82870_a(player, stack1);
      }

      return stack;
   }
}
