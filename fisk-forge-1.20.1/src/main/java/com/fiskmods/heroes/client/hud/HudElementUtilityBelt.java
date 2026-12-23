package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEquipmentWheel;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierEquipment;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementUtilityBelt extends HudElement {
   private float scroll;
   private float prevScroll;
   private float[] highlight;
   private float[] prevHighlight;

   public HudElementUtilityBelt(Minecraft mc) {
      super(mc);
   }

   @Override
   public void updateTick() {
      this.prevScroll = this.scroll;
      if (this.highlight != null) {
         System.arraycopy(this.highlight, 0, this.prevHighlight, 0, this.highlight.length);
      }

      HeroIteration iter;
      if (Modifier.EQUIPMENT.test(this.mc.thePlayer, iter = HeroTracker.iter(this.mc.thePlayer))) {
         EquipmentSet set = EquipmentSet.get(this.mc.thePlayer, iter.hero);
         int slot = Vars.UTILITY_BELT_TYPE.get(this.mc.thePlayer);
         float angleIncr = 360.0F / set.size();
         float target = slot * angleIncr;
         if (set.size() > 1) {
            if (slot == 0 && ModifierEquipment.scrollDirection > 0 && Math.abs(this.scroll - (set.size() - 1) * angleIncr) < angleIncr) {
               this.scroll -= 360.0F;
               this.prevScroll = this.scroll;
            } else if (slot == set.size() - 1 && this.scroll < angleIncr && ModifierEquipment.scrollDirection < 0) {
               this.scroll += 360.0F;
               this.prevScroll = this.scroll;
            }
         }

         this.scroll = this.scroll - (this.scroll - target) / 4.0F;
         if (this.highlight == null || this.highlight.length != set.size()) {
            this.highlight = new float[set.size()];
            this.prevHighlight = new float[set.size()];
         }

         if (this.highlight != null) {
            for (int i = 0; i < this.highlight.length; i++) {
               this.highlight[i] = this.highlight[i] - (this.highlight[i] - (i == slot ? 1 : 0)) / 4.0F;
            }
         }
      }
   }

   public float getHighlight(EquipmentSet set, int i) {
      return this.highlight != null && this.highlight.length == set.size() ? SHRenderHelper.interpolate(this.highlight[i], this.prevHighlight[i]) : 0.0F;
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         int slot = Vars.UTILITY_BELT_TYPE.get(this.mc.thePlayer);
         HeroIteration iter;
         if ((slot >= 0 || ModifierEquipment.beltTimer > 0.0F || ModifierEquipment.prevBeltTimer > 0.0F)
            && (iter = HeroTracker.iter(this.mc.thePlayer)) != null
            && Modifier.EQUIPMENT.test(this.mc.thePlayer, iter)) {
            ItemStack stack = this.mc.thePlayer.getHeldItem();
            if (stack != null && stack.getItem() instanceof IGun) {
               return;
            }

            Vec3 color = AbstractRenderPropColor.get(iter, this.mc.thePlayer, RenderPropEquipmentWheel.class, SHRenderHelper.BLACK);
            EquipmentSet set = EquipmentSet.get(this.mc.thePlayer, iter.hero);
            float timer = SHRenderHelper.interpolate(ModifierEquipment.beltTimer, ModifierEquipment.prevBeltTimer);
            if (timer > 0.0F) {
               float angleIncr = 360.0F / set.size();
               float offset = 90.0F - angleIncr / 2.0F - SHRenderHelper.interpolate(this.scroll, this.prevScroll);
               float radius = 80.0F * timer;
               GL11.glPushMatrix();
               GL11.glDisable(3553);
               GL11.glShadeModel(7425);
               GL11.glTranslatef(width / 2, height / 2 + 30, 0.0F);
               GL11.glRotatef(80.0F, 1.0F, 0.0F, 0.0F);
               this.setupAlpha();

               for (int i = 0; i < set.size(); i++) {
                  float hl = this.getHighlight(set, i);
                  float[] r = new float[]{0.0F, radius};
                  r[0] = r[1] * 0.5F;
                  SHRenderHelper.setGlColor(SHRenderHelper.fade(SHRenderHelper.BLACK, color, hl), 0.15F + hl * 0.4F);
                  GL11.glBegin(7);

                  for (float f = angleIncr; f > 0.0F; f--) {
                     float rad0 = (float)Math.toRadians(offset + f + i * angleIncr - 1.0F);
                     float rad1 = (float)Math.toRadians(offset + f + i * angleIncr);
                     GL11.glVertex2f(Mth.cos(rad1) * r[0], Mth.sin(rad1) * r[0]);
                     GL11.glVertex2f(Mth.cos(rad1) * r[1], Mth.sin(rad1) * r[1]);
                     GL11.glVertex2f(Mth.cos(rad0) * r[1], Mth.sin(rad0) * r[1]);
                     GL11.glVertex2f(Mth.cos(rad0) * r[0], Mth.sin(rad0) * r[0]);
                  }

                  GL11.glEnd();
               }

               GL11.glShadeModel(7424);
               GL11.glEnable(3553);

               for (int i = 0; i < set.size(); i++) {
                  Equipment entry = set.get(i);
                  float hl = this.getHighlight(set, i);
                  float scale = (0.75F + hl * 0.25F) * timer;
                  int opacity = Math.round(255.0F * hl * timer);

                  for (float f = angleIncr; f > 0.0F; f--) {
                     float angle = (float)Math.toRadians(offset + f + i * angleIncr);
                     if (f == (int)(angleIncr / 2.0F)) {
                        double xPos = Mth.cos(angle) * radius;
                        double yPos = Mth.sin(angle) * radius;
                        int x = (int)(xPos * 0.75);
                        int y = (int)(yPos * 0.75);
                        GL11.glPushMatrix();
                        GL11.glTranslatef(x, y, 0.0F);
                        GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
                        GL11.glTranslatef(0.0F, -hl * 4.0F, 300.0F);
                        if (opacity > 3) {
                           this.drawCenteredString(this.mc.fontRendererObj, entry.equipmentType.getLocalizedName(), 0, 10, 16777215 | opacity << 24);
                        }

                        GL11.glScalef(scale, scale, scale);
                        GL11.glPushMatrix();
                        GL11.glScalef(2.0F, 2.0F, 2.0F);
                        GL11.glTranslatef(0.0F, -hl * 5.0F, 0.0F);
                        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F + hl * 0.7F);
                        this.mc.getTextureManager().bindTexture(ICONS);
                        this.drawTexturedModalRect(-9, -11, 0 + entry.equipmentType.ordinal * 18, 65, 18, 18);
                        GL11.glPopMatrix();
                        GL11.glTranslatef(0.0F, 4.0F - hl * 8.0F, 0.0F);
                        GL11.glDisable(3553);
                        GL11.glColor4f(0.0F, 0.0F, 0.0F, hl * timer);
                        this.drawTexturedModalRect(-18, 8, 0, 0, 36, 2);
                        float c = 1.0F - entry.getRenderCooldown();
                        if (c > 0.0F) {
                           GL11.glColor4f(1.0F, 1.0F, 1.0F, hl * timer);
                           this.drawTexturedModalRect(-18, 8, 0, 0, (int)(c * 36.0F), 2);
                        }

                        GL11.glEnable(3553);
                        if (opacity > 3) {
                           String s = (entry.usesRemaining <= 0 ? EnumChatFormatting.RED.toString() : "") + entry.usesRemaining;
                           this.drawString(this.mc.fontRendererObj, s, 18 - this.mc.fontRendererObj.getStringWidth(s), -2, 16777215 | opacity << 24);
                        }

                        GL11.glPopMatrix();
                     }
                  }
               }

               GL11.glPopMatrix();
            }

            Equipment entry;
            if (slot >= 0 && (entry = set.get(slot)) != null) {
               float alpha = 1.0F - timer;
               if (alpha > 0.0F) {
                  int opacity = Math.round(255.0F * alpha);
                  this.setupAlpha();
                  GL11.glPushMatrix();
                  GL11.glTranslatef(width / 2, height / 2 + 25, 0.0F);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
                  this.mc.getTextureManager().bindTexture(ICONS);
                  this.drawTexturedModalRect(-9, -9, 0 + Equipment.get(this.mc.thePlayer, iter.hero).equipmentType.ordinal * 18, 65, 18, 18);
                  if (opacity > 3) {
                     String s = (entry.usesRemaining <= 0 ? EnumChatFormatting.RED.toString() : "") + entry.usesRemaining;
                     this.drawString(this.mc.fontRendererObj, s, 10 - this.mc.fontRendererObj.getStringWidth(s), 1, 16777215 | opacity << 24);
                  }

                  GL11.glPopMatrix();
                  GL11.glDisable(3553);
                  GL11.glColor4f(0.0F, 0.0F, 0.0F, alpha);
                  this.drawTexturedModalRect(width / 2 - 9, height / 2 + 14, 0, 0, 18, 2);
                  GL11.glColor4f(0.247F, 0.247F, 0.247F, alpha);
                  this.drawTexturedModalRect(width / 2 - 9, height / 2 + 14, 0, 0, 17, 1);
                  float c = 1.0F - entry.getRenderCooldown();
                  if (c > 0.0F) {
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
                     this.drawTexturedModalRect(width / 2 - 9, height / 2 + 14, 0, 0, (int)(c * 17.0F), 1);
                  }

                  GL11.glEnable(3553);
               }
            }

            this.finishAlpha();
         }
      }
   }
}
