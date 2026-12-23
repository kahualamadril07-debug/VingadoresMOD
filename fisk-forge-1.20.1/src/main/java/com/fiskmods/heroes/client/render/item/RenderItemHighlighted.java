package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemHighlighted implements IItemRenderer {
   QUIVER(3407667, (p, t) -> p.getHeldItem() != null && p.getHeldItem().getItem() == ModItems.compoundBow && t == QuiverHelper.getEquippedQuiver(p)),
   AMMO_BAG(7500543, (p, t) -> p.getHeldItem() != null && p.getHeldItem().getItem() instanceof IGun && t == InventoryAmmoBag.getEquipped(p));

   private static final Minecraft MC = Minecraft.getMinecraft();
   private final BiPredicate<Player, ItemStack> predicate;
   private final int highlightColor;

   RenderItemHighlighted(int color, BiPredicate<Player, ItemStack> pred) {
      this.highlightColor = color;
      this.predicate = pred;
   }

   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return type == ItemRenderType.INVENTORY && this.predicate.test(MC.thePlayer, stack);
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      Tessellator tessellator = Tessellator.instance;
      RenderItem renderItem = RenderItem.getInstance();
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      SHRenderHelper.setGlColor(this.highlightColor, 0.4F);
      tessellator.startDrawingQuads();
      tessellator.addVertex(0.0, 16.0, renderItem.zLevel);
      tessellator.addVertex(16.0, 16.0, renderItem.zLevel);
      tessellator.addVertex(16.0, 0.0, renderItem.zLevel);
      tessellator.addVertex(0.0, 0.0, renderItem.zLevel);
      tessellator.draw();
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      renderItem.renderItemIntoGUI(MC.fontRendererObj, MC.getTextureManager(), item, 0, 0, true);
   }
}
