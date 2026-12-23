package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelGrapplingGun;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemGrapplingGun implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/grappling_gun.png");
   private static final ModelGrapplingGun MODEL = new ModelGrapplingGun();

   RenderItemGrapplingGun() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = null;
      if (data.length > 1 && data[1] instanceof LivingEntity) {
         entity = (LivingEntity)data[1];
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         float scale = 1.5F;
         GL11.glTranslatef(0.9F, 0.4F, 0.25F);
         GL11.glRotatef(70.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glScalef(scale, -scale, -scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         float scale = 1.5F;
         GL11.glTranslatef(0.425F, 0.125F, 0.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-13.0F, 0.0F, 0.0F, 1.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 1.7F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glTranslatef(0.0F, -0.2F, -0.2F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glTranslatef(0.0F, 0.0F, -0.1F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      }

      render(stack, entity);
   }

   public static void render(ItemStack stack, Entity entity) {
      LiveryRenderer.render(entity, stack, "GRAPPLING_GUN", MODEL::render, TEXTURE);
   }
}
