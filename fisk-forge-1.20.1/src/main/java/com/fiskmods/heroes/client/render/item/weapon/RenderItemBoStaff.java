package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelBoStaff;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemBoStaff implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/bo_staff.png");
   private static final ModelBoStaff MODEL = new ModelBoStaff();

   RenderItemBoStaff() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.EQUIPPED || type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = null;
      float f = 1.0F;
      if (data.length > 1 && data[1] instanceof LivingEntity) {
         entity = (LivingEntity)data[1];
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glTranslatef(0.9F, 0.4F, 0.25F);
         GL11.glRotatef(70.0F, 0.0F, 1.0F, 0.0F);
         if (entity != null) {
            float swing = entity.getSwingProgress(ClientRenderHandler.renderTick);
            float f1 = Mth.sin((float)(swing * Math.PI));
            if (swing > 0.0F) {
               GL11.glRotatef(-90.0F * f1, 0.0F, 0.0F, 1.0F);
            }
         }

         float scale = 1.25F;
         GL11.glScalef(scale, -scale, -scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-70.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.9F, 0.9F);
         if (entity != null) {
            float swing = entity.getSwingProgress(ClientRenderHandler.renderTick);
            float f1 = Mth.sin((float)(swing * Math.PI));
            if (swing > 0.0F) {
               GL11.glRotatef(-20.0F * f1, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(40.0F * f1, 0.0F, 0.0F, 1.0F);
            }
         }

         float scale = 2.25F;
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 1.8F;
         entity = Minecraft.getMinecraft().thePlayer;
         f = 0.0F;
         GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-40.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-25.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, -scale, -scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      }

      render(stack, entity, f);
   }

   public static void render(ItemStack stack, Entity entity, float f) {
      LiveryRenderer.render(entity, stack, "BO_STAFF", () -> {
         MODEL.render(f);
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         MODEL.render(f);
         GL11.glPopMatrix();
      }, TEXTURE);
   }
}
