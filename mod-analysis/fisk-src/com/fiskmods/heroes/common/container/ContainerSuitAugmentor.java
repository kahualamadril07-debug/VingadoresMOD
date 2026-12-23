package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.item.ItemSuitUpgrade;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ContainerSuitAugmentor extends ContainerBasic {
   public static final int SUIT = 0;
   public static final int UPGRADE = 1;
   public IInventory input = new InventoryBasic("Augment", true, 2);
   private int posX;
   private int posY;
   private int posZ;
   public int upgradesHash;
   public int suitHash;

   public ContainerSuitAugmentor(InventoryPlayer inventory, World world, int x, int y, int z) {
      super(world);
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      ((InventoryBasic)this.input).func_110134_a(new ContainerSuitAugmentor.Listener());
      this.func_75146_a(new SlotSuitCore(this.input, 0, 148, 72));
      this.func_75146_a(new Slot(this.input, 1, 148, 98) {
         public boolean func_75214_a(ItemStack stack) {
            return stack.func_77973_b() == ModItems.suitUpgrade;
         }

         @SideOnly(Side.CLIENT)
         public IIcon func_75212_b() {
            return ItemSuitUpgrade.outlineIcon;
         }
      });
      this.addPlayerInventory(inventory, 49);
   }

   public void func_75130_a(IInventory inventory) {
      if (inventory == this.input) {
         ItemStack suit = this.input.func_70301_a(0);
         Hero hero = suit != null ? HeroTracker.getHeroFromArmor(suit) : null;
         this.upgradesHash = suit != null ? ItemHeroArmor.getUpgrades(suit).hashCode() : 0;
         this.suitHash = hero != null ? hero.getName().hashCode() : 0;

         for (Object crafter : this.field_75149_d) {
            ICrafting icrafting = (ICrafting)crafter;
            icrafting.func_71112_a(this, 0, this.upgradesHash & 65535);
            icrafting.func_71112_a(this, 1, this.upgradesHash >> 16 & 65535);
            icrafting.func_71112_a(this, 2, this.suitHash & 65535);
            icrafting.func_71112_a(this, 3, this.suitHash >> 16 & 65535);
         }
      }
   }

   public void func_75132_a(ICrafting icrafting) {
      super.func_75132_a(icrafting);
      icrafting.func_71112_a(this, 0, this.upgradesHash & 65535);
      icrafting.func_71112_a(this, 1, this.upgradesHash >> 16 & 65535);
      icrafting.func_71112_a(this, 2, this.suitHash & 65535);
      icrafting.func_71112_a(this, 3, this.suitHash >> 16 & 65535);
   }

   @SideOnly(Side.CLIENT)
   public void func_75137_b(int id, int value) {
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

   public void func_75134_a(EntityPlayer player) {
      super.func_75134_a(player);
      if (!this.worldObj.field_72995_K) {
         for (int i = 0; i < this.input.func_70302_i_(); i++) {
            ItemStack stack = this.input.func_70304_b(i);
            if (stack != null) {
               player.func_71019_a(stack, false);
            }
         }
      }
   }

   @Override
   public boolean func_75145_c(EntityPlayer player) {
      return this.worldObj.func_147439_a(this.posX, this.posY, this.posZ) == ModBlocks.suitAugmentor
         && player.func_70092_e(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5) <= 64.0;
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      int MAX = 1;
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (slotId == 0) {
            if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.func_75220_a(stack1, stack);
         } else if (slotId > MAX) {
            if (HeroTracker.isHeroCore(stack1)) {
               if (!this.func_75135_a(stack1, 0, 1, false)) {
                  return null;
               }
            } else if (stack1.func_77973_b() == ModItems.suitUpgrade) {
               if (!this.func_75135_a(stack1, 1, 2, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 28 && slotId < MAX + 37) {
               if (!this.func_75135_a(stack1, MAX + 1, MAX + 28, false)) {
                  return null;
               }
            } else if (!this.func_75135_a(stack1, MAX + 28, MAX + 37, false)) {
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

   public void upgradeSuit(int index) {
      ItemStack suit = this.input.func_70301_a(0);
      ItemStack upgrade = this.input.func_70301_a(1);
      Hero hero;
      if (suit != null && upgrade != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null && index < Math.min(6, hero.getAugmentSet().size())) {
         AugmentContainer upgrades = ItemHeroArmor.getUpgrades(suit);
         int i = upgrades.get(index);
         if (i == upgrade.func_77960_j() - hero.getAugmentSet().get(index).min) {
            ItemHeroArmor.setUpgrades(suit, upgrades.set(index, i + 1));
            this.upgradesHash = upgrades.hashCode();
            this.input.func_70298_a(1, 1);
            this.func_75142_b();
         }
      }
   }

   private class Listener implements IInvBasic {
      private Listener() {
      }

      public void func_76316_a(InventoryBasic inventory) {
         ContainerSuitAugmentor.this.func_75130_a(inventory);
      }
   }
}
