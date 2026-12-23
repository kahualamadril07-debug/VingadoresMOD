package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.InventoryItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiInventoryItem<T extends InventoryItem<T>> extends GuiContainer {
   public final InventoryItem<T> inventoryItem;
   public final ItemStack containerItem;

   public GuiInventoryItem(InventoryPlayer inventoryPlayer, InventoryItem<T> inventory) {
      super(inventory.createContainer(inventoryPlayer));
      this.containerItem = inventory.containerItem;
      this.inventoryItem = inventory;
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a(this.inventoryItem.func_145825_b(), new Object[0]);
      this.field_146289_q.func_78276_b(s, (this.field_146999_f - this.field_146289_q.func_78256_a(s)) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 96 + 2, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
   }
}
