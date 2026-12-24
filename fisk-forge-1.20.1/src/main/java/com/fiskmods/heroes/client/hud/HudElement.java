package com.fiskmods.heroes.client.hud;

import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public abstract class HudElement extends Gui {
   public static final ResourceLocation ICONS = new ResourceLocation("fiskheroes", "textures/gui/icons.png");
   public static final ResourceLocation WIDGETS = new ResourceLocation("fiskheroes", "textures/gui/widgets.png");
   protected final Minecraft mc;
   private static boolean alphaEnabled = false;

   public HudElement(Minecraft mc) {
      this.mc = mc;
   }

   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      return true;
   }

   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
   }

   public void tick() {
   }

   public void keyPress() {
   }

   protected void setupAlpha() {
      if (!alphaEnabled) {
         alphaEnabled = true;
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         GL11.glAlphaFunc(516, 0.003921569F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      }
   }

   protected void finishAlpha() {
      if (alphaEnabled) {
         alphaEnabled = false;
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3042);
      }
   }
}
