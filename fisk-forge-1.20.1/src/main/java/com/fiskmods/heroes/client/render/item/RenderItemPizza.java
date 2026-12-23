package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.tile.RenderPizza;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemPizza implements IItemRenderer {
   INSTANCE;

   RenderItemPizza() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return type != ItemRenderType.INVENTORY;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (type == ItemRenderType.ENTITY) {
         float scale = 1.2F;
         GL11.glTranslatef(0.0F, -0.25F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else {
         if (type == ItemRenderType.EQUIPPED) {
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-70.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.825F, 1.0F);
            float scale = 2.0F;
            GL11.glScalef(scale, scale, scale);
         } else {
            float scale = 1.5F;
            GL11.glTranslatef(0.5F, 0.75F, 0.5F);
            GL11.glScalef(scale, scale, scale);
         }

         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(RenderPizza.TEXTURE);
      RenderPizza.MODEL.render(0, 0.0625F);
   }
}
