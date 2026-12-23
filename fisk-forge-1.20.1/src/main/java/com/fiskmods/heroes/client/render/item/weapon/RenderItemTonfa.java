package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.item.ModelTonfa;
import com.fiskmods.heroes.common.data.type.TonfaState;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemTonfa implements IDualItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tonfa.png");
   private static final ModelTonfa MODEL = new ModelTonfa();

   RenderItemTonfa() {
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   @Override
   public void renderItem(ItemRenderType type, ItemStack stack, LivingEntity entity, boolean mirrored, float m, Object... data) {
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         float rot = 1.0F;
         GL11.glRotatef(m * 85.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(150.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(m * -2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(m * 0.05F, 0.1F, -0.75F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         if (entity != null) {
            float f = mirrored ? SHRenderHooks.getSwingProgress(entity, ClientRenderHandler.renderTick) : entity.getSwingProgress(ClientRenderHandler.renderTick);
            if (f == 0.0F && (mirrored ? !Vars.IS_SWING_IN_PROGRESS.get(entity) : !entity.isSwingInProgress)) {
               f = 1.0F;
            }

            f = Math.min(f * 1.5F, 1.0F);
            if ((mirrored ? TonfaState.LEFT : TonfaState.RIGHT).get(entity)) {
               f--;
            }

            rot += f * 180.0F;
         }

         GL11.glRotatef(-m * rot, 0.0F, 1.0F, 0.0F);
         float scale = 1.4F;
         GL11.glScalef(scale, scale, scale);
         render(stack, entity);
      } else if (type == ItemRenderType.EQUIPPED) {
         float rot = 1.0F;
         GL11.glRotatef(m * 85.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(142.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(m * -2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(m * 0.05F, 0.4F, -0.725F);
         if (entity != null) {
            float f = mirrored ? SHRenderHooks.getSwingProgress(entity, ClientRenderHandler.renderTick) : entity.getSwingProgress(ClientRenderHandler.renderTick);
            if (f == 0.0F && (mirrored ? !Vars.IS_SWING_IN_PROGRESS.get(entity) : !entity.isSwingInProgress)) {
               f = 1.0F;
            }

            f = Math.min(f * 1.5F, 1.0F);
            if ((mirrored ? TonfaState.LEFT : TonfaState.RIGHT).get(entity)) {
               f--;
            }

            rot += f * 180.0F;
         }

         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-m * rot, 0.0F, 1.0F, 0.0F);
         float scale = 1.2F;
         GL11.glScalef(-scale, -scale, -scale);
         render(stack, entity);
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render(stack, entity);
      } else {
         boolean dual = IDualItem.test(stack);
         if (type == ItemRenderType.INVENTORY) {
            if (dual) {
               float scale = 1.7F;
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glTranslatef(0.0F, -0.05F, -0.2F);
               GL11.glPushMatrix();
               GL11.glTranslatef(0.4F, 0.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
               GL11.glPopMatrix();
               GL11.glTranslatef(-0.4F, 0.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
            } else {
               float scale = 2.2F;
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glTranslatef(0.0F, -0.1F, -0.25F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
            }
         } else if (type == ItemRenderType.ENTITY) {
            float scale = 1.8F;
            if (dual) {
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glPushMatrix();
               GL11.glTranslatef(0.25F, 0.0F, -0.2F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
               GL11.glPopMatrix();
               GL11.glTranslatef(-0.25F, 0.0F, -0.2F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
            } else {
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glTranslatef(0.0F, 0.0F, -0.2F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity);
            }
         }
      }
   }

   public static void render(ItemStack stack, Entity entity) {
      LiveryRenderer.render(entity, stack, "TONFA", MODEL::render, TEXTURE);
   }
}
