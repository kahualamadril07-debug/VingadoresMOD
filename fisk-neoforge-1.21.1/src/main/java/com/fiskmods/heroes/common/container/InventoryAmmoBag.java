package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de InventoryAmmoBag (1.7.10): inventario de 5 slots da bolsa de municao.
 * NOTA (lote GUI): createGui retorna null (GuiAmmoBag adiado com as 70 telas).
 */
public class InventoryAmmoBag extends InventoryItem<InventoryAmmoBag> {
   public static final InventoryItemFactory<InventoryAmmoBag> FACTORY = new InventoryItemFactory<>(
      InventoryAmmoBag::new, InventoryAmmoBag::new, t -> t.getItem() == ModItems.ammoBag
   );

   private InventoryAmmoBag(Player player, ItemStack stack) {
      super(player, stack);
   }

   private InventoryAmmoBag(Player player, int slot) {
      super(player, slot);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public AbstractContainerScreen<?> createGui(Inventory inventory) {
      // NOTA (lote GUI): GuiAmmoBag nao portado ainda
      return null;
   }

   public int getNextBullet(Bullet preferred) {
      for (int i = 0; i < this.stacks.length; i++) {
         ItemStack stack = this.stacks[i];
         if (stack != null && stack.getItem() == ModItems.bullet && (preferred == null || preferred.equals(Bullet.get(stack)))) {
            return i;
         }
      }

      return -1;
   }

   // sem @Override: Container 21.1.1 nao declara getName()
   public Component getName() {
      return Component.translatable("gui.ammo_bag");
   }

   @Override
   public int getContainerSize() {
      return 5;
   }

   public int getMaxStackSize() {
      return 64;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return stack.getItem() == ModItems.bullet;
   }

   public static byte pack(ItemStack stack, int slot) {
      return (byte)(stack != null && slot != -1 ? slot | (stack.isEnchanted() ? 128 : 0) : -1);
   }

   public static byte pack(Player player) {
      byte slot = FACTORY.locate(player);
      return slot == -1 ? -1 : pack(FiskServerUtils.getStackInSlot(player, slot), slot);
   }

   public static boolean hasEquipped(Entity entity) {
      return Vars.EQUIPPED_AMMO_BAG.get(entity) != -1;
   }

   public static ItemStack getEquipped(Player player) {
      byte slot = Vars.EQUIPPED_AMMO_BAG.get(player);
      return slot == -1 ? null : FiskServerUtils.getStackInSlot(player, slot & 127);
   }

   public static InventoryAmmoBag getInventory(Player player) {
      ItemStack stack = getEquipped(player);
      return stack != null ? FACTORY.create(player, stack) : null;
   }
}
