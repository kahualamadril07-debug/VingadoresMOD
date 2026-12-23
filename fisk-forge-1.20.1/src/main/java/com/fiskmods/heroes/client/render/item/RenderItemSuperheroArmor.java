package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemSuperheroArmor implements IItemRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();
   private final RenderItem renderItem = RenderItem.getInstance();

   RenderItemSuperheroArmor() {
   }

   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      HeroIteration iter;
      return type == ItemRenderType.INVENTORY
         && (iter = ItemHeroArmor.get(stack)) != null
         && ItemHeroArmor.isSurvival(stack)
         && !FabricatorData.get(this.mc.thePlayer).isUnlocked(iter.hero);
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      float gs = 0.35F;
      GL11.glColor4f(gs, gs, gs, 1.0F);
      this.renderItem.renderWithColor = false;
      this.renderItem.renderItemIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), stack, 0, 0, true);
      this.renderItem.renderWithColor = true;
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 0.75F, 0.4F, 1.0F);
      this.mc.getTextureManager().bindTexture(HudElement.WIDGETS);
      this.drawTexturedModalRect(9, 0, 36, 42, 7, 7, this.renderItem.zLevel + 300.0F);
      GL11.glEnable(2929);
      GL11.glEnable(2896);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, float zLevel) {
      float f = 0.00390625F;
      float f1 = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x + 0, y + h, zLevel, (u + 0) * f, (v + h) * f1);
      tessellator.addVertexWithUV(x + w, y + h, zLevel, (u + w) * f, (v + h) * f1);
      tessellator.addVertexWithUV(x + w, y + 0, zLevel, (u + w) * f, (v + 0) * f1);
      tessellator.addVertexWithUV(x + 0, y + 0, zLevel, (u + 0) * f, (v + 0) * f1);
      tessellator.draw();
   }
}
