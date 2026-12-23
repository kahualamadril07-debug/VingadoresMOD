package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementPowerIcons extends HudElement {
   public static final int ICON_X = 0;
   public static final int ICON_Y = 29;
   public static int yPos;
   public static int xPos;

   public HudElementPowerIcons(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
      List<Modifier> activeAbilities = new ArrayList<>();
      xPos = SHClientConfig.hudAlign.left ? 0 : width;
      yPos = SHClientConfig.hudAlign.top ? 0 : height;
      if (iter != null) {
         UnmodifiableIterator size = iter.hero.getModifiers().iterator();

         while (size.hasNext()) {
            Modifier modifier = (Modifier)size.next();
            if (modifier.getIcon() != null && modifier.getIcon().predicate.test(this.mc.thePlayer)) {
               activeAbilities.add(modifier);
            }
         }

         this.setupAlpha();
         this.mc.getTextureManager().bindTexture(ICONS);
         int sizex = activeAbilities.size();
         if (sizex > 0) {
            yPos = yPos + (SHClientConfig.hudAlign.top ? 0 : -22);
            GL11.glDisable(3553);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
            this.drawTexturedModalRect(
               xPos - (SHClientConfig.hudAlign.left ? 0 : sizex * 22 + 1), yPos - (SHClientConfig.hudAlign.top ? 0 : 1), 0, 0, sizex * 22 + 1, 23
            );
            GL11.glEnable(3553);
         } else {
            yPos = yPos + (SHClientConfig.hudAlign.top ? 5 : -5);
         }

         for (int i = 0; i < sizex; i++) {
            Modifier modifier = activeAbilities.get(i);
            int x1 = xPos + (SHClientConfig.hudAlign.left ? (sizex - 1) * 22 : -22) - i * 22;
            int y1 = yPos;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(ICONS);
            this.drawTexturedModalRect(x1, y1, sizex > 2 ? (i == sizex - 1 ? 22 : (i == 0 ? 66 : 44)) : (sizex == 2 ? (i == 0 ? 66 : 22) : 0), 234, 22, 22);
            boolean flag = modifier.isActive(this.mc.thePlayer);
            if (!flag) {
               GL11.glColor4f(1.0F, 0.25F, 0.25F, 1.0F);
            }

            this.drawTexturedModalRect(x1 + 2, y1 + 2, 0 + modifier.getIcon().x * 18, 29 + modifier.getIcon().y * 18, 18, 18);
            if (!flag) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               this.drawTexturedModalRect(x1 + 2, y1 + 2, 0, 29, 18, 18);
            }
         }

         if (sizex > 0) {
            yPos = yPos + (SHClientConfig.hudAlign.top ? 28 : -5);
         }
      } else {
         yPos = yPos + (SHClientConfig.hudAlign.top ? 5 : -5);
      }

      this.finishAlpha();
      return true;
   }

   public void drawBox(int x, int y, int width) {
      int u = 89;
      int v = 252;
      int height = 4;
      if (!SHClientConfig.hudAlign.left) {
         x -= width + 2;
      }

      this.drawTexturedModalRect(x, y, 88, 252, 1, 4);
      this.drawTexturedModalRect(x + width + 1, y, 90, 252, 1, 4);
      float f = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x + 1, y + height, this.zLevel, u * f, (v + height) * f);
      tessellator.addVertexWithUV(x + 1 + width, y + height, this.zLevel, u * f, (v + height) * f);
      tessellator.addVertexWithUV(x + 1 + width, y, this.zLevel, u * f, v * f);
      tessellator.addVertexWithUV(x + 1, y, this.zLevel, u * f, v * f);
      tessellator.draw();
   }
}
