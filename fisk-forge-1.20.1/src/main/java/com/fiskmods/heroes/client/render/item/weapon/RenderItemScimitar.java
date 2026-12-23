package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelScimitar;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemScimitar implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/scimitar.png");
   private static final ModelScimitar MODEL = new ModelScimitar();

   RenderItemScimitar() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = null;
      if (data.length > 1 && data[1] instanceof LivingEntity) {
         entity = (LivingEntity)data[1];
      } else if (type == ItemRenderType.INVENTORY) {
         entity = Minecraft.getMinecraft().thePlayer;
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glRotatef(80.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(150.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-10.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.1F, -0.03125F, -0.775F);
         if (entity instanceof Player && ((Player)entity).isUsingItem()) {
            GL11.glTranslatef(0.3F, 0.1F, 0.0F);
         }

         float scale = 0.7F;
         GL11.glScalef(scale, scale, scale);
         this.render(stack, entity);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(85.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(150.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0625F, -0.05F, -0.725F);
         if (entity instanceof Player && ((Player)entity).isUsingItem()) {
            GL11.glTranslatef(0.05F, 0.1F, 0.0F);
            GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
         }

         float scale = 0.75F;
         GL11.glScalef(scale, scale, scale);
         this.render(stack, entity);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 10.0F;
         GL11.glTranslatef(4.5F, 10.5F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-42.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
         this.render(stack, entity);
      } else if (type == ItemRenderType.ENTITY) {
         float scale = 1.2F;
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, -0.35F, 0.0F);
         GL11.glScalef(scale, -scale, -scale);
         this.render(stack, entity);
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         this.render(stack, entity);
      }
   }

   public void render(ItemStack stack, Entity entity) {
      GL11.glDisable(2884);
      LiveryRenderer.render(entity, stack, "SCIMITAR", MODEL::render, TEXTURE);
      GL11.glEnable(2884);
   }
}
