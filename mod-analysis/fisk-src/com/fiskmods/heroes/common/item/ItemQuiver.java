package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.container.ContainerItem;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemQuiver extends Item implements IEquipmentItem {
   @SideOnly(Side.CLIENT)
   private IIcon iconAuto;

   public ItemQuiver() {
      this.func_77625_d(1);
      this.func_77627_a(true);
   }

   public boolean func_77616_k(ItemStack stack) {
      return true;
   }

   public int func_77619_b() {
      return 10;
   }

   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   public void func_77663_a(ItemStack stack, World world, Entity entity, int slot, boolean currentlyHeld) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         if (!player.field_70170_p.field_72995_K
            && !currentlyHeld
            && stack.func_77960_j() > 0
            && player.field_70173_aa % 8 == 0
            && !ContainerItem.isInstance(player.field_71070_bA, slot)) {
            InventoryQuiver quiver = InventoryQuiver.FACTORY.create(player, slot);

            for (int i = 0; i < player.field_71071_by.field_70462_a.length; i++) {
               ItemStack invStack = player.field_71071_by.field_70462_a[i];
               if (invStack != null && quiver.func_94041_b(0, invStack)) {
                  ItemStack stack1 = invStack.func_77946_l();
                  stack1.field_77994_a = 1;
                  if (quiver.addItemStackToInventory(stack1)) {
                     if (--invStack.field_77994_a <= 0) {
                        player.field_71071_by.field_70462_a[i] = null;
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      InventoryQuiver.FACTORY.openGui(player);
      return stack;
   }

   public String func_77667_c(ItemStack stack) {
      return super.func_77667_c(stack) + (stack.func_77960_j() > 0 ? ".auto" : "");
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 1));
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int damage) {
      return damage > 0 ? this.iconAuto : this.field_77791_bV;
   }

   public void func_94581_a(IIconRegister iconRegister) {
      super.func_94581_a(iconRegister);
      this.iconAuto = iconRegister.func_94245_a(this.func_111208_A() + "_auto");
   }
}
