package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.client.gui.GuiAmmoBag;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.FiskServerUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class InventoryAmmoBag extends InventoryItem<InventoryAmmoBag> {
   public static final InventoryItemFactory<InventoryAmmoBag> FACTORY = new InventoryItemFactory<>(
      InventoryAmmoBag::new, InventoryAmmoBag::new, t -> t.func_77973_b() == ModItems.ammoBag
   );

   private InventoryAmmoBag(EntityPlayer player, ItemStack stack) {
      super(player, stack);
   }

   private InventoryAmmoBag(EntityPlayer player, int slot) {
      super(player, slot);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public GuiContainer createGui(InventoryPlayer inventory) {
      return new GuiAmmoBag(inventory, this);
   }

   public int getNextBullet(Bullet preferred) {
      for (int i = 0; i < this.stacks.length; i++) {
         ItemStack stack = this.stacks[i];
         if (stack != null && stack.func_77973_b() == ModItems.bullet && (preferred == null || preferred.equals(Bullet.get(stack)))) {
            return i;
         }
      }

      return -1;
   }

   public String func_145825_b() {
      return "gui.ammo_bag";
   }

   public int func_70302_i_() {
      return 5;
   }

   public int func_70297_j_() {
      return 64;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return stack.func_77973_b() == ModItems.bullet;
   }

   public static byte pack(ItemStack stack, int slot) {
      return (byte)(stack != null && slot != -1 ? slot | (stack.func_77948_v() ? 128 : 0) : -1);
   }

   public static byte pack(EntityPlayer player) {
      byte slot = FACTORY.locate(player);
      return slot == -1 ? -1 : pack(FiskServerUtils.getStackInSlot(player, slot), slot);
   }

   public static boolean hasEquipped(Entity entity) {
      return Vars.EQUIPPED_AMMO_BAG.get(entity) != -1;
   }

   public static ItemStack getEquipped(EntityPlayer player) {
      byte slot = Vars.EQUIPPED_AMMO_BAG.get(player);
      return slot == -1 ? null : FiskServerUtils.getStackInSlot(player, slot & 127);
   }

   public static InventoryAmmoBag getInventory(EntityPlayer player) {
      ItemStack stack = getEquipped(player);
      return stack != null ? FACTORY.create(player, stack) : null;
   }
}
