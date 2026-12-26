package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de InventoryQuiver (1.7.10): inventario de 5 slots da aljava.
 * NOTA (lote GUI): createGui retorna null (GuiQuiver adiado com as 70 telas);
 * NOTA: limite de stack ignora o encantamento capacity (SHEnchantments nao
 * portado) — fiel seria 16 + 16 * nivel.
 */
public class InventoryQuiver extends InventoryItem<InventoryQuiver> {
   public static final InventoryItemFactory<InventoryQuiver> FACTORY = new InventoryItemFactory<>(
      InventoryQuiver::new, InventoryQuiver::new, t -> t.getItem() == ModItems.quiver
   );

   private InventoryQuiver(Player player, ItemStack stack) {
      super(player, stack);
   }

   private InventoryQuiver(Player player, int slot) {
      super(player, slot);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public AbstractContainerScreen<?> createGui(Inventory inventory) {
      // NOTA (lote GUI): GuiQuiver nao portado ainda
      return null;
   }

   public ItemStack getCurrentArrow() {
      int i = this.getFirstSlotID();
      int k = Vars.SELECTED_ARROW.get(this.thePlayer);
      if (this.stacks[k] != null) {
         i = k;
      }

      if (i < 0) {
         i = 0;
      }

      return this.getItem(i);
   }

   public void consumeArrowItemStack() {
      int i = this.getFirstSlotID();
      int k = Vars.SELECTED_ARROW.get(this.thePlayer);
      if (this.stacks[k] != null) {
         i = k;
      }

      if (i >= 0) {
         this.stacks[i].setCount(this.stacks[i].getCount() - 1);
         if (this.stacks[i].getCount() <= 0) {
            this.stacks[i] = null;
         }

         this.setChanged();
      }
   }

   // sem @Override: Container 21.1.1 nao declara getName()
   public Component getName() {
      return Component.translatable("gui.quiver");
   }

   @Override
   public int getContainerSize() {
      return 5;
   }

   public int getMaxStackSize() {
      return 16;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return stack.getItem() == ModItems.trickArrow;
   }
}
