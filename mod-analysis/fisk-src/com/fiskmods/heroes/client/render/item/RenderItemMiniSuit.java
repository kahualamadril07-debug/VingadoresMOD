package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemMiniSuit implements IItemRenderer {
   INSTANCE;

   RenderItemMiniSuit() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.7F, 0.4F, 0.2F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(210.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         float scale = 0.3F;
         GL11.glScalef(scale, scale, scale);
         render(item);
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glPushMatrix();
         GL11.glRotatef(192.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-11.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(-0.45F, -0.15F, 0.025F);
         float scale = 0.2F;
         GL11.glScalef(scale, scale, scale);
         render(item);
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.INVENTORY) {
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-8.0F, 8.0F, 0.0F);
         float scale = 7.5F;
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
         GL11.glDisable(2884);
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         render(item);
         GL11.glDisable(3008);
         GL11.glDisable(3042);
         GL11.glEnable(32826);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.1F, 0.0F);
         float scale = 0.2F;
         GL11.glScalef(scale, -scale, -scale);
         render(item);
         GL11.glPopMatrix();
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render(item);
      }
   }

   public static void render(ItemStack stack) {
      if (stack.func_77942_o()) {
         ItemStack[] armorFromNBT = null;
         if (stack.func_77942_o() && stack.func_77978_p().func_150297_b("Suit", 8)) {
            HeroIteration iter = ItemFlashRing.getContainedHero(stack);
            if (iter != null) {
               armorFromNBT = iter.createArmorStacks();
            }
         } else {
            armorFromNBT = ItemFlashRing.getArmorFromNBT(stack);
         }

         if (armorFromNBT != null) {
            HeroIteration iter = null;

            for (int i = 0; i < armorFromNBT.length; i++) {
               ClientRenderHandler.fakePlayer.field_71071_by.field_70460_b[i] = armorFromNBT[3 - i];
               if (iter == null) {
                  iter = HeroTracker.getHeroIterFromArmor(stack);
               }
            }

            ClientRenderHandler.fakePlayer.setup(HeroTracker.getHeroIterFromArmor(stack), DisplayEntity.Type.MINI_SUIT_ITEM);
            GL11.glEnable(2903);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 1.4F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            RenderManager.field_78727_a.field_78735_i = 180.0F;
            RenderManager.field_78727_a.func_147940_a(ClientRenderHandler.fakePlayer, 0.0, 0.0, 0.0, 0.0F, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
            OpenGlHelper.func_77473_a(OpenGlHelper.field_77476_b);
            GL11.glDisable(3553);
            OpenGlHelper.func_77473_a(OpenGlHelper.field_77478_a);
         }
      }
   }
}
