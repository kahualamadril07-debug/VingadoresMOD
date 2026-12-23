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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class ContainerSuitIterator extends ContainerBasic implements TileEntityContainer.ITileContainerListener, IInvBasic {
   public IInventory input = new InventoryBasic("Iterate", true, 4);
   private int posX;
   private int posY;
   private int posZ;
   public int iterationId = -1;

   public ContainerSuitIterator(InventoryPlayer inventory, World world, int x, int y, int z) {
      super(world);
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      TileEntity tileentity = world.func_147438_o(x, y + 1, z);
      if (tileentity instanceof TileEntityDisplayStandBase) {
         TileEntityDisplayStandBase tile = (TileEntityDisplayStandBase)tileentity;
         tile.addListener(this);
         this.input = tile;
         this.updateInput();
      } else {
         ((InventoryBasic)this.input).func_110134_a(this);
      }

      for (int i = 0; i < 4; i++) {
         this.func_75146_a(new SlotArmor(this.input, i, i, 15, 18 + i * 18, inventory.field_70458_d));
      }

      this.addPlayerInventory(inventory, 22);
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
      this.func_75130_a(tile);
   }

   public void func_76316_a(InventoryBasic inventory) {
      this.func_75130_a(inventory);
   }

   public void func_75130_a(IInventory inventory) {
      if (inventory == this.input) {
         this.updateInput();
      }
   }

   private void updateInput() {
      HeroIteration iter = HeroTracker.getPartialHero(this.input) != null
         ? HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(SHHelper.getEquipment(this.input, 0)))
         : null;
      this.iterationId = iter != null ? iter.getId() : -1;

      for (Object crafter : this.field_75149_d) {
         ICrafting icrafting = (ICrafting)crafter;
         icrafting.func_71112_a(this, 0, this.iterationId);
      }
   }

   public void func_75132_a(ICrafting icrafting) {
      super.func_75132_a(icrafting);
      icrafting.func_71112_a(this, 0, this.iterationId);
   }

   @SideOnly(Side.CLIENT)
   public void func_75137_b(int id, int value) {
      if (id == 0) {
         this.iterationId = value;
      }
   }

   public void func_75134_a(EntityPlayer player) {
      super.func_75134_a(player);
      if (this.input instanceof TileEntityContainer) {
         ((TileEntityContainer)this.input).removeListener(this);
      }

      if (!this.worldObj.field_72995_K && this.input instanceof InventoryBasic) {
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
      return this.worldObj.func_147439_a(this.posX, this.posY, this.posZ) == ModBlocks.suitIterator
         && player.func_70092_e(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5) <= 64.0;
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (stack != null && stack.func_77973_b() instanceof ItemQuiver) {
            return null;
         }

         if (slotId < this.input.func_70302_i_()) {
            if (!this.func_75135_a(stack1, this.input.func_70302_i_(), this.field_75151_b.size(), true)) {
               return null;
            }
         } else {
            boolean flag = true;

            for (int i = 0; i < this.input.func_70302_i_(); i++) {
               Slot slot1 = (Slot)this.field_75151_b.get(i);
               if (slot1 != null && slot1.func_75214_a(stack1) && this.func_75135_a(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               return null;
            }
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

   public void updateIteration(int id) {
      Hero hero = HeroTracker.getPartialHero(this.input);
      if (hero != null) {
         HeroIteration iter = hero.getIteration(this.iterationId = id);

         for (int i = 0; i < 4; i++) {
            ItemStack stack = this.input.func_70301_a(i);
            if (stack != null) {
               ItemHeroArmor.set(stack, iter, false);
            }
         }
      }

      if (this.input instanceof TileEntityContainer) {
         this.input.func_70296_d();
      }

      this.func_75142_b();
   }
}
