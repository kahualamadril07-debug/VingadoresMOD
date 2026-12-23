package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerAlloySmeltery extends ContainerBasic<TileEntityAlloySmeltery> {
   public static final int INPUT1 = 0;
   public static final int INPUT2 = 1;
   public static final int OUTPUT = 2;
   public static final int FUEL = 3;
   private int lastFuelAmount;
   private int lastBurnTime;

   public ContainerAlloySmeltery(InventoryPlayer inventoryPlayer, TileEntityAlloySmeltery tile) {
      super(tile);
      this.func_75146_a(new Slot(tile, 0, 67, 19));
      this.func_75146_a(new Slot(tile, 1, 85, 19));
      this.func_75146_a(new SlotAlloyOutput(inventoryPlayer.field_70458_d, tile, 2, 116, 34));
      this.func_75146_a(new ContainerAlloySmeltery.Fuel(tile, 3, 39, 39));
      this.addPlayerInventory(inventoryPlayer, -5);
   }

   public void func_75132_a(ICrafting icrafting) {
      super.func_75132_a(icrafting);
      icrafting.func_71112_a(this, 0, this.tileentity.fuelAmount);
      icrafting.func_71112_a(this, 1, this.tileentity.burnTime);
   }

   public void func_75142_b() {
      super.func_75142_b();

      for (Object crafter : this.field_75149_d) {
         ICrafting icrafting = (ICrafting)crafter;
         if (this.lastFuelAmount != this.tileentity.fuelAmount) {
            icrafting.func_71112_a(this, 0, this.tileentity.fuelAmount);
         }

         if (this.lastBurnTime != this.tileentity.burnTime) {
            icrafting.func_71112_a(this, 1, this.tileentity.burnTime);
         }
      }

      this.lastFuelAmount = this.tileentity.fuelAmount;
      this.lastBurnTime = this.tileentity.burnTime;
   }

   @SideOnly(Side.CLIENT)
   public void func_75137_b(int key, int value) {
      if (key == 0) {
         this.tileentity.fuelAmount = value;
      }

      if (key == 1) {
         this.tileentity.burnTime = value;
      }
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      int MAX = 3;
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (slotId == 2) {
            if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.func_75220_a(stack1, stack);
         } else if (slotId > MAX) {
            if (stack1.func_77973_b() == Items.field_151065_br) {
               if (!this.func_75135_a(stack1, 3, 4, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 1 && slotId < MAX + 37) {
               if (!this.func_75135_a(stack1, 0, 2, false)) {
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

   class Fuel extends Slot {
      public Fuel(IInventory inventory, int index, int xPosition, int yPosition) {
         super(inventory, index, xPosition, yPosition);
      }

      public boolean func_75214_a(ItemStack stack) {
         return stack.func_77973_b() == Items.field_151065_br;
      }
   }
}
