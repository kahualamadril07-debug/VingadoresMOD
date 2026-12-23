package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.container.ContainerItem;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemAmmoBag extends Item implements IEquipmentItem {
   public ItemAmmoBag() {
      this.func_77625_d(1);
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return FMLCommonHandler.instance().getSide().isClient() ? this.getDurabilityForDisplayClient(stack) : 0.0;
   }

   @SideOnly(Side.CLIENT)
   private double getDurabilityForDisplayClient(ItemStack stack) {
      EntityPlayer player = Minecraft.func_71410_x().field_71439_g;
      return 1.0F - FiskServerUtils.getInventoryFullness(getActiveInventory(player, stack));
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return true;
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      InventoryAmmoBag.FACTORY.openGui(player);
      return stack;
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      InventoryAmmoBag inventory = getActiveInventory(player, stack);

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack1 = inventory.func_70301_a(i);
         if (stack1 != null) {
            list.add(String.format("%sx %s", stack1.field_77994_a, stack1.func_82833_r()));
         }
      }
   }

   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   public static InventoryAmmoBag getActiveInventory(EntityPlayer player, ItemStack stack) {
      if (player.field_71070_bA instanceof ContainerItem) {
         ContainerItem container = (ContainerItem)player.field_71070_bA;
         if (container.inventory instanceof InventoryAmmoBag && ((InventoryAmmoBag)container.inventory).getContainerItem() == stack) {
            return (InventoryAmmoBag)container.inventory;
         }
      }

      return InventoryAmmoBag.FACTORY.create(player, stack);
   }
}
