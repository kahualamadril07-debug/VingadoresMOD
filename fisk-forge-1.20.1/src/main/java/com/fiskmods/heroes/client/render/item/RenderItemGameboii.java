package com.fiskmods.heroes.client.render.item;

import com.fiskmods.gameboii.IGame;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.client.model.item.ModelGameboii;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.gameboii.GameboiiButtons;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemGameboii implements IItemRenderer {
   INSTANCE;

   private final ResourceLocation[] texture;
   private final ModelGameboii model = new ModelGameboii();

   RenderItemGameboii() {
      this.texture = new ResourceLocation[GameboiiColor.values().length];

      for (int i = 0; i < this.texture.length; i++) {
         this.texture[i] = new ResourceLocation(
            "fiskheroes", "textures/models/gameboii/gameboii_" + GameboiiColor.get(i).name().toLowerCase(Locale.ROOT) + ".png"
         );
      }
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.EQUIPPED || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      Minecraft mc = Minecraft.getMinecraft();
      float scale = 0.0625F;
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         RenderPlayer render = (RenderPlayer)RenderManager.instance.getEntityRenderObject(mc.thePlayer);
         float partialTicks = ClientRenderHandler.renderTick;
         float pitch = mc.thePlayer.prevRotationPitch + (mc.thePlayer.rotationPitch - mc.thePlayer.prevRotationPitch) * partialTicks;
         float swing = mc.thePlayer.getSwingProgress(partialTicks);
         float f = 1.6F;
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(-f - 1.0F, 0.8F, f - 1.0F);
         GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(4.0F, 4.0F, 4.0F);
         GL11.glTranslatef(
            -Mth.sin(Mth.sqrt_float(swing) * (float) Math.PI) * 0.4F,
            Mth.sin(Mth.sqrt_float(swing) * (float) Math.PI * 2.0F) * 0.2F,
            -Mth.sin(swing * (float) Math.PI) * 0.2F
         );
         swing = 1.0F - pitch / 45.0F + 0.1F;
         if (swing < 0.0F) {
            swing = 0.0F;
         }

         if (swing > 1.0F) {
            swing = 1.0F;
         }

         swing = -Mth.cos(swing * (float) Math.PI) * 0.5F + 0.5F;
         GL11.glTranslatef(0.0F, -swing * 0.5F + 0.04F, -0.72F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(swing * -85.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.225F, 0.3F, 0.0F);
         GL11.glEnable(32826);
         mc.getTextureManager().bindTexture(mc.thePlayer.getLocationSkin());

         for (int i = 0; i < 2; i++) {
            int j = i * 2 - 1;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -0.65F, 1.225F * j);
            GL11.glRotatef(-45 * j, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-65 * j, 0.0F, 1.0F, 0.0F);
            render.renderFirstPersonArm(mc.thePlayer);
            GL11.glPopMatrix();
         }

         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.175F, 0.15F);
         scale *= 0.625F;
      }

      GL11.glPushMatrix();
      if (type == ItemRenderType.INVENTORY) {
         scale *= -9.0F;
         GL11.glTranslatef(8.0F, 7.5F, 0.0F);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-0.2F, 0.0F, 1.1F);
         GL11.glRotatef(-70.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(100.0F, 0.0F, 1.0F, 0.0F);
      } else if (type == ItemRenderType.ENTITY) {
         scale *= 0.5F;
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.05F, -0.05F);
      }

      GL11.glScalef(-scale, -scale, scale);
      mc.getTextureManager().bindTexture(this.texture[GameboiiColor.get(item).ordinal()]);
      this.model.render(1.0F, SHClientConfig.gameboiiAnimations && type == ItemRenderType.EQUIPPED_FIRST_PERSON);
      if (type != ItemRenderType.INVENTORY) {
         scale = 0.1F;
         GL11.glPushMatrix();
         GL11.glTranslatef(8.75F, 0.65F, -0.86F);
         GL11.glScalef(-scale, -scale, -scale);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         if (SHClientConfig.gameboiiAnimations && type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            float max = 0.2F / scale;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.z());
            mc.fontRendererObj.drawString("Z", 0, 0, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.x());
            mc.fontRendererObj.drawString("X", 15, 15, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.c());
            mc.fontRendererObj.drawString("C", 15, -15, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.v());
            mc.fontRendererObj.drawString("V", 30, 0, -1);
            GL11.glPopMatrix();
         } else {
            mc.fontRendererObj.drawString("Z", 0, 0, -1);
            mc.fontRendererObj.drawString("X", 15, 15, -1);
            mc.fontRendererObj.drawString("C", 15, -15, -1);
            mc.fontRendererObj.drawString("V", 30, 0, -1);
         }

         GL11.glPopMatrix();
      }

      if (data.length > 1 && data[1] == mc.thePlayer && mc.currentScreen instanceof GuiGameboii) {
         IGame game = ((GuiGameboii)mc.currentScreen).game;
         scale = 16.0F;
         this.model.screen.postRender(1.0F);
         GL11.glScalef(scale, scale, scale);
         GL11.glDisable(2896);
         SHRenderHelper.setLighting(15728880);
         game.draw(ClientRenderHandler.renderTick);
         SHRenderHelper.resetLighting();
         GL11.glEnable(2896);
      }

      GL11.glPopMatrix();
   }
}
