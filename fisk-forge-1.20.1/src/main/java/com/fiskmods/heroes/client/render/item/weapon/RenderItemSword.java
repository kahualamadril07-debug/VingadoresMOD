package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelChokuto;
import com.fiskmods.heroes.client.model.item.ModelKatana;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.util.SHEnumHelper;
import java.util.Locale;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemSword implements IDualItemRenderer {
   KATANA("KATANA", new ModelKatana()::render),
   CHOKUTO("CHOKUTO", new ModelChokuto()::render);

   private final String livery;
   private final ResourceLocation texture;
   private final Runnable renderFunc;

   RenderItemSword(String livery, Runnable render) {
      this.livery = livery;
      this.texture = new ResourceLocation("fiskheroes", "textures/models/" + this.name().toLowerCase(Locale.ROOT) + ".png");
      this.renderFunc = render;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY;
   }

   @Override
   public void renderItem(ItemRenderType type, ItemStack stack, LivingEntity entity, boolean mirrored, float m, Object... data) {
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glRotatef(m * 80.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(150.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(m * -10.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(m * 0.1F, -0.03125F, -0.725F);
         if (entity instanceof Player && ((Player)entity).isUsingItem()) {
            GL11.glTranslatef(m * 0.3F, 0.1F, 0.0F);
         }

         float scale = 0.6F;
         GL11.glScalef(scale, scale, scale);
         this.render(stack, entity);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(m * 85.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(150.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(m * -2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(m * 0.0625F, -0.05F, -0.725F);
         if (entity instanceof Player && ((Player)entity).isUsingItem()) {
            GL11.glTranslatef(m * 0.05F, 0.1F, 0.0F);
            GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
         }

         float scale = 0.65F;
         GL11.glScalef(scale, scale, scale);
         this.render(stack, entity);
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         this.render(stack, entity);
      } else {
         boolean dual = IDualItem.test(stack);
         if (type == ItemRenderType.INVENTORY) {
            float scale = 8.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(5.0F, 10.5F, 0.0F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-42.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glScalef(scale, scale, scale);
            this.render(stack, entity);
            GL11.glPopMatrix();
            if (dual) {
               GL11.glTranslatef(11.0F, 10.5F, 0.0F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-42.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
               GL11.glScalef(scale, scale, scale);
               this.render(stack, entity);
            }
         } else if (type == ItemRenderType.ENTITY) {
            if (dual) {
               GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, -0.35F, 0.15F);
               GL11.glScalef(1.0F, -1.0F, -1.0F);
               this.render(stack, entity);
               GL11.glTranslatef(0.0F, 0.0F, 0.3F);
               this.render(stack, entity);
            } else {
               GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, -0.35F, 0.0F);
               GL11.glScalef(1.0F, -1.0F, -1.0F);
               this.render(stack, entity);
            }
         }
      }
   }

   public void render(ItemStack stack, Entity entity) {
      GL11.glDisable(2884);
      LiveryRenderer.render(entity, stack, this.livery, this.renderFunc, this.texture);
      GL11.glEnable(2884);
   }
}
