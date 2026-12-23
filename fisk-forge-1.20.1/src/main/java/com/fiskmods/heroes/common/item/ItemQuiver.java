package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.container.ContainerItem;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.level.Level;

public class ItemQuiver extends Item implements IEquipmentItem {
   @SideOnly(Side.CLIENT)
   private IIcon iconAuto;

   public ItemQuiver() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   public boolean isItemTool(ItemStack stack) {
      return true;
   }

   public int getItemEnchantability() {
      return 10;
   }

   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   public void onUpdate(ItemStack stack, Level world, Entity entity, int slot, boolean currentlyHeld) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (!stack.hasTagCompound()) {
            stack.setTagCompound(new CompoundTag());
         }

         if (!player.worldObj.isRemote
            && !currentlyHeld
            && stack.getMetadata() > 0
            && player.ticksExisted % 8 == 0
            && !ContainerItem.isInstance(player.openContainer, slot)) {
            InventoryQuiver quiver = InventoryQuiver.FACTORY.create(player, slot);

            for (int i = 0; i < player.inventory.mainInventory.length; i++) {
               ItemStack invStack = player.inventory.mainInventory[i];
               if (invStack != null && quiver.isItemValidForSlot(0, invStack)) {
                  ItemStack stack1 = invStack.copy();
                  stack1.stackSize = 1;
                  if (quiver.addItemStackToInventory(stack1)) {
                     if (--invStack.stackSize <= 0) {
                        player.inventory.mainInventory[i] = null;
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      InventoryQuiver.FACTORY.openGui(player);
      return stack;
   }

   public String getUnlocalizedName(ItemStack stack) {
      return super.getUnlocalizedName(stack) + (stack.getMetadata() > 0 ? ".auto" : "");
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 1));
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return damage > 0 ? this.iconAuto : this.itemIcon;
   }

   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.iconAuto = iconRegister.registerIcon(this.getIconString() + "_auto");
   }
}
