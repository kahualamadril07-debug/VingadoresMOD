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
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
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
      Minecraft mc = Minecraft.func_71410_x();
      float scale = 0.0625F;
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         RenderPlayer render = (RenderPlayer)RenderManager.field_78727_a.func_78713_a(mc.field_71439_g);
         float partialTicks = ClientRenderHandler.renderTick;
         float pitch = mc.field_71439_g.field_70127_C + (mc.field_71439_g.field_70125_A - mc.field_71439_g.field_70127_C) * partialTicks;
         float swing = mc.field_71439_g.func_70678_g(partialTicks);
         float f = 1.6F;
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(-f - 1.0F, 0.8F, f - 1.0F);
         GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(4.0F, 4.0F, 4.0F);
         GL11.glTranslatef(
            -MathHelper.func_76126_a(MathHelper.func_76129_c(swing) * (float) Math.PI) * 0.4F,
            MathHelper.func_76126_a(MathHelper.func_76129_c(swing) * (float) Math.PI * 2.0F) * 0.2F,
            -MathHelper.func_76126_a(swing * (float) Math.PI) * 0.2F
         );
         swing = 1.0F - pitch / 45.0F + 0.1F;
         if (swing < 0.0F) {
            swing = 0.0F;
         }

         if (swing > 1.0F) {
            swing = 1.0F;
         }

         swing = -MathHelper.func_76134_b(swing * (float) Math.PI) * 0.5F + 0.5F;
         GL11.glTranslatef(0.0F, -swing * 0.5F + 0.04F, -0.72F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(swing * -85.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.225F, 0.3F, 0.0F);
         GL11.glEnable(32826);
         mc.func_110434_K().func_110577_a(mc.field_71439_g.func_110306_p());

         for (int i = 0; i < 2; i++) {
            int j = i * 2 - 1;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -0.65F, 1.225F * j);
            GL11.glRotatef(-45 * j, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-65 * j, 0.0F, 1.0F, 0.0F);
            render.func_82441_a(mc.field_71439_g);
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
      mc.func_110434_K().func_110577_a(this.texture[GameboiiColor.get(item).ordinal()]);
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
            mc.field_71466_p.func_78276_b("Z", 0, 0, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.x());
            mc.field_71466_p.func_78276_b("X", 15, 15, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.c());
            mc.field_71466_p.func_78276_b("C", 15, -15, -1);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, -max * GameboiiButtons.v());
            mc.field_71466_p.func_78276_b("V", 30, 0, -1);
            GL11.glPopMatrix();
         } else {
            mc.field_71466_p.func_78276_b("Z", 0, 0, -1);
            mc.field_71466_p.func_78276_b("X", 15, 15, -1);
            mc.field_71466_p.func_78276_b("C", 15, -15, -1);
            mc.field_71466_p.func_78276_b("V", 30, 0, -1);
         }

         GL11.glPopMatrix();
      }

      if (data.length > 1 && data[1] == mc.field_71439_g && mc.field_71462_r instanceof GuiGameboii) {
         IGame game = ((GuiGameboii)mc.field_71462_r).game;
         scale = 16.0F;
         this.model.screen.func_78794_c(1.0F);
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
