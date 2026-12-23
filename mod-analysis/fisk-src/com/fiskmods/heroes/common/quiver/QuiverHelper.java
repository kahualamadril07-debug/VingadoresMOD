package com.fiskmods.heroes.common.quiver;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class QuiverHelper {
   public QuiverHelper() {
   }

   public static boolean hasQuiver(Entity entity) {
      return Vars.EQUIPPED_QUIVER.get(entity) != null;
   }

   public static ItemStack getEquippedQuiver(EntityPlayer player) {
      return FiskServerUtils.getStackInSlot(player, Vars.EQUIPPED_QUIVER_SLOT.get(player));
   }

   public static InventoryQuiver getQuiverInventory(EntityPlayer player) {
      return InventoryQuiver.FACTORY.create(player, getEquippedQuiver(player));
   }

   public static ItemStack getArrowToFire(EntityPlayer player) {
      InventoryQuiver inventory = getQuiverInventory(player);
      if (inventory != null) {
         int slot = Vars.SELECTED_ARROW.get(player);
         return inventory.func_70301_a(slot) != null ? inventory.func_70301_a(slot) : inventory.getFirstItemStack();
      } else {
         return null;
      }
   }

   public static ArrowType getArrowTypeToFire(EntityPlayer player) {
      Quiver quiver = Vars.EQUIPPED_QUIVER.get(player);
      return quiver != null ? quiver.getType(quiver.getActiveSlot(player)) : null;
   }
}
