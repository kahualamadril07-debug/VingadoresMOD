package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.tile.RenderPizzaBox;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemPizzaBox implements IItemRenderer {
   INSTANCE;

   RenderItemPizzaBox() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (type == ItemRenderType.ENTITY || type == ItemRenderType.INVENTORY) {
         float scale = 1.2F;
         GL11.glTranslatef(0.0F, -0.25F, 0.0F);
         GL11.glScalef(-scale, -scale, scale);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         if (item.stackSize > 1) {
            GL11.glRotatef(-60.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(-0.25F, -0.7F, 1.0F);
         } else {
            GL11.glRotatef(-70.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(-0.25F, -0.825F, 1.0F);
         }

         float scale = 2.0F;
         GL11.glScalef(-scale, -scale, scale);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      } else {
         float scale = 1.5F;
         GL11.glTranslatef(0.5F, 0.65F, 0.5F);
         GL11.glScalef(-scale, -scale, scale);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      }

      Random rand = new Random(item.hashCode());
      boolean flag = item.getMetadata() > 7;
      boolean stack = type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
      float open = type == ItemRenderType.INVENTORY ? 0.25F : 0.125F;
      int i = 1;
      GL11.glEnable(2884);
      Minecraft.getMinecraft().getTextureManager().bindTexture(RenderPizzaBox.TEXTURE);
      RenderPizzaBox.MODEL.render(!flag || stack && i != item.stackSize ? 0.0F : open, 0.0625F);
      if (stack) {
         i++;

         while (i <= item.stackSize) {
            GL11.glTranslatef(0.0F, -0.125F - (flag && i == item.stackSize ? 0.001F : 0.0F), 0.0F);
            if (flag) {
               GL11.glRotatef((rand.nextFloat() * 2.0F - 1.0F) * 10.0F, 0.0F, 1.0F, 0.0F);
            }

            RenderPizzaBox.MODEL.render(flag && i == item.stackSize ? open : 0.0F, 0.0625F);
            i++;
         }
      }

      GL11.glDisable(2884);
   }
}
