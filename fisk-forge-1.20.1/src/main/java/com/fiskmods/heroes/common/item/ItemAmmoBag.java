package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.container.ContainerItem;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemAmmoBag extends Item implements IEquipmentItem {
   public ItemAmmoBag() {
      this.setMaxStackSize(1);
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return FMLCommonHandler.instance().getSide().isClient() ? this.getDurabilityForDisplayClient(stack) : 0.0;
   }

   @SideOnly(Side.CLIENT)
   private double getDurabilityForDisplayClient(ItemStack stack) {
      Player player = Minecraft.getMinecraft().thePlayer;
      return 1.0F - FiskServerUtils.getInventoryFullness(getActiveInventory(player, stack));
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return true;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      InventoryAmmoBag.FACTORY.openGui(player);
      return stack;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      InventoryAmmoBag inventory = getActiveInventory(player, stack);

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack1 = inventory.getStackInSlot(i);
         if (stack1 != null) {
            list.add(String.format("%sx %s", stack1.stackSize, stack1.getDisplayName()));
         }
      }
   }

   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   public static InventoryAmmoBag getActiveInventory(Player player, ItemStack stack) {
      if (player.openContainer instanceof ContainerItem) {
         ContainerItem container = (ContainerItem)player.openContainer;
         if (container.inventory instanceof InventoryAmmoBag && ((InventoryAmmoBag)container.inventory).getContainerItem() == stack) {
            return (InventoryAmmoBag)container.inventory;
         }
      }

      return InventoryAmmoBag.FACTORY.create(player, stack);
   }
}
