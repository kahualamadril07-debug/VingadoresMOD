package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemHighlighted implements IItemRenderer {
   QUIVER(3407667, (p, t) -> p.func_70694_bm() != null && p.func_70694_bm().func_77973_b() == ModItems.compoundBow && t == QuiverHelper.getEquippedQuiver(p)),
   AMMO_BAG(7500543, (p, t) -> p.func_70694_bm() != null && p.func_70694_bm().func_77973_b() instanceof IGun && t == InventoryAmmoBag.getEquipped(p));

   private static final Minecraft MC = Minecraft.func_71410_x();
   private final BiPredicate<EntityPlayer, ItemStack> predicate;
   private final int highlightColor;

   RenderItemHighlighted(int color, BiPredicate<EntityPlayer, ItemStack> pred) {
      this.highlightColor = color;
      this.predicate = pred;
   }

   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return type == ItemRenderType.INVENTORY && this.predicate.test(MC.field_71439_g, stack);
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      Tessellator tessellator = Tessellator.field_78398_a;
      RenderItem renderItem = RenderItem.getInstance();
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      SHRenderHelper.setGlColor(this.highlightColor, 0.4F);
      tessellator.func_78382_b();
      tessellator.func_78377_a(0.0, 16.0, renderItem.field_77023_b);
      tessellator.func_78377_a(16.0, 16.0, renderItem.field_77023_b);
      tessellator.func_78377_a(16.0, 0.0, renderItem.field_77023_b);
      tessellator.func_78377_a(0.0, 0.0, renderItem.field_77023_b);
      tessellator.func_78381_a();
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      renderItem.renderItemIntoGUI(MC.field_71466_p, MC.func_110434_K(), item, 0, 0, true);
   }
}
