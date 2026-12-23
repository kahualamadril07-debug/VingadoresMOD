package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelTachyonPrototype;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemTachyonPrototype implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tachyon_device_rf.png");
   private static final ModelTachyonPrototype MODEL = new ModelTachyonPrototype();

   RenderItemTachyonPrototype() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.7F, 0.5F, 0.1F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(210.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         float scale = 1.5F;
         GL11.glScalef(scale, scale, scale);
         render();
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glPushMatrix();
         GL11.glRotatef(190.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-15.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(-0.425F, 0.25F, -0.15F);
         float scale = 1.5F;
         GL11.glScalef(scale, scale, scale);
         render();
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.INVENTORY) {
         GL11.glPushMatrix();
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.0F, 0.0F);
         float scale = 2.75F;
         GL11.glScalef(scale, -scale, -scale);
         render();
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.0F, 0.075F);
         float scale = 1.5F;
         GL11.glScalef(scale, -scale, -scale);
         render();
         GL11.glPopMatrix();
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render();
      }
   }

   public static void render() {
      Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
      MODEL.render();
   }
}
